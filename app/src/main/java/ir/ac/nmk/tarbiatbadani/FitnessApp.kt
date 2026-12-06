package ir.ac.nmk.tarbiatbadani

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import ir.ac.nmk.tarbiatbadani.data.backup.BackupManager
import ir.ac.nmk.tarbiatbadani.notifications.NotificationHelper
import ir.ac.nmk.tarbiatbadani.notifications.ReminderScheduler

@HiltAndroidApp
class FitnessApp : Application() {

    override fun onCreate() {
        super.onCreate()
        // اگر کاربر پشتیبان را برای بازگردانی انتخاب کرده، پیش از باز شدن دیتابیس اعمال می‌شود
        BackupManager.applyPendingRestore(this)
        // کانال اعلان و یادآور محلی
        NotificationHelper.createChannel(this)
        ReminderScheduler.schedule(this)
    }
}
