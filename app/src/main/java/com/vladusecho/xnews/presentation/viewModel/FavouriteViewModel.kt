package com.vladusecho.xnews.presentation.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vladusecho.xnews.domain.models.Article
import com.vladusecho.xnews.domain.usecases.AddToFavouriteUseCase
import com.vladusecho.xnews.domain.usecases.DeleteFromFavouriteUseCase
import com.vladusecho.xnews.domain.usecases.LoadFavouriteArticlesFlowUseCase
import com.vladusecho.xnews.presentation.state.FavouriteState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FavouriteViewModel @Inject constructor(
    private val deleteFromFavouriteUseCase: DeleteFromFavouriteUseCase,
    private val loadFavouriteArticlesFlowUseCase: LoadFavouriteArticlesFlowUseCase,
) : ViewModel() {

    val state: StateFlow<FavouriteState> = loadFavouriteArticlesFlowUseCase()
        .map {
            FavouriteState.Content(it)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = FavouriteState.Initial
        )

    fun processCommand(command: FavouriteCommand) {
        when (command) {
            is FavouriteCommand.ToggleFavourite -> {
                viewModelScope.launch {
                   deleteFromFavouriteUseCase(command.article.id)
                }
            }
        }
    }
}

sealed interface FavouriteCommand {

    data class ToggleFavourite(val article: Article) : FavouriteCommand
}