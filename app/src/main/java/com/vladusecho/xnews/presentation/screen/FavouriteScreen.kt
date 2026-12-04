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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QuestionMark
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vladusecho.xnews.R
import com.vladusecho.xnews.presentation.customSnackbar.MySnackbarHost
import com.vladusecho.xnews.presentation.model.HeroFontFamily
import com.vladusecho.xnews.presentation.model.SecondaryArticleCard
import com.vladusecho.xnews.presentation.mySwiper.MySwiper
import com.vladusecho.xnews.presentation.mySwiper.SwipeActionType
import com.vladusecho.xnews.presentation.state.FavouriteState
import com.vladusecho.xnews.presentation.viewModel.FavouriteCommand
import com.vladusecho.xnews.presentation.viewModel.FavouriteViewModel
import com.vladusecho.xnews.presentation.viewModel.MainCommand
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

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
            Column {
                CenterAlignedTopAppBar(
                    title = {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Избранное",
                                fontFamily = HeroFontFamily,
                                fontWeight = FontWeight.Normal,
                                color = Color.Black,
                                fontSize = 19.sp,
                                lineHeight = 10.sp
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.White
                    ),
                    actions = {
                    },
                    navigationIcon = {
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 8.dp)
                                .clip(
                                    RoundedCornerShape(
                                        topStart = 0.dp,
                                        topEnd = 15.dp,
                                        bottomEnd = 0.dp,
                                        bottomStart = 15.dp
                                    )
                                )
                                .background(
                                    brush = Brush.verticalGradient(
                                        listOf(
                                            Color.Red,
                                            Color(0xff61070A)
                                        )
                                    )
                                )
                        ) {
                            Text(
                                text = "XNews",
                                fontFamily = HeroFontFamily,
                                fontWeight = FontWeight.Normal,
                                color = Color.White,
                                fontSize = 16.sp,
                                modifier = Modifier.padding(
                                    vertical = 8.dp,
                                    horizontal = 4.dp
                                )
                            )
                        }
                    }
                )
                HorizontalDivider(
                    modifier = Modifier,
                    thickness = 0.5.dp,
                    color = Color.Gray.copy(alpha = 0.5f)
                )
            }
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
                                }
                            }
                        }

                        items(
                            items = currentState.articles,
                            key = { it.id }
                        )
                        {
                            SecondaryArticleCard(
                                article = it,
                                onArticleClick = {}
                            )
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

