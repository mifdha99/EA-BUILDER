package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "ea_projects")
data class EaProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val eaName: String,
    val description: String,
    val instrument: String,
    val timeframe: String,
    val strategyMode: String, // "NATURAL_LANGUAGE", "VISUAL", "ADVANCED", "AI_DESIGNER"
    val blueprintJson: String,
    val sourceCode: String,
    val validationStatus: String, // "STATIC VALIDATION PASSED. COMPILATION NOT YET VERIFIED." etc.
    val auditReport: String,
    val changeNotes: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "ea_revisions",
    foreignKeys = [
        ForeignKey(
            entity = EaProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("projectId")]
)
data class EaRevisionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val versionNumber: Int,
    val sourceCode: String,
    val blueprintJson: String,
    val validationStatus: String,
    val changeNote: String,
    val createdAt: Long = System.currentTimeMillis()
)
