package com.luxe.music

import com.luxe.music.data.db.dao.PlaylistDao
import com.luxe.music.data.db.dao.SongDao
import com.luxe.music.data.db.entity.Playlist
import com.luxe.music.data.repository.PlaylistRepositoryImpl
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PlaylistRepositoryTest {

    @Test
    fun `insert and get playlist`() = runBlocking {
        val playlistDao = mockk<PlaylistDao>()
        val songDao = mockk<SongDao>()
        val scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main)
        val repo = PlaylistRepositoryImpl(playlistDao, songDao, scope)

        val playlist = Playlist(
            id = "pl-test-1", name = "Test Playlist", description = "A test playlist",
            songIds = "[\"song-1\",\"song-2\"]", sortOrder = "manual"
        )

        every { playlistDao.insert(playlist) } returns 1L
        every { playlistDao.getById("pl-test-1") } returns playlist

        val result = repo.insert(playlist)
        val fetched = repo.getById("pl-test-1")

        assertEquals(1L, result)
        assertEquals(playlist, fetched)
        verify { playlistDao.insert(playlist) }
        verify { playlistDao.getById("pl-test-1") }
    }

    @Test
    fun `delete playlist`() = runBlocking {
        val playlistDao = mockk<PlaylistDao>()
        val songDao = mockk<SongDao>()
        val scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main)
        val repo = PlaylistRepositoryImpl(playlistDao, songDao, scope)

        every { playlistDao.deleteById("pl-test-1") } returns 1

        val result = repo.deleteById("pl-test-1")

        assertEquals(1, result)
        verify { playlistDao.deleteById("pl-test-1") }
    }

    @Test
    fun `get all returns empty when none`() = runBlocking {
        val playlistDao = mockk<PlaylistDao>()
        val songDao = mockk<SongDao>()
        val scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main)
        val repo = PlaylistRepositoryImpl(playlistDao, songDao, scope)

        every { playlistDao.getAll() } returns emptyList()

        val result = repo.getAll()

        assertEquals(0, result.size)
    }
}
