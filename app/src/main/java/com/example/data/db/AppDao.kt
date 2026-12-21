package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // Metadata
    @Query("SELECT * FROM app_meta WHERE `key` = :key LIMIT 1")
    fun observeMeta(key: String): Flow<AppMetaEntity?>

    @Query("SELECT * FROM app_meta WHERE `key` = :key LIMIT 1")
    suspend fun getMeta(key: String): AppMetaEntity?

    @Query("SELECT * FROM app_meta")
    suspend fun getAllMeta(): List<AppMetaEntity>

    @Query("SELECT * FROM app_meta")
    fun observeAllMeta(): Flow<List<AppMetaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun putMeta(entity: AppMetaEntity)

    @Query("DELETE FROM app_meta WHERE `key` = :key")
    suspend fun deleteMeta(key: String)

    @Query("DELETE FROM app_meta WHERE `key` LIKE :prefix")
    suspend fun deleteMetaByPrefix(prefix: String)

    // Chapter Content
    @Query("SELECT * FROM chapter_content")
    fun observeAllContents(): Flow<List<ChapterContentEntity>>

    @Query("SELECT * FROM chapter_content")
    suspend fun getAllContents(): List<ChapterContentEntity>

    @Query("SELECT * FROM chapter_content WHERE chapterKey = :key LIMIT 1")
    suspend fun getContent(key: String): ChapterContentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun putContent(entity: ChapterContentEntity)

    @Query("DELETE FROM chapter_content WHERE chapterKey = :key")
    suspend fun deleteContent(key: String)

    @Query("DELETE FROM chapter_content")
    suspend fun clearAllContents()

    // Students
    @Query("SELECT * FROM students ORDER BY kelas ASC, absen ASC, nama ASC")
    fun observeStudents(): Flow<List<StudentEntity>>

    @Query("SELECT * FROM students ORDER BY kelas ASC, absen ASC, nama ASC")
    suspend fun getAllStudents(): List<StudentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStudent(entity: StudentEntity)

    @Query("DELETE FROM students WHERE id = :id")
    suspend fun deleteStudent(id: String)

    @Query("DELETE FROM students")
    suspend fun clearAllStudents()

    // Grades
    @Query("SELECT * FROM grades")
    fun observeGrades(): Flow<List<GradeEntity>>

    @Query("SELECT * FROM grades")
    suspend fun getAllGrades(): List<GradeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGrade(entity: GradeEntity)

    @Query("DELETE FROM grades WHERE studentId = :studentId AND subjectId = :subjectId AND chapterId = :chapterId")
    suspend fun deleteGrade(studentId: String, subjectId: String, chapterId: String)

    @Query("DELETE FROM grades WHERE studentId = :studentId")
    suspend fun deleteGradesForStudent(studentId: String)

    @Query("DELETE FROM grades")
    suspend fun clearAllGrades()
}
