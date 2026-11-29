package dev.shiqan.materialwidgets.data

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class DataRepositoryTest {

    @Test
    fun defaultDataRepositoryEmitsAndroidSample() = runTest {
        val repository = DefaultDataRepository()
        assertEquals(listOf("Android"), repository.data.first())
    }
}
