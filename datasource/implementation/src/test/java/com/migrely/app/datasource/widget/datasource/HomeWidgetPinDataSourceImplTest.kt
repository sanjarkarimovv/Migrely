package com.migrely.app.datasource.widget.datasource

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.kotlin.anyOrNull
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.doThrow
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify

class HomeWidgetPinDataSourceImplTest {
    private val provider: ComponentName = mock()

    @Test
    fun `Given a launcher that can pin then supported`() {
        val manager: AppWidgetManager = mock { on { isRequestPinAppWidgetSupported } doReturn true }

        assertTrue(HomeWidgetPinDataSourceImpl(manager, provider).isPinSupported())
    }

    @Test
    fun `Given a launcher that cannot pin then not supported`() {
        val manager: AppWidgetManager =
            mock { on { isRequestPinAppWidgetSupported } doReturn false }

        assertFalse(HomeWidgetPinDataSourceImpl(manager, provider).isPinSupported())
    }

    /** A phone without widgets has no AppWidgetManager. */
    @Test
    fun `Given no widget service then not supported, and a request does nothing`() {
        val classUnderTest = HomeWidgetPinDataSourceImpl(null, provider)

        assertFalse(classUnderTest.isPinSupported())
        classUnderTest.requestPin()
    }

    @Test
    fun `Given the service fails then not supported`() {
        val manager: AppWidgetManager = mock {
            on { isRequestPinAppWidgetSupported } doThrow IllegalStateException()
        }

        assertFalse(HomeWidgetPinDataSourceImpl(manager, provider).isPinSupported())
    }

    @Test
    fun `When a pin is requested then the launcher is asked for the widget, no callback`() {
        val manager: AppWidgetManager = mock()

        HomeWidgetPinDataSourceImpl(manager, provider).requestPin()

        verify(manager).requestPinAppWidget(eq(provider), anyOrNull(), eq(null))
    }

    /** Android refuses when Migrely is not in the foreground or the user is locked; nothing shows then. */
    @Test
    fun `Given Android refuses the request then nothing fails`() {
        val manager: AppWidgetManager = mock {
            on { requestPinAppWidget(eq(provider), anyOrNull(), anyOrNull()) } doThrow
                IllegalStateException()
        }

        HomeWidgetPinDataSourceImpl(manager, provider).requestPin()
    }
}
