package com.migrely.app.di

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import com.migrely.app.datasource.widget.datasource.HomeWidgetPinDataSource
import com.migrely.app.datasource.widget.datasource.HomeWidgetPinDataSourceImpl
import com.migrely.app.widget.StartAttackWidgetProvider
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent

/** Settings' row that adds the "Migraine started" widget (BRD D316, design D6); the app names its provider. */
@Module
@InstallIn(SingletonComponent::class)
internal object HomeWidgetPinDataSourceModule {
    @Provides
    fun providesHomeWidgetPinDataSource(
        @ApplicationContext context: Context
    ): HomeWidgetPinDataSource = HomeWidgetPinDataSourceImpl(
        AppWidgetManager.getInstance(context),
        ComponentName(context, StartAttackWidgetProvider::class.java)
    )
}
