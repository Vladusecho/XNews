package com.vladusecho.xnews.presentation.screen

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vladusecho.xnews.domain.models.Article
import com.vladusecho.xnews.presentation.model.FavouriteHeartButton
import com.vladusecho.xnews.presentation.model.HeroFontFamily
import com.vladusecho.xnews.presentation.viewModel.ArticleDetailsCommand
import com.vladusecho.xnews.presentation.viewModel.ArticleDetailsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArticleDetailsScreen(
    viewModel: ArticleDetailsViewModel = hiltViewModel(),
    article: Article,
    onBackClick: () -> Unit
) {

    val context = LocalContext.current
    val favouritesIds = viewModel.favouritesIds.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            Column {
                CenterAlignedTopAppBar(
                    title = {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Подробности",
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
                        IconButton({
                            val sendIntent: Intent = Intent().apply {
                                action = Intent.ACTION_SEND
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "${article.title}\n\nЧитать далее: ${article.url}"
                                )
                                type = "text/plain"
                            }
                            val shareIntent =
                                Intent.createChooser(sendIntent, "Поделиться новостью")
                            context.startActivity(shareIntent)
                        }) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "share icon",
                                tint = Color.Black
                            )
                        }
                        FavouriteHeartButton(
                            article = article,
                            isFavourite = favouritesIds.value.contains(article.id),
                            onToggleFavourite = {
                                viewModel.processCommand(ArticleDetailsCommand.ToggleFavourite(it))
                            },
                            modifier = Modifier,
                            notFavouriteColor = Color.Black,
                            backgroundColor = Color.Transparent,
                            size = 24
                        )

                    },
                    navigationIcon = {
                        IconButton({
                            onBackClick()
                        }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "back icon",
                                tint = Color.Black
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
                .padding(top = paddingValues.calculateTopPadding())
                .background(color = Color.White)
        ) {

        }
    }
}
