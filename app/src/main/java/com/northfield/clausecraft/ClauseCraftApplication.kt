package com.northfield.clausecraft

import android.app.Application
import com.google.firebase.FirebaseApp

class ClauseCraftApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        runCatching {
            if (FirebaseApp.getApps(this).isEmpty()) {
                FirebaseApp.initializeApp(this)
            }
        }
    }
}
