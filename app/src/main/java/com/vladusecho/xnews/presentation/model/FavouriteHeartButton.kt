package com.vladusecho.xnews.presentation.model

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import com.vladusecho.xnews.R
import com.vladusecho.xnews.domain.models.Article

@Composable
fun FavouriteHeartButton(
    modifier: Modifier = Modifier,
    isFavourite: Boolean,
    article: Article,
    size: Int = 20,
    onToggleFavourite: (Article) -> Unit
)
{
    val imageVector = if (isFavourite) {
        ImageVector.vectorResource(R.drawable.ic_heart)
    } else {
        ImageVector.vectorResource(R.drawable.ic_empty_heart)
    }
    val tint = if (isFavourite) {
        Color.Unspecified
    } else {
        Color.White
    }
    Icon(
        imageVector = imageVector,
        contentDescription = "bookmark icon",
        tint = tint,
        modifier = modifier
            .clip(RoundedCornerShape(20))
            .clickable {
                onToggleFavourite(article)
            }
            .background(Color.Black.copy(alpha = 0.9f))
            .padding(4.dp)
            .size(size.dp)
    )
}