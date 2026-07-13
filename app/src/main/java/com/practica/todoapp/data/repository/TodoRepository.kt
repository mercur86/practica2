package com.practica.todoapp.data.repository

import com.practica.todoapp.data.local.TodoDao
import com.practica.todoapp.data.mapper.toEntities
import com.practica.todoapp.data.remote.TodoApi
import kotlinx.coroutines.flow.Flow

class TodoRepository(
    private val todoDao: TodoDao,
    private val todoApi: TodoApi
) {
    val todos: Flow<List<com.practica.todoapp.data.local.TodoEntity>> = todoDao.getAllTodos()

    suspend fun isDatabaseEmpty(): Boolean = todoDao.count() == 0

    suspend fun refresh(): Result<Unit> {
        return try {
            val response = todoApi.getTodos()
            todoDao.deleteAll()
            todoDao.insertAll(response.toEntities())
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
