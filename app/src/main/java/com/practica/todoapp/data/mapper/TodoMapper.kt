package com.practica.todoapp.data.mapper

import com.practica.todoapp.data.local.TodoEntity
import com.practica.todoapp.data.remote.TodoDto

fun TodoDto.toEntity(): TodoEntity {
    return TodoEntity(
        id = id,
        userId = userId,
        title = title,
        completed = completed
    )
}

fun TodoEntity.toDto(): TodoDto {
    return TodoDto(
        id = id,
        userId = userId,
        title = title,
        completed = completed
    )
}

fun List<TodoDto>.toEntities(): List<TodoEntity> = map { it.toEntity() }
fun List<TodoEntity>.toDtos(): List<TodoDto> = map { it.toDto() }
