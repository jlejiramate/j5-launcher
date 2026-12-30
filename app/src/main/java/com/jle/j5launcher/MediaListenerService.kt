package com.jle.j5launcher

import android.service.notification.NotificationListenerService

/** Only exists so Android lets us read the "now playing" sessions of other apps. */
class MediaListenerService : NotificationListenerService() {
    override fun onListenerConnected() {
        super.onListenerConnected()
        MediaRepo.start(applicationContext)
    }
}
