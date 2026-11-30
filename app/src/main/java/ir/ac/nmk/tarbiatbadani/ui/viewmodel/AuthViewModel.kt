package ir.ac.nmk.tarbiatbadani.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.ac.nmk.tarbiatbadani.data.FitnessRepository
import ir.ac.nmk.tarbiatbadani.domain.model.Role
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthState(
    val useEmail: Boolean = false,
    val phone: String = "",
    val email: String = "",
    val name: String = "",
    val role: Role = Role.COACH,
    val step: Int = 0,
    val otp: String = "",
    val code: String = "",
    val error: String? = null,
    val busy: Boolean = false,
    val loggedIn: Boolean = false,
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repository: FitnessRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(AuthState())
    val state: StateFlow<AuthState> = _state.asStateFlow()

    fun setUseEmail(value: Boolean) = _state.update { it.copy(useEmail = value, error = null) }
    fun setPhone(value: String) = _state.update { it.copy(phone = normalize(value)) }
    fun setEmail(value: String) = _state.update { it.copy(email = normalize(value)) }
    fun setName(value: String) = _state.update { it.copy(name = value) }
    fun setRole(value: Role) = _state.update { it.copy(role = value) }
    fun setOtp(value: String) = _state.update { it.copy(otp = normalize(value).take(6)) }

    fun requestCode() {
        val current = _state.value
        val error = when {
            current.name.trim().length < 3 -> "نام و نام خانوادگی را کامل وارد کنید."
            current.useEmail && (!current.email.contains("@") || !current.email.contains(".")) ->
                "ایمیل معتبر نیست."
            !current.useEmail && !Regex("09\\d{9}").matches(current.phone) ->
                "شماره موبایل باید با ۰۹ شروع شود و ۱۱ رقم باشد."
            else -> null
        }
        if (error != null) {
            _state.update { it.copy(error = error) }
            return
        }
        // شبیه‌سازی ارسال پیامک/ایمیل: کد روی صفحه نمایش داده می‌شود
        val code = (100000..999999).random().toString()
        _state.update { it.copy(step = 1, code = code, otp = "", error = null) }
    }

    fun verify() {
        val current = _state.value
        if (current.otp != current.code) {
            _state.update { it.copy(error = "کد تأیید نادرست است.") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(busy = true, error = null) }
            runCatching {
                if (current.useEmail) {
                    repository.loginWithEmail(current.email.trim(), current.name.trim(), current.role)
                } else {
                    repository.loginWithPhone(current.phone.trim(), current.name.trim(), current.role)
                }
            }.onSuccess {
                _state.update { s -> s.copy(busy = false, loggedIn = true) }
            }.onFailure { error ->
                _state.update {
                    it.copy(busy = false, error = "ورود ناموفق بود: ${error.message}")
                }
            }
        }
    }

    fun back() = _state.update { it.copy(step = 0, error = null, otp = "") }

    /** تبدیل ارقام فارسی/عربی به انگلیسی برای اعتبارسنجی ساده‌تر */
    private fun normalize(input: String): String {
        val builder = StringBuilder()
        input.forEach { char ->
            val mapped = when (char) {
                in '۰'..'۹' -> ('0' + (char - '۰'))
                in '٠'..'٩' -> ('0' + (char - '٠'))
                else -> char
            }
            builder.append(mapped)
        }
        return builder.toString().trim()
    }
}
