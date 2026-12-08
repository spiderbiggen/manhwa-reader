package com.spiderbiggen.manga.push

import android.app.Application
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.android.gms.tasks.TaskCompletionSource
import java.io.IOException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(application = Application::class)
class FirebaseInstallationIdSourceTest {
    private val task = TaskCompletionSource<String>()
    private val source = FirebaseInstallationIdSource { task.task }

    @Test
    fun `given Firebase has an installation ID when asked then it is returned`() {
        assertEquals("installation-id", current { task.setResult("installation-id") }.getOrNull())
    }

    @Test
    fun `given Firebase has no installation ID when asked then it fails`() {
        val error = IOException("unavailable")

        assertEquals(error.message, current { task.setException(error) }.exceptionOrNull()?.message)
    }

    private fun current(answer: () -> Unit): Result<String> = runBlocking {
        val result = async(start = CoroutineStart.UNDISPATCHED) { runCatching { source.current() } }
        answer()
        // Firebase answers on the main thread.
        shadowOf(android.os.Looper.getMainLooper()).idle()
        result.await()
    }
}
