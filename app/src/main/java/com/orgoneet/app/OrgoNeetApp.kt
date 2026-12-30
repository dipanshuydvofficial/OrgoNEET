package com.orgoneet.app

import android.app.Application
import com.orgoneet.app.data.auth.SessionManager
import com.orgoneet.app.data.local.AppDatabase
import com.orgoneet.app.data.repository.OrgoRepository

class OrgoNeetApp : Application() {
    lateinit var database: AppDatabase
        private set
    lateinit var repository: OrgoRepository
        private set
    lateinit var sessionManager: SessionManager
        private set

    override fun onCreate() {
        super.onCreate()
        database = AppDatabase.getInstance(this)
        repository = OrgoRepository(database)
        sessionManager = SessionManager(this)
    }
}
