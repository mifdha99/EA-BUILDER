package com.example.data.local

import kotlinx.coroutines.flow.Flow

class EaProjectRepository(private val dao: EaProjectDao) {

    val allProjects: Flow<List<EaProjectEntity>> = dao.observeAllProjects()

    fun observeRevisions(projectId: Long): Flow<List<EaRevisionEntity>> =
        dao.observeRevisions(projectId)

    suspend fun getProjectById(id: Long): EaProjectEntity? = dao.getProjectById(id)

    suspend fun saveProject(
        existingId: Long? = null,
        eaName: String,
        description: String,
        instrument: String,
        timeframe: String,
        strategyMode: String,
        blueprintJson: String,
        sourceCode: String,
        validationStatus: String,
        auditReport: String,
        changeNote: String
    ): Long {
        val now = System.currentTimeMillis()
        val projectId = if (existingId != null && existingId > 0) {
            val existing = dao.getProjectById(existingId)
            val updated = EaProjectEntity(
                id = existingId,
                eaName = eaName,
                description = description,
                instrument = instrument,
                timeframe = timeframe,
                strategyMode = strategyMode,
                blueprintJson = blueprintJson,
                sourceCode = sourceCode,
                validationStatus = validationStatus,
                auditReport = auditReport,
                changeNotes = changeNote,
                createdAt = existing?.createdAt ?: now,
                updatedAt = now
            )
            dao.updateProject(updated)
            existingId
        } else {
            val inserted = EaProjectEntity(
                eaName = eaName,
                description = description,
                instrument = instrument,
                timeframe = timeframe,
                strategyMode = strategyMode,
                blueprintJson = blueprintJson,
                sourceCode = sourceCode,
                validationStatus = validationStatus,
                auditReport = auditReport,
                changeNotes = changeNote,
                createdAt = now,
                updatedAt = now
            )
            dao.insertProject(inserted)
        }

        val nextVersion = dao.getMaxVersion(projectId) + 1
        dao.insertRevision(
            EaRevisionEntity(
                projectId = projectId,
                versionNumber = nextVersion,
                sourceCode = sourceCode,
                blueprintJson = blueprintJson,
                validationStatus = validationStatus,
                changeNote = changeNote,
                createdAt = now
            )
        )
        return projectId
    }

    suspend fun duplicateProject(projectId: Long): Long? {
        val source = dao.getProjectById(projectId) ?: return null
        val copyName = "${source.eaName}_COPY"
        return saveProject(
            existingId = null,
            eaName = copyName,
            description = source.description,
            instrument = source.instrument,
            timeframe = source.timeframe,
            strategyMode = source.strategyMode,
            blueprintJson = source.blueprintJson,
            sourceCode = source.sourceCode,
            validationStatus = source.validationStatus,
            auditReport = source.auditReport,
            changeNote = "Duplicated from ${source.eaName}"
        )
    }

    suspend fun renameProject(projectId: Long, newName: String) {
        val existing = dao.getProjectById(projectId) ?: return
        dao.updateProject(
            existing.copy(
                eaName = newName.trim().replace(" ", "_"),
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteProject(projectId: Long) {
        dao.deleteProjectById(projectId)
    }

    suspend fun restoreRevision(projectId: Long, revision: EaRevisionEntity) {
        val existing = dao.getProjectById(projectId) ?: return
        saveProject(
            existingId = projectId,
            eaName = existing.eaName,
            description = existing.description,
            instrument = existing.instrument,
            timeframe = existing.timeframe,
            strategyMode = existing.strategyMode,
            blueprintJson = revision.blueprintJson,
            sourceCode = revision.sourceCode,
            validationStatus = revision.validationStatus,
            auditReport = existing.auditReport,
            changeNote = "Restored v${revision.versionNumber}"
        )
    }
}
