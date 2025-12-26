package com.example.todoapp. data.local

import android.content.Context
import androidx. room.Database
import androidx.room.Room
import androidx.room. RoomDatabase
import com.example.todoapp.data. model.Task
import com.example.todoapp. data.model.User

@Database(
    entities = [User::class, Task::class],
    version = 1,
    exportSchema = false
)
abstract class TaskDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun taskDao(): TaskDao

    companion object {
        @Volatile
        private var INSTANCE: TaskDatabase? = null

        fun getDatabase(context:  Context): TaskDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room. databaseBuilder(
                    context.applicationContext,
                    TaskDatabase::class.java,
                    "todo_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}