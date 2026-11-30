package ir.ac.nmk.tarbiatbadani.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import ir.ac.nmk.tarbiatbadani.data.local.AppDatabase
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
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "tarbiat_badani.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun userDao(db: AppDatabase): UserDao = db.userDao()
    @Provides fun profileDao(db: AppDatabase): ProfileDao = db.profileDao()
    @Provides fun guardianDao(db: AppDatabase): GuardianDao = db.guardianDao()
    @Provides fun groupDao(db: AppDatabase): GroupDao = db.groupDao()
    @Provides fun athleteGroupDao(db: AppDatabase): AthleteGroupDao = db.athleteGroupDao()
    @Provides fun testDao(db: AppDatabase): TestDao = db.testDao()
    @Provides fun exerciseDao(db: AppDatabase): ExerciseDao = db.exerciseDao()
    @Provides fun programDao(db: AppDatabase): ProgramDao = db.programDao()
    @Provides fun attendanceDao(db: AppDatabase): AttendanceDao = db.attendanceDao()
    @Provides fun healthDao(db: AppDatabase): HealthDao = db.healthDao()
    @Provides fun reportDao(db: AppDatabase): ReportDao = db.reportDao()
}
