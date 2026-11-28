package com.gauravraj.gapb

import android.app.Application
import com.gauravraj.gapb.notifications.NotificationHelper

class GapbApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createNotificationChannel(this)
    }
}
