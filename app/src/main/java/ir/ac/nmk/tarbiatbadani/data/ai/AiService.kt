package ir.ac.nmk.tarbiatbadani.data.ai

import ir.ac.nmk.tarbiatbadani.data.FitnessRepository
import ir.ac.nmk.tarbiatbadani.data.local.entity.ProfileEntity
import ir.ac.nmk.tarbiatbadani.data.model.ProgramDraft
import ir.ac.nmk.tarbiatbadani.data.model.TestEvaluation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * موتور «هوشمند» اپ که کاملاً آفلاین است.
 * اپ هیچ مجوز اینترنتی ندارد؛ تولید برنامه و تحلیل پیشرفت با قواعد if-then
 * داخلی انجام می‌شود و هیچ داده‌ای از گوشی خارج نمی‌شود.
 */
@Singleton
class AiService @Inject constructor(
    private val repository: FitnessRepository,
) {

    /** همیشه false است؛ رابط برای سازگاری با صفحه‌های فعلی نگه داشته شده است. */
    fun isCloudConfigured(): Boolean = false

    suspend fun generateProgram(
        profile: ProfileEntity,
        evaluations: List<TestEvaluation>,
        weeks: Int = 4,
        restrictions: List<String> = emptyList(),
    ): ProgramDraft = withContext(Dispatchers.IO) {
        val bank = repository.allExercises()
        OfflineCoach.generateProgram(profile, evaluations, bank, weeks, restrictions)
            .copy(source = "offline")
    }

    suspend fun analyzeProgress(
        profile: ProfileEntity,
        evaluations: List<TestEvaluation>,
    ): Pair<String, String> = withContext(Dispatchers.IO) {
        OfflineCoach.analyze(profile, evaluations) to "offline"
    }
}
