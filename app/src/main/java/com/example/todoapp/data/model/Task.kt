package com. example.todoapp.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room. PrimaryKey

@Entity(
    tableName = "tasks",
    foreignKeys = [
        ForeignKey(
            entity = User::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Task(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userId: Int,
    val title:  String,
    val description: String,
    val date: String,
    val completed:  Boolean = false
)