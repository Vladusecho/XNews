package com.vladusecho.xnews.presentation.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QuestionMark
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vladusecho.xnews.presentation.customSnackbar.MySnackbarHost
import com.vladusecho.xnews.presentation.mySwiper.MySwiper
import com.vladusecho.xnews.presentation.mySwiper.SwipeActionType
import com.vladusecho.xnews.presentation.state.FavouriteState
import com.vladusecho.xnews.presentation.viewModel.FavouriteCommand
import com.vladusecho.xnews.presentation.viewModel.FavouriteViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavouriteScreen(
    viewModel: FavouriteViewModel = hiltViewModel()
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showDialog by remember { mutableStateOf(false) }

    val state = viewModel.state.collectAsStateWithLifecycle()
    val currentState = state.value

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Избранное") },
                actions = {
                    IconButton({
                        showDialog = true
                    }) {
                        Icon(
                            imageVector = Icons.Default.QuestionMark,
                            contentDescription = null
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.onSecondary)
                .padding(paddingValues)
                .border(BorderStroke(0.5.dp, MaterialTheme.colorScheme.onSecondary))
        ) {
            LazyColumn {
                when (currentState) {
                    FavouriteState.Initial -> {}
                    FavouriteState.Loading -> {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(top = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Загрузка...")
                            }
                        }
                    }

                    is FavouriteState.Content -> {

                        if (currentState.articles.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier.padding(16.dp)
                                ) {
                                    Text("Смахните любую статью влево, чтобы добавить ее в избранное!")
                                }
                            }
                        }

                        items(
                            items = currentState.articles,
                            key = { it.id })
                        {
                            Box(
                                modifier = Modifier.animateItem()
                            ) {
                                MySwiper(
                                    article = it,
                                    swipeActionType = SwipeActionType.DELETE_FROM_FAVOURITE
                                ) {
                                    viewModel.processCommand(FavouriteCommand.DeleteFromFavourite(it.id))
                                    scope.launch {
                                        snackbarHostState.showSnackbar("\uD83D\uDDD1\uFE0F Успешно удалено!")
                                    }
                                }
                            }
                        }
                    }
                }
            }
            MySnackbarHost(
                snackbarHostState = snackbarHostState,
                modifier = Modifier
                    .padding(10.dp)
                    .align(Alignment.BottomCenter)
            )
        }
    }
    if (showDialog) {
        BasicAlertDialog(
            onDismissRequest = { showDialog = false },
            properties = DialogProperties()
        ) {
            Card(
            ) {
                Column(
                    modifier = Modifier.padding(15.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Смахните влево, чтобы удалить статью из избранного!")
                    TextButton(
                        onClick = { showDialog = false }
                    ) {
                        Text("Спасибо!")
                    }
                }
            }
        }
    }
}

