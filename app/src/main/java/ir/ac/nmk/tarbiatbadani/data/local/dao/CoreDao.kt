package ir.ac.nmk.tarbiatbadani.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import ir.ac.nmk.tarbiatbadani.data.local.entity.AthleteGroupEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.GroupEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.GuardianEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.ProfileEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(user: UserEntity): Long

    @Update
    suspend fun update(user: UserEntity)

    @Query("SELECT * FROM users WHERE id = :id")
    suspend fun getById(id: Long): UserEntity?

    @Query("SELECT * FROM users WHERE phone = :phone LIMIT 1")
    suspend fun findByPhone(phone: String): UserEntity?

    @Query("SELECT * FROM users WHERE email = :email AND email != '' LIMIT 1")
    suspend fun findByEmail(email: String): UserEntity?

    @Query("SELECT COUNT(*) FROM users")
    suspend fun count(): Int
}

@Dao
interface ProfileDao {
    @Insert
    suspend fun insert(profile: ProfileEntity): Long

    @Update
    suspend fun update(profile: ProfileEntity)

    @Query("DELETE FROM profiles WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM profiles ORDER BY lastName ASC, firstName ASC")
    fun observeAll(): Flow<List<ProfileEntity>>

    @Query("SELECT * FROM profiles WHERE id = :id")
    fun observeById(id: Long): Flow<ProfileEntity?>

    @Query("SELECT * FROM profiles WHERE id = :id")
    suspend fun getById(id: Long): ProfileEntity?

    @Query("SELECT * FROM profiles WHERE groupId = :groupId ORDER BY lastName ASC")
    fun observeByGroup(groupId: Long): Flow<List<ProfileEntity>>

    @Query("SELECT * FROM profiles WHERE groupId = :groupId ORDER BY lastName ASC")
    suspend fun getByGroup(groupId: Long): List<ProfileEntity>

    @Query("SELECT * FROM profiles WHERE phone = :phone LIMIT 1")
    suspend fun findByPhone(phone: String): ProfileEntity?

    @Query("SELECT * FROM profiles WHERE guardianPhone = :phone LIMIT 1")
    suspend fun findByGuardianPhone(phone: String): ProfileEntity?

    @Query("SELECT * FROM profiles WHERE userId = :userId LIMIT 1")
    suspend fun findByUserId(userId: Long): ProfileEntity?

    @Query("UPDATE profiles SET groupId = :groupId WHERE id = :id")
    suspend fun assignGroup(id: Long, groupId: Long?)

    @Query("SELECT COUNT(*) FROM profiles")
    suspend fun count(): Int
}

@Dao
interface GuardianDao {
    @Insert
    suspend fun insert(guardian: GuardianEntity): Long

    @Query("SELECT * FROM guardians WHERE profileId = :profileId")
    suspend fun forProfile(profileId: Long): List<GuardianEntity>

    @Query("DELETE FROM guardians WHERE profileId = :profileId")
    suspend fun deleteForProfile(profileId: Long)
}

@Dao
interface GroupDao {
    @Insert
    suspend fun insert(group: GroupEntity): Long

    @Update
    suspend fun update(group: GroupEntity)

    @Query("DELETE FROM `groups` WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM `groups` ORDER BY name ASC")
    fun observeAll(): Flow<List<GroupEntity>>

    @Query("SELECT * FROM `groups` ORDER BY name ASC")
    suspend fun getAll(): List<GroupEntity>

    @Query("SELECT * FROM `groups` WHERE id = :id")
    suspend fun getById(id: Long): GroupEntity?

    @Query("SELECT COUNT(*) FROM `groups`")
    suspend fun count(): Int
}

@Dao
interface AthleteGroupDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(member: AthleteGroupEntity)

    @Query("DELETE FROM athletes_group WHERE profileId = :profileId AND groupId = :groupId")
    suspend fun remove(profileId: Long, groupId: Long)

    @Query("DELETE FROM athletes_group WHERE profileId = :profileId")
    suspend fun removeAllForProfile(profileId: Long)

    @Query("SELECT * FROM athletes_group WHERE groupId = :groupId")
    suspend fun membersOf(groupId: Long): List<AthleteGroupEntity>

    @Query("SELECT COUNT(*) FROM athletes_group WHERE groupId = :groupId")
    suspend fun countInGroup(groupId: Long): Int
}
