package com.luxe.music

import com.luxe.music.data.db.entity.Song
import com.luxe.music.data.repository.SongRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SongRepositoryTest {

    @Test
    fun `insert and get song`() = runBlocking {
        val dao = mockk<com.luxe.music.data.db.dao.SongDao>()
        val scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main)
        val repo = com.luxe.music.data.repository.SongRepositoryImpl(dao, scope)
        
        val song = Song(
            id = "test-id", folderUri = "content://test", name = "test.mp3",
            title = "Test Song", artist = "Test Artist", album = "Test Album",
            mimeType = "audio/mpeg", sizeBytes = 1000, lastModified = System.currentTimeMillis()
        )
        
        every { dao.insert(song) } returns 1L
        every { dao.getById("test-id") } returns song
        
        repo.insert(song)
        val result = repo.getById("test-id")
        
        assertEquals(song, result)
        verify { dao.insert(song) }
        verify { dao.getById("test-id") }
    }
    
    @Test
    fun `delete song`() = runBlocking {
        val dao = mockk<com.luxe.music.data.db.dao.SongDao>()
        val scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main)
        val repo = com.luxe.music.data.repository.SongRepositoryImpl(dao, scope)
        
        every { dao.deleteById("test-id") } returns 1
        
        val result = repo.deleteById("test-id")
        
        assertEquals(1, result)
        verify { dao.deleteById("test-id") }
    }
}