package ir.ac.nmk.tarbiatbadani.data.ai

import ir.ac.nmk.tarbiatbadani.data.FitnessRepository
import ir.ac.nmk.tarbiatbadani.data.SettingsStore
import ir.ac.nmk.tarbiatbadani.data.local.entity.ProfileEntity
import ir.ac.nmk.tarbiatbadani.data.model.DraftItem
import ir.ac.nmk.tarbiatbadani.data.model.ProgramDraft
import ir.ac.nmk.tarbiatbadani.data.model.TestEvaluation
import ir.ac.nmk.tarbiatbadani.domain.model.Difficulty
import ir.ac.nmk.tarbiatbadani.domain.model.ExerciseCategory
import ir.ac.nmk.tarbiatbadani.domain.model.Intensity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton

/**
 * سرویس هوش مصنوعی: در صورت وجود کلید API از مدل ابری (سازگار با OpenAI) استفاده می‌کند
 * و در غیر این صورت یا در صورت خطای شبکه، به موتور آفلاین برمی‌گردد.
 */
@Singleton
class AiService @Inject constructor(
    private val settings: SettingsStore,
    private val repository: FitnessRepository,
) {

    fun isCloudConfigured(): Boolean = settings.aiApiKey.isNotBlank()

    suspend fun generateProgram(
        profile: ProfileEntity,
        evaluations: List<TestEvaluation>,
        weeks: Int = 4,
        restrictions: List<String> = emptyList(),
    ): ProgramDraft = withContext(Dispatchers.IO) {
        val bank = repository.allExercises()
        val offline = OfflineCoach.generateProgram(profile, evaluations, bank, weeks, restrictions)
        if (!isCloudConfigured()) return@withContext offline

        val measured = evaluations.filter { it.hasResult }
        val prompt = buildString {
            append("اطلاعات ورزشکار: نام ${profile.fullName}، سن ${ir.ac.nmk.tarbiatbadani.domain.model.JalaliDate.age(profile.birthDateJalali)}، ")
            append("جنسیت ${profile.gender.label}، قد ${profile.heightCm} سانتی‌متر، وزن ${profile.weightKg} کیلوگرم، ")
            append("سطح ${profile.fitnessLevel}، رشته ${profile.sport}، اهداف ${profile.goals}. ")
            append("نتایج تست‌ها: ")
            append(
                measured.joinToString("؛ ") {
                    "${it.type.title}=${it.value} ${it.type.unit} (امتیاز ${it.score})"
                }.ifBlank { "ثبت نشده" },
            )
            append(". محدودیت‌ها: ")
            append(restrictions.joinToString("، ").ifBlank { "ندارد" })
            append(". یک برنامه‌ی هفتگی ${weeks} هفته‌ای تولید کن.")
        }
        val content = callCloud(SYSTEM_PROMPT, prompt)
        val parsed = content?.let { parseDraft(it, offline.title, weeks) }
        if (parsed != null) parsed.copy(source = "cloud") else offline.copy(
            source = "offline (عدم دسترسی به مدل ابری)",
        )
    }

    suspend fun analyzeProgress(
        profile: ProfileEntity,
        evaluations: List<TestEvaluation>,
    ): Pair<String, String> = withContext(Dispatchers.IO) {
        val offline = OfflineCoach.analyze(profile, evaluations)
        if (!isCloudConfigured()) return@withContext offline to "offline"

        val measured = evaluations.filter { it.hasResult }
        if (measured.isEmpty()) return@withContext offline to "offline"

        val prompt = buildString {
            append("کارنامه‌ی ${profile.fullName} (${profile.gender.label}، ${profile.sport}): ")
            append(
                measured.joinToString("؛ ") {
                    "${it.type.title}: ${it.value} ${it.type.unit}، امتیاز ${it.score}، " +
                        "رتبه ${it.rating.label}، تغییر ${it.improvement ?: 0}٪"
                },
            )
            append(". یک تحلیل فارسی از پیشرفت، نقاط قوت و ضعف و پیشنهاد تمرینی بنویس (حداکثر ۱۵۰ کلمه).")
        }
        val content = callCloud(ANALYSIS_PROMPT, prompt)
        if (content.isNullOrBlank()) offline to "offline" else content to "cloud"
    }

    private fun callCloud(system: String, user: String): String? {
        return try {
            val base = settings.aiBaseUrl.trimEnd('/')
            val url = URL("$base/chat/completions")
            val connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15000
                readTimeout = 45000
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
                setRequestProperty("Authorization", "Bearer ${settings.aiApiKey}")
            }
            val payload = JSONObject().apply {
                put("model", settings.aiModel)
                put("temperature", 0.3)
                put(
                    "messages",
                    JSONArray().apply {
                        put(JSONObject().put("role", "system").put("content", system))
                        put(JSONObject().put("role", "user").put("content", user))
                    },
                )
            }
            connection.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            connection.disconnect()
            if (code !in 200..299) return null
            JSONObject(body).getJSONArray("choices").getJSONObject(0)
                .getJSONObject("message").getString("content")
        } catch (e: Exception) {
            null
        }
    }

    private fun parseDraft(raw: String, fallbackTitle: String, weeks: Int): ProgramDraft? {
        return try {
            val start = raw.indexOf('{')
            val end = raw.lastIndexOf('}')
            if (start < 0 || end <= start) return null
            val json = JSONObject(raw.substring(start, end + 1))
            val summary = json.optString("summary", json.optString("analysis", ""))
            val title = json.optString("title", fallbackTitle)
            val items = mutableListOf<DraftItem>()
            val array = json.optJSONArray("items") ?: json.optJSONArray("program") ?: JSONArray()
            for (i in 0 until array.length()) {
                val item = array.getJSONObject(i)
                val category = runCatching {
                    ExerciseCategory.valueOf(item.optString("category", "STRENGTH").uppercase())
                }.getOrDefault(
                    ExerciseCategory.fromCode(item.optString("category", "strength").lowercase()),
                )
                val intensity = runCatching {
                    Intensity.valueOf(item.optString("intensity", "MEDIUM").uppercase())
                }.getOrDefault(Intensity.MEDIUM)
                val difficulty = runCatching {
                    Difficulty.valueOf(item.optString("difficulty", "MEDIUM").uppercase())
                }.getOrDefault(Difficulty.MEDIUM)
                items += DraftItem(
                    dayIndex = item.optInt("day", 1).coerceIn(1, 7),
                    exerciseName = item.optString("exercise", item.optString("name", "تمرین")),
                    category = category,
                    sets = item.optInt("sets", 3).coerceIn(1, 10),
                    reps = item.optString("reps", "۱۰"),
                    restSeconds = item.optInt("rest", 60).coerceIn(0, 300),
                    intensity = intensity,
                    difficulty = difficulty,
                    note = item.optString("note", ""),
                )
            }
            if (items.isEmpty()) null
            else ProgramDraft(title, summary, weeks, items, "cloud")
        } catch (e: Exception) {
            null
        }
    }

    private companion object {
        const val SYSTEM_PROMPT =
            "تو یک مربی حرفه‌ای آمادگی جسمانی هستی. پاسخ را همیشه فارسی و فقط در قالب JSON بده " +
                "با ساختار {\"title\":\"...\",\"summary\":\"...\",\"items\":[{\"day\":1," +
                "\"exercise\":\"نام حرکت\",\"category\":\"STRENGTH|SPEED|AEROBIC|ENDURANCE|" +
                "FLEXIBILITY|BALANCE|CORRECTIVE|WARMUP|COOLDOWN\",\"sets\":3,\"reps\":\"12\"," +
                "\"rest\":60,\"intensity\":\"LIGHT|MEDIUM|HEAVY\",\"difficulty\":\"EASY|MEDIUM|HARD\"}]}."

        const val ANALYSIS_PROMPT =
            "تو یک مربی و تحلیل‌گر آمادگی جسمانی هستی. متن پاسخ را کوتاه، دقیق، فارسی و بدون " +
                "قواعد مارک‌داون بنویس و در پایان یک پیشنهاد تمرینی عملی بده."
    }
}
