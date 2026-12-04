package com.vladusecho.xnews.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow


@Dao
interface Dao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addToFavourite(articleModel: ArticleModel)

    @Query("DELETE FROM favourite_articles WHERE id=:id")
    suspend fun deleteFromFavourite(id: String)

    @Query("SELECT * FROM favourite_articles")
    fun getFavouriteArticles(): List<ArticleModel>

    @Query("SELECT * FROM favourite_articles")
    fun getFavouriteArticlesFlow(): Flow<List<ArticleModel>>

    @Query("SELECT url FROM favourite_articles")
    suspend fun checkDuplicates(): List<String>
}