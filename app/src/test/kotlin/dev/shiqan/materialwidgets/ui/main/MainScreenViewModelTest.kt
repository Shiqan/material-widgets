package dev.shiqan.materialwidgets.ui.main

import dev.shiqan.materialwidgets.data.DataRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MainScreenViewModelTest {

  private val testDispatcher = UnconfinedTestDispatcher()

  @Before
  fun setUp() {
    Dispatchers.setMain(testDispatcher)
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun uiState_initiallyLoading() = runTest {
    val viewModel = MainScreenViewModel(FakeDataRepository(flow { }))
    assertEquals(MainScreenUiState.Loading, viewModel.uiState.first())
  }

  @Test
  fun uiState_emitsSuccessWhenRepositoryEmits() = runTest {
    val items = listOf("Sample", "Widget")
    val viewModel = MainScreenViewModel(FakeDataRepository(flow { emit(items) }))

    val state = viewModel.uiState.first { it !is MainScreenUiState.Loading }
    assertEquals(MainScreenUiState.Success(items), state)
  }

  @Test
  fun uiState_emitsErrorWhenRepositoryThrows() = runTest {
    val failure = IllegalStateException("boom")
    val viewModel = MainScreenViewModel(FakeDataRepository(flow { throw failure }))

    val state = viewModel.uiState.first { it !is MainScreenUiState.Loading }
    assertTrue(state is MainScreenUiState.Error)
    assertEquals(failure, (state as MainScreenUiState.Error).throwable)
  }
}

private class FakeDataRepository(
  override val data: Flow<List<String>>,
) : DataRepository
