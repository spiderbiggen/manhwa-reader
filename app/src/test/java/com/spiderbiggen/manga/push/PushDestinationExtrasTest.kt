package com.spiderbiggen.manga.push

import android.app.Application
import android.content.Intent
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.spiderbiggen.manga.domain.model.id.SeriesId
import com.spiderbiggen.manga.domain.model.push.PushDestination
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(application = Application::class)
class PushDestinationExtrasTest {
    private val series = PushDestination.Series(SeriesId("0198a1"))

    @Test
    fun `given a destination in an intent when read then it is the same`() {
        listOf(series, PushDestination.Favorites).forEach {
            assertEquals(it, Intent().putPushDestination(it).pushDestination())
        }
    }

    @Test
    fun `given an intent from the launcher when read then there is no destination`() {
        assertNull(Intent(Intent.ACTION_MAIN).pushDestination())
    }

    @Test
    fun `given an intent delivered again from the recent apps when read then it is ignored`() {
        val intent =
            Intent().putPushDestination(series).addFlags(Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY)

        assertNull(intent.pushDestination())
    }

    @Test
    fun `given an id that is not one when read then it is ignored`() {
        val forged = PushDestination.Series(SeriesId("../auth"))

        assertNull(Intent().putPushDestination(forged).pushDestination())
    }
}
