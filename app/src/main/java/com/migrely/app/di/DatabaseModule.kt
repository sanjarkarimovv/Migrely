package com.migrely.app.di

import android.content.Context
import androidx.room.Room
import com.migrely.app.datasource.attack.dao.AttackDao
import com.migrely.app.datasource.attack.datasource.AttackDataSource
import com.migrely.app.datasource.attack.datasource.AttackDataSourceImpl
import com.migrely.app.datasource.attack.datasource.SessionReportingAttackDataSource
import com.migrely.app.datasource.attack.mapper.AttackLocalMapper
import com.migrely.app.datasource.clock.datasource.ClockDataSource
import com.migrely.app.datasource.clock.datasource.ClockDataSourceImpl
import com.migrely.app.datasource.database.MigrelyDatabase
import com.migrely.app.datasource.daymark.dao.DayMarkDao
import com.migrely.app.datasource.daymark.datasource.DayMarkDataSource
import com.migrely.app.datasource.daymark.datasource.DayMarkDataSourceImpl
import com.migrely.app.datasource.daymark.datasource.SessionReportingDayMarkDataSource
import com.migrely.app.datasource.daymark.mapper.DayMarkLocalMapper
import com.migrely.app.datasource.doctorvisit.datasource.DoctorVisitDataSource
import com.migrely.app.datasource.doctorvisit.datasource.DoctorVisitDataSourceImpl
import com.migrely.app.datasource.doctorvisit.mapper.DoctorVisitLocalMapper
import com.migrely.app.datasource.entry.datasource.EntrySavesDataSource
import com.migrely.app.datasource.entry.datasource.EntrySavesDataSourceImpl
import com.migrely.app.datasource.medication.dao.MedicationDao
import com.migrely.app.datasource.medication.datasource.MedicationDataSource
import com.migrely.app.datasource.medication.datasource.MedicationDataSourceImpl
import com.migrely.app.datasource.medication.datasource.SessionReportingMedicationDataSource
import com.migrely.app.datasource.medication.mapper.MedicationLocalMapper
import com.migrely.app.datasource.medication.mapper.OveruseNoticeLocalMapper
import com.migrely.app.datasource.reminder.dao.ReminderSettingsDao
import com.migrely.app.datasource.reminder.datasource.ReminderSettingsDataSource
import com.migrely.app.datasource.reminder.datasource.ReminderSettingsDataSourceImpl
import com.migrely.app.datasource.reminder.mapper.ReminderSettingsLocalMapper
import com.migrely.app.datasource.session.datasource.SessionSavesDataSource
import com.migrely.app.datasource.session.datasource.SessionSavesDataSourceImpl
import com.migrely.app.datasource.tag.dao.TagDao
import com.migrely.app.datasource.tag.datasource.TagDataSource
import com.migrely.app.datasource.tag.datasource.TagDataSourceImpl
import com.migrely.app.datasource.tag.mapper.CustomTagLocalMapper
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object DatabaseModule {
    // No fallbackToDestructiveMigration: an app update must never delete logged attacks (BRD EC-STO-01).
    @Provides
    @Singleton
    fun providesMigrelyDatabase(@ApplicationContext context: Context): MigrelyDatabase =
        Room.databaseBuilder(context, MigrelyDatabase::class.java, MigrelyDatabase.NAME).build()

    @Provides
    fun providesAttackDao(database: MigrelyDatabase): AttackDao = database.attackDao()

    /** One per process: every diary write reports to it, and the review rules read it (BRD D306, design D2). */
    @Provides
    @Singleton
    fun providesSessionSavesDataSource(): SessionSavesDataSource = SessionSavesDataSourceImpl()

    @Provides
    fun providesEntrySavesDataSource(database: MigrelyDatabase): EntrySavesDataSource =
        EntrySavesDataSourceImpl(database.entrySaveDao())

    @Provides
    fun providesAttackDataSource(
        attackDao: AttackDao,
        sessionSavesDataSource: SessionSavesDataSource
    ): AttackDataSource = SessionReportingAttackDataSource(
        AttackDataSourceImpl(attackDao, AttackLocalMapper()),
        sessionSavesDataSource
    )

    @Provides
    fun providesTagDao(database: MigrelyDatabase): TagDao = database.tagDao()

    @Provides
    fun providesTagDataSource(tagDao: TagDao): TagDataSource = TagDataSourceImpl(
        tagDao,
        CustomTagLocalMapper()
    )

    @Provides
    fun providesMedicationDao(database: MigrelyDatabase): MedicationDao = database.medicationDao()

    @Provides
    fun providesMedicationDataSource(
        medicationDao: MedicationDao,
        sessionSavesDataSource: SessionSavesDataSource
    ): MedicationDataSource = SessionReportingMedicationDataSource(
        MedicationDataSourceImpl(
            medicationDao,
            MedicationLocalMapper(),
            OveruseNoticeLocalMapper()
        ),
        sessionSavesDataSource
    )

    @Provides
    fun providesDayMarkDao(database: MigrelyDatabase): DayMarkDao = database.dayMarkDao()

    @Provides
    fun providesDayMarkDataSource(
        dayMarkDao: DayMarkDao,
        sessionSavesDataSource: SessionSavesDataSource
    ): DayMarkDataSource = SessionReportingDayMarkDataSource(
        DayMarkDataSourceImpl(dayMarkDao, DayMarkLocalMapper()),
        sessionSavesDataSource
    )

    @Provides
    fun providesReminderSettingsDao(database: MigrelyDatabase): ReminderSettingsDao =
        database.reminderSettingsDao()

    @Provides
    fun providesReminderSettingsDataSource(
        reminderSettingsDao: ReminderSettingsDao
    ): ReminderSettingsDataSource =
        ReminderSettingsDataSourceImpl(reminderSettingsDao, ReminderSettingsLocalMapper())

    @Provides
    fun providesDoctorVisitDataSource(database: MigrelyDatabase): DoctorVisitDataSource =
        DoctorVisitDataSourceImpl(database.doctorVisitDao(), DoctorVisitLocalMapper())

    @Provides
    fun providesClockDataSource(): ClockDataSource = ClockDataSourceImpl()
}
