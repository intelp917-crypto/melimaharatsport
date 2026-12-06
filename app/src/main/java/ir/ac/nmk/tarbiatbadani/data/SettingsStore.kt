package ir.ac.nmk.tarbiatbadani.data

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import dagger.hilt.android.qualifiers.ApplicationContext
import ir.ac.nmk.tarbiatbadani.domain.model.Role
import javax.inject.Inject
import javax.inject.Singleton

/**
 * ذخیره‌سازی امن تنظیمات و نشست کاربر با EncryptedSharedPreferences.
 * داده‌های حساس (کلید API، نقش و شناسه‌ی کاربر) رمزنگاری‌شده نگهداری می‌شوند.
 */
@Singleton
class SettingsStore @Inject constructor(@ApplicationContext context: Context) {

    private val prefs: SharedPreferences = runCatching {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        EncryptedSharedPreferences.create(
            context,
            "nmk_secure_prefs",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
        )
    }.getOrElse {
        // در صورت پشتیبانی‌نشدن رمزنگاری دستگاه، به تنظیمات معمولی برمی‌گردیم
        context.getSharedPreferences("nmk_fallback_prefs", Context.MODE_PRIVATE)
    }

    var userId: Long
        get() = prefs.getLong("user_id", 0L)
        set(value) = prefs.edit().putLong("user_id", value).apply()

    var userName: String
        get() = prefs.getString("user_name", "") ?: ""
        set(value) = prefs.edit().putString("user_name", value).apply()

    var userPhone: String
        get() = prefs.getString("user_phone", "") ?: ""
        set(value) = prefs.edit().putString("user_phone", value).apply()

    var role: Role
        get() = runCatching { Role.valueOf(prefs.getString("role", Role.COACH.name)!!) }
            .getOrDefault(Role.COACH)
        set(value) = prefs.edit().putString("role", value.name).apply()

    var linkedProfileId: Long
        get() = prefs.getLong("profile_id", 0L)
        set(value) = prefs.edit().putLong("profile_id", value).apply()

    var onboardingDone: Boolean
        get() = prefs.getBoolean("onboarding_done", false)
        set(value) = prefs.edit().putBoolean("onboarding_done", value).apply()

    // ---- راه‌اندازی آفلاین مربی (بدون حساب کاربری) ----
    var setupDone: Boolean
        get() = prefs.getBoolean("setup_done", false)
        set(value) = prefs.edit().putBoolean("setup_done", value).apply()

    var coachName: String
        get() = prefs.getString("coach_name", "") ?: ""
        set(value) = prefs.edit().putString("coach_name", value).apply()

    var schoolName: String
        get() = prefs.getString("school_name", "") ?: ""
        set(value) = prefs.edit().putString("school_name", value).apply()

    var lastGroupId: Long
        get() = prefs.getLong("last_group_id", 0L)
        set(value) = prefs.edit().putLong("last_group_id", value).apply()

    var themeMode: String
        get() = prefs.getString("theme_mode", "system") ?: "system"
        set(value) = prefs.edit().putString("theme_mode", value).apply()

    // ---- تنظیمات مدل هوش مصنوعی ----
    var aiApiKey: String
        get() = prefs.getString("ai_key", "") ?: ""
        set(value) = prefs.edit().putString("ai_key", value).apply()

    var aiBaseUrl: String
        get() = prefs.getString("ai_base_url", "https://api.openai.com/v1") ?: "https://api.openai.com/v1"
        set(value) = prefs.edit().putString("ai_base_url", value).apply()

    var aiModel: String
        get() = prefs.getString("ai_model", "gpt-4o-mini") ?: "gpt-4o-mini"
        set(value) = prefs.edit().putString("ai_model", value).apply()

    // ---- قفل برنامه ----
    var appLockEnabled: Boolean
        get() = prefs.getBoolean("app_lock", false)
        set(value) = prefs.edit().putBoolean("app_lock", value).apply()

    var pin: String
        get() = prefs.getString("pin", "") ?: ""
        set(value) = prefs.edit().putString("pin", value).apply()

    fun clearSession() {
        prefs.edit().remove("user_id").remove("user_name").remove("user_phone")
            .remove("role").remove("profile_id").apply()
    }
}
