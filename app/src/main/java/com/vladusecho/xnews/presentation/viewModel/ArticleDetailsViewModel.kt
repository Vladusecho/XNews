package com.vladusecho.xnews.presentation.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vladusecho.xnews.domain.models.Article
import com.vladusecho.xnews.domain.usecases.AddToFavouriteUseCase
import com.vladusecho.xnews.domain.usecases.DeleteFromFavouriteUseCase
import com.vladusecho.xnews.domain.usecases.LoadFavouriteArticlesFlowUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ArticleDetailsViewModel @Inject constructor(
    private val loadFavouriteArticlesFlowUseCase: LoadFavouriteArticlesFlowUseCase,
    private val addToFavouriteUseCase: AddToFavouriteUseCase,
    private val deleteFromFavouriteUseCase: DeleteFromFavouriteUseCase
) : ViewModel() {

    val favouritesIds = loadFavouriteArticlesFlowUseCase()
        .map { articles ->
            articles.map { article -> article.id }.toSet()
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptySet()
        )

    fun processCommand(command: ArticleDetailsCommand) {
        when (command) {
            is ArticleDetailsCommand.ToggleFavourite -> {
                viewModelScope.launch {
                    if (favouritesIds.value.contains(command.article.id)) {
                        deleteFromFavouriteUseCase(command.article.id)
                    } else {
                        addToFavouriteUseCase(command.article)
                    }
                }
            }
        }
    }


}

sealed interface ArticleDetailsCommand {
    data class ToggleFavourite(val article: Article) : ArticleDetailsCommand
}