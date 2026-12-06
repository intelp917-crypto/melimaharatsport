package ir.ac.nmk.tarbiatbadani.data.local

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import ir.ac.nmk.tarbiatbadani.data.local.dao.AttendanceDao
import ir.ac.nmk.tarbiatbadani.data.local.dao.AthleteGroupDao
import ir.ac.nmk.tarbiatbadani.data.local.dao.ExerciseDao
import ir.ac.nmk.tarbiatbadani.data.local.dao.GroupDao
import ir.ac.nmk.tarbiatbadani.data.local.dao.GuardianDao
import ir.ac.nmk.tarbiatbadani.data.local.dao.HealthDao
import ir.ac.nmk.tarbiatbadani.data.local.dao.ProfileDao
import ir.ac.nmk.tarbiatbadani.data.local.dao.ProgramDao
import ir.ac.nmk.tarbiatbadani.data.local.dao.ReportDao
import ir.ac.nmk.tarbiatbadani.data.local.dao.TestDao
import ir.ac.nmk.tarbiatbadani.data.local.dao.UserDao
import ir.ac.nmk.tarbiatbadani.data.local.entity.AttendanceEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.AthleteGroupEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.CustomTestEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.ExerciseEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.GroupEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.GuardianEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.HealthNoteEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.InjuryEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.ProfileEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.ProgramItemEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.ReportEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.StandardEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.TestEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.TestResultEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.UserEntity
import ir.ac.nmk.tarbiatbadani.data.local.entity.WorkoutProgramEntity

@Database(
    entities = [
        UserEntity::class,
        ProfileEntity::class,
        GuardianEntity::class,
        GroupEntity::class,
        AthleteGroupEntity::class,
        TestEntity::class,
        TestResultEntity::class,
        StandardEntity::class,
        ExerciseEntity::class,
        CustomTestEntity::class,
        WorkoutProgramEntity::class,
        ProgramItemEntity::class,
        AttendanceEntity::class,
        InjuryEntity::class,
        HealthNoteEntity::class,
        ReportEntity::class,
    ],
    version = 2,
    autoMigrations = [AutoMigration(from = 1, to = 2)],
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun profileDao(): ProfileDao
    abstract fun guardianDao(): GuardianDao
    abstract fun groupDao(): GroupDao
    abstract fun athleteGroupDao(): AthleteGroupDao
    abstract fun testDao(): TestDao
    abstract fun exerciseDao(): ExerciseDao
    abstract fun programDao(): ProgramDao
    abstract fun attendanceDao(): AttendanceDao
    abstract fun healthDao(): HealthDao
    abstract fun reportDao(): ReportDao
}
