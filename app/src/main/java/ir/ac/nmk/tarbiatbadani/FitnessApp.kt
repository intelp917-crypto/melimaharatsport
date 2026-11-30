package ir.ac.nmk.tarbiatbadani

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import ir.ac.nmk.tarbiatbadani.notifications.NotificationHelper
import ir.ac.nmk.tarbiatbadani.notifications.ReminderScheduler

@HiltAndroidApp
class FitnessApp : Application() {

    override fun onCreate() {
        super.onCreate()
        // کانال اعلان یادآور تمرین و زمان‌بندی کار دوره‌ای
        NotificationHelper.createChannel(this)
        ReminderScheduler.schedule(this)
    }
}
