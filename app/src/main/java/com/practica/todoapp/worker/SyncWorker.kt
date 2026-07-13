package com.practica.todoapp.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.practica.todoapp.data.local.AppDatabase
import com.practica.todoapp.data.mapper.toEntities
import com.practica.todoapp.data.remote.RetrofitClient

class SyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            val dao = AppDatabase.getDatabase(applicationContext).todoDao()
            val api = RetrofitClient.todoApi

            val todos = api.getTodos()
            dao.deleteAll()
            dao.insertAll(todos.toEntities())

            Result.success()
        } catch (e: Exception) {
            if (runAttemptCount < 3) Result.retry() else Result.failure()
        }
    }
}
