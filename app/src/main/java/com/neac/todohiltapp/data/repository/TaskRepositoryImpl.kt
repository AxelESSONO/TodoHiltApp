package com.neac.todohiltapp.data.repository

import com.neac.todohiltapp.data.local.dao.TaskDao
import com.neac.todohiltapp.data.local.entity.Task
import javax.inject.Inject

class TaskRepositoryImpl @Inject constructor (private val dao: TaskDao)  : TaskRepository {
        override fun getAllTasks() = dao.getAllTasks()
        override fun getTasksByStatus(done: Boolean)= dao.getTasksByStatus(done)
        override suspend fun insertTask(task: Task) = dao.insertTask(task)
        override suspend fun updateTask(task: Task) = dao.updateTask(task)
        override suspend fun deleteTask(task: Task) = dao.deleteTask(task)
        override suspend fun deleteCompletedTasks() = dao.deleteCompletedTasks()
    }