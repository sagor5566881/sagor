package com.example.data.repository

import com.example.data.db.ProjectDao
import com.example.data.db.toDomain
import com.example.data.db.toEntity
import com.example.data.model.VideoProject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ProjectRepository(private val projectDao: ProjectDao) {
    val allProjects: Flow<List<VideoProject>> = projectDao.getAllProjects()
        .map { entities -> entities.map { it.toDomain() } }

    suspend fun getProject(id: String): VideoProject? =
        projectDao.getProjectById(id)?.toDomain()

    suspend fun saveProject(project: VideoProject) {
        projectDao.upsertProject(
            project.copy(updatedAtMs = System.currentTimeMillis()).toEntity()
        )
    }

    suspend fun deleteProject(id: String) {
        projectDao.deleteProjectById(id)
    }
}
