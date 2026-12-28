package com.oglcnkrty.core.local

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.oglcnkrty.core.local.news.ArticleEntity
import com.oglcnkrty.core.local.news.NewsDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ArticleDaoTest {

    private val database = Room.inMemoryDatabaseBuilder(
        InstrumentationRegistry.getInstrumentation().targetContext,
        NewsDatabase::class.java
    ).build()
    private val dao = database.articleDao()

    @After
    fun tearDown() = database.close()

    private fun entity(category: String, url: String, position: Int, fetchedAt: Long = 1) =
        ArticleEntity(category, url, position, "Title", "", "", null, "Source", 0, fetchedAt)

    @Test
    fun replacingACategoryLeavesTheOthersAlone() = runTest {
        dao.replaceCategory("A", listOf(entity("A", "old", 0)))
        dao.replaceCategory("B", listOf(entity("B", "other", 0)))

        dao.replaceCategory("A", listOf(entity("A", "2", 1, 5), entity("A", "1", 0, 5)))

        assertEquals(listOf("1", "2"), dao.observeByCategory("A").first().map { it.url })
        assertEquals(listOf("other"), dao.observeByCategory("B").first().map { it.url })
        assertEquals(5L, dao.lastFetchedAt("A"))
        assertNull(dao.lastFetchedAt("C"))
        assertNull(dao.findByUrl("old"))
    }

    @Test
    fun theSameArticleTwiceInOneAnswerIsStoredOnce() = runTest {
        dao.replaceCategory("A", listOf(entity("A", "1", 0), entity("A", "1", 1)))

        assertEquals(1, dao.observeByCategory("A").first().size)
    }
}
