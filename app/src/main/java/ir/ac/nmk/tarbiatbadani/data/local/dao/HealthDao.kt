package ir.ac.nmk.tarbiatbadani.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import ir.ac.nmk.tarbiatbadani.data.local.entity.AttendanceEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.HealthNoteEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.InjuryEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.ReportEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AttendanceDao {
    @Insert
    suspend fun insert(attendance: AttendanceEntity): Long

    @Update
    suspend fun update(attendance: AttendanceEntity)

    @Query("SELECT * FROM attendance WHERE id = :id")
    suspend fun getById(id: Long): AttendanceEntity?

    @Query("DELETE FROM attendance WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query(
        "SELECT * FROM attendance WHERE groupId = :groupId AND dateJalali = :date " +
            "ORDER BY id ASC",
    )
    fun observeForDate(groupId: Long, date: String): Flow<List<AttendanceEntity>>

    @Query(
        "SELECT * FROM attendance WHERE groupId = :groupId AND dateJalali = :date " +
            "ORDER BY id ASC",
    )
    suspend fun forDate(groupId: Long, date: String): List<AttendanceEntity>

    @Query("SELECT * FROM attendance WHERE profileId = :profileId ORDER BY dateJalali DESC")
    fun observeForProfile(profileId: Long): Flow<List<AttendanceEntity>>

    @Query(
        "SELECT * FROM attendance WHERE groupId = :groupId AND dateJalali >= :fromDate " +
            "ORDER BY dateJalali DESC",
    )
    suspend fun since(groupId: Long, fromDate: String): List<AttendanceEntity>

    @Query("SELECT * FROM attendance WHERE profileId = :profileId ORDER BY dateJalali DESC")
    suspend fun forProfile(profileId: Long): List<AttendanceEntity>

    @Query("SELECT * FROM attendance ORDER BY dateJalali DESC")
    suspend fun all(): List<AttendanceEntity>

    @Query("DELETE FROM attendance WHERE groupId = :groupId AND dateJalali = :date")
    suspend fun deleteForDate(groupId: Long, date: String)

    @Query(
        "SELECT DISTINCT dateJalali FROM attendance WHERE groupId = :groupId " +
            "ORDER BY dateJalali DESC",
    )
    suspend fun dates(groupId: Long): List<String>

    @Query("SELECT COUNT(DISTINCT dateJalali) FROM attendance WHERE groupId = :groupId")
    suspend fun sessionCount(groupId: Long): Int

    @Query("SELECT COUNT(*) FROM attendance")
    suspend fun count(): Int
}

@Dao
interface HealthDao {
    @Insert
    suspend fun insertInjury(injury: InjuryEntity): Long

    @Update
    suspend fun updateInjury(injury: InjuryEntity)

    @Query("DELETE FROM injuries WHERE id = :id")
    suspend fun deleteInjury(id: Long)

    @Query("SELECT * FROM injuries WHERE profileId = :profileId ORDER BY dateJalali DESC")
    fun observeInjuries(profileId: Long): Flow<List<InjuryEntity>>

    @Query("SELECT * FROM injuries WHERE profileId = :profileId ORDER BY dateJalali DESC")
    suspend fun injuriesFor(profileId: Long): List<InjuryEntity>

    @Query("SELECT * FROM injuries ORDER BY dateJalali DESC")
    suspend fun allInjuries(): List<InjuryEntity>

    @Query("SELECT * FROM injuries WHERE profileId = :profileId AND active = 1")
    suspend fun activeInjuries(profileId: Long): List<InjuryEntity>

    @Insert
    suspend fun insertNote(note: HealthNoteEntity): Long

    @Query(
        "SELECT * FROM health_notes WHERE profileId = :profileId ORDER BY dateJalali DESC, id DESC",
    )
    fun observeNotes(profileId: Long): Flow<List<HealthNoteEntity>>

    @Query("SELECT * FROM health_notes WHERE profileId = :profileId ORDER BY id DESC")
    suspend fun notesFor(profileId: Long): List<HealthNoteEntity>

    @Query("SELECT COUNT(*) FROM injuries")
    suspend fun injuryCount(): Int
}

@Dao
interface ReportDao {
    @Insert
    suspend fun insert(report: ReportEntity): Long

    @Query("DELETE FROM reports WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM reports ORDER BY id DESC")
    fun observeAll(): Flow<List<ReportEntity>>

    @Query("SELECT * FROM reports ORDER BY id DESC")
    suspend fun all(): List<ReportEntity>
}
