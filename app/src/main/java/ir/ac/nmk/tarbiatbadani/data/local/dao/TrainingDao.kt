package ir.ac.nmk.tarbiatbadani.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import ir.ac.nmk.tarbiatbadani.data.local.entity.CustomTestEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.ExerciseEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.ProgramItemEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.StandardEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.TestEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.TestResultEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.WorkoutProgramEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TestDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTests(tests: List<TestEntity>)

    @Insert
    suspend fun insertTest(test: TestEntity)

    @Query("SELECT * FROM tests ORDER BY code")
    suspend fun allTests(): List<TestEntity>

    @Query("SELECT COUNT(*) FROM tests")
    suspend fun testCount(): Int

    @Insert
    suspend fun insertResult(result: TestResultEntity): Long

    @Query("DELETE FROM test_results WHERE id = :id")
    suspend fun deleteResult(id: Long)

    @Query(
        "SELECT * FROM test_results WHERE profileId = :profileId " +
            "ORDER BY dateJalali DESC, id DESC",
    )
    fun observeResults(profileId: Long): Flow<List<TestResultEntity>>

    @Query(
        "SELECT * FROM test_results WHERE profileId = :profileId ORDER BY dateJalali ASC, id ASC",
    )
    suspend fun resultsFor(profileId: Long): List<TestResultEntity>

    @Query("SELECT * FROM test_results ORDER BY profileId, dateJalali")
    suspend fun allResults(): List<TestResultEntity>

    @Query(
        "SELECT * FROM test_results WHERE profileId = :profileId AND testCode = :code " +
            "ORDER BY dateJalali ASC, id ASC",
    )
    suspend fun history(profileId: Long, code: String): List<TestResultEntity>

    @Query("SELECT COUNT(*) FROM test_results")
    suspend fun resultCount(): Int

    // ---- جداول نرم مرجع ----
    @Insert
    suspend fun insertStandard(standard: StandardEntity): Long

    @Insert
    suspend fun insertStandards(standards: List<StandardEntity>)

    @Update
    suspend fun updateStandard(standard: StandardEntity)

    @Query("SELECT * FROM standards ORDER BY testCode ASC, minAge ASC")
    fun observeStandards(): Flow<List<StandardEntity>>

    @Query("SELECT * FROM standards ORDER BY testCode ASC, minAge ASC")
    suspend fun standards(): List<StandardEntity>

    @Query("SELECT COUNT(*) FROM standards")
    suspend fun standardCount(): Int

    // gender به صورت نام enum ذخیره می‌شود (MALE / FEMALE)
    @Query(
        "SELECT * FROM standards WHERE testCode = :code AND gender = :gender " +
            "AND minAge <= :age AND maxAge >= :age LIMIT 1",
    )
    suspend fun standardFor(code: String, gender: String, age: Int): StandardEntity?

    @Query(
        "SELECT * FROM standards WHERE testCode = :code ORDER BY minAge ASC",
    )
    suspend fun standardsForTest(code: String): List<StandardEntity>

    // ---- آزمون‌های سفارشی مربی ----
    @Insert
    suspend fun insertCustomTest(test: CustomTestEntity): Long

    @Update
    suspend fun updateCustomTest(test: CustomTestEntity)

    @Query("DELETE FROM custom_tests WHERE id = :id")
    suspend fun deleteCustomTest(id: Long)

    @Query("SELECT * FROM custom_tests ORDER BY id ASC")
    fun observeCustomTests(): Flow<List<CustomTestEntity>>

    @Query("SELECT * FROM custom_tests ORDER BY id ASC")
    suspend fun customTests(): List<CustomTestEntity>

    @Query("SELECT * FROM custom_tests WHERE id = :id")
    suspend fun customTest(id: Long): CustomTestEntity?
}

@Dao
interface ExerciseDao {
    @Insert
    suspend fun insert(exercise: ExerciseEntity): Long

    @Insert
    suspend fun insertAll(exercises: List<ExerciseEntity>)

    @Update
    suspend fun update(exercise: ExerciseEntity)

    @Query("DELETE FROM exercises WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM exercises ORDER BY isFavorite DESC, category, name")
    fun observeAll(): Flow<List<ExerciseEntity>>

    @Query("SELECT * FROM exercises ORDER BY isFavorite DESC, category, name")
    suspend fun all(): List<ExerciseEntity>

    @Query("SELECT * FROM exercises WHERE id = :id")
    suspend fun getById(id: Long): ExerciseEntity?

    @Query(
        "SELECT * FROM exercises WHERE category = :category ORDER BY name",
    )
    fun observeByCategory(category: String): Flow<List<ExerciseEntity>>

    @Query(
        "SELECT * FROM exercises WHERE name LIKE '%' || :q || '%' " +
            "OR description LIKE '%' || :q || '%' OR muscles LIKE '%' || :q || '%' ORDER BY name",
    )
    fun search(q: String): Flow<List<ExerciseEntity>>

    @Query("SELECT COUNT(*) FROM exercises")
    suspend fun count(): Int
}

@Dao
interface ProgramDao {
    @Insert
    suspend fun insertProgram(program: WorkoutProgramEntity): Long

    @Update
    suspend fun updateProgram(program: WorkoutProgramEntity)

    @Insert
    suspend fun insertItems(items: List<ProgramItemEntity>)

    @Insert
    suspend fun insertItem(item: ProgramItemEntity): Long

    @Update
    suspend fun updateItem(item: ProgramItemEntity)

    @Query("DELETE FROM program_items WHERE id = :id")
    suspend fun deleteItem(id: Long)

    @Query("DELETE FROM program_items WHERE programId = :programId")
    suspend fun deleteItemsOf(programId: Long)

    @Query("DELETE FROM workout_programs WHERE id = :id")
    suspend fun deleteProgram(id: Long)

    @Query("SELECT * FROM workout_programs ORDER BY id DESC")
    fun observeAll(): Flow<List<WorkoutProgramEntity>>

    @Query("SELECT * FROM workout_programs ORDER BY id DESC")
    suspend fun all(): List<WorkoutProgramEntity>

    @Query("SELECT * FROM workout_programs WHERE id = :id")
    suspend fun getProgram(id: Long): WorkoutProgramEntity?

    @Query(
        "SELECT * FROM workout_programs WHERE profileId = :profileId " +
            "OR groupId IN (SELECT groupId FROM athletes_group WHERE profileId = :profileId) " +
            "ORDER BY id DESC",
    )
    fun observeForProfile(profileId: Long): Flow<List<WorkoutProgramEntity>>

    @Query("SELECT * FROM workout_programs WHERE groupId = :groupId ORDER BY id DESC")
    fun observeForGroup(groupId: Long): Flow<List<WorkoutProgramEntity>>

    @Query("SELECT * FROM program_items WHERE programId = :programId ORDER BY dayIndex, id")
    fun observeItems(programId: Long): Flow<List<ProgramItemEntity>>

    @Query("SELECT * FROM program_items WHERE programId = :programId ORDER BY dayIndex, id")
    suspend fun items(programId: Long): List<ProgramItemEntity>

    @Query("SELECT COUNT(*) FROM workout_programs")
    suspend fun count(): Int

    @Query("SELECT COUNT(*) FROM program_items")
    suspend fun itemCount(): Int
}
