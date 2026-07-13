package com.practica.todoapp

import android.app.Application
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.practica.todoapp.data.local.AppDatabase
import com.practica.todoapp.data.remote.RetrofitClient
import com.practica.todoapp.data.repository.TodoRepository
import com.practica.todoapp.worker.SyncWorker
import java.util.concurrent.TimeUnit

class TodoApplication : Application() {

    val database: AppDatabase by lazy { AppDatabase.getDatabase(this) }
    val repository: TodoRepository by lazy {
        TodoRepository(database.todoDao(), RetrofitClient.todoApi)
    }

    override fun onCreate() {
        super.onCreate()
        schedulePeriodicSync()
    }

    private fun schedulePeriodicSync() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val syncRequest = PeriodicWorkRequestBuilder<SyncWorker>(15, TimeUnit.MINUTES)
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "todo_sync",
            ExistingPeriodicWorkPolicy.KEEP,
            syncRequest
        )
    }
}
