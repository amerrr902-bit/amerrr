package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_meta")
data class AppMetaEntity(
    @PrimaryKey val key: String,
    val valueJson: String,
)

@Entity(tableName = "chapter_content")
data class ChapterContentEntity(
    @PrimaryKey val chapterKey: String,
    val contentJson: String,
    val isCustom: Boolean = false,
)

@Entity(tableName = "students")
data class StudentEntity(
    @PrimaryKey val id: String,
    val nama: String,
    val kelas: String,
    val absen: Int,
    val fotoPath: String,
)

@Entity(
    tableName = "grades",
    primaryKeys = ["studentId", "subjectId", "chapterId"],
)
data class GradeEntity(
    val studentId: String,
    val subjectId: String,
    val chapterId: String,
    val score: Float,
)
