package com.vladusecho.xnews.presentation.viewModel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vladusecho.xnews.domain.models.Article
import com.vladusecho.xnews.domain.usecases.LoadSomeMainArticlesUseCase
import com.vladusecho.xnews.presentation.viewModel.MainState.Content
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(FlowPreview::class)
@HiltViewModel
class MainViewModel @Inject constructor(
    private val loadSomeMainArticlesUseCase: LoadSomeMainArticlesUseCase
) : ViewModel() {

    private val _state = MutableStateFlow<MainState>(MainState.Initial)
    val state = _state.asStateFlow()

    val time = MutableStateFlow(System.currentTimeMillis())

    val lastIndex = MutableStateFlow("-1")

    val isLoadingMore = MutableStateFlow(false)

    val page = MutableStateFlow(2)

    val mainContent = MutableStateFlow(mutableListOf<MainContent>())

    init {
        loadArticles()
    }

    private fun loadArticles() {
        Log.d("viewmodel", "work")
        viewModelScope.launch {
            _state.value = MainState.Loading
            try {
                coroutineScope {
                    val russiaDeferred = async { loadSomeMainArticlesUseCase("Россия", 10) }
                    val sportsDeferred = async { loadSomeMainArticlesUseCase("Спорт", 10) }
                    val businessDeferred = async { loadSomeMainArticlesUseCase("Бизнес", 10) }
                    val scienceDeferred = async { loadSomeMainArticlesUseCase("Наука", 10) }
                    val worldDeferred = async { loadSomeMainArticlesUseCase("Новости", 10) }
                    val russiaNews = russiaDeferred.await()
                    val sportsNews = sportsDeferred.await()
                    val businessNews = businessDeferred.await()
                    val scienceNews = scienceDeferred.await()
                    val worldNews = worldDeferred.await()
                    mainContent.value = mutableListOf(
                        MainContent(
                            title = "Россия",
                            articles = russiaNews,
                            isRow = true
                        ),
                        MainContent(
                            title = "Спорт",
                            articles = sportsNews,
                            isRow = false
                        ),
                        MainContent(
                            title = "Бизнес",
                            articles = businessNews,
                            isRow = true
                        ),
                        MainContent(
                            title = "Наука",
                            articles = scienceNews,
                            isRow = false
                        ),
                        MainContent(
                            title = "Новости",
                            articles = worldNews,
                            isInfinityColumn = true
                        )
                    )
                    lastIndex.value = worldNews.lastOrNull()?.id ?: "-1"
                    _state.value = Content(mainContent.value.filter { it.articles.isNotEmpty() })
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.value = MainState.Error(e.message ?: "Unknown error")
            }
        }
    }


    fun processCommand(mainCommand: MainCommand) {
        when (mainCommand) {
            is MainCommand.LoadOthersNews -> {
                viewModelScope.launch {
                    try {
                        if (!isLoadingMore.value) {
                            Log.d("LaunchedEffect", "view model work")
                            isLoadingMore.value = true
                            val othersNews = loadSomeMainArticlesUseCase("Новости", 10, page.value)
                            mainContent.update { prev ->
                                (prev + MainContent(
                                    title = "Новости",
                                    articles = othersNews,
                                    isInfinityColumn = true,
                                    isTitleInvisible = true
                                )) as MutableList<MainContent>
                            }
                            lastIndex.value = othersNews.lastOrNull()?.id ?: "-1"
                            _state.value = Content(mainContent.value)
                            page.value++
                            isLoadingMore.value = false
                        }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        _state.value = MainState.Error(e.message ?: "Unknown error")
                    } finally {
                        isLoadingMore.value = false
                    }
                }
            }

            MainCommand.RefreshNews -> {
                loadArticles()
                page.value = 2
                time.value = System.currentTimeMillis()
                isLoadingMore.value = false
            }
        }
    }
}

sealed interface MainCommand {

    data object LoadOthersNews : MainCommand

    data object RefreshNews : MainCommand
}

sealed interface MainState {

    data object Initial : MainState

    data object Loading : MainState

    data class Error(val error: String) : MainState

    data class Content(
        val content: List<MainContent>
    ) : MainState
}

data class MainContent(
    val articles: List<Article>,
    val title: String,
    val isRow: Boolean = false,
    val isInfinityColumn: Boolean = false,
    val isTitleInvisible: Boolean = false
)
