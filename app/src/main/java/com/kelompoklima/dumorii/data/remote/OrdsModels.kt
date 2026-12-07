package com.kelompoklima.dumorii.data.remote

import com.google.gson.annotations.SerializedName

// Pembungkus standar JSON dari Oracle APEX ORDS
data class OrdsResponse<T>(
    val items: List<T>
)

// 1. Tabel USERS
data class UserItem(
    val id: Int? = null,
    val username: String,
    val email: String,
    val password: String,
    @SerializedName("display_name") val displayName: String? = null,
    @SerializedName("photo_url") val photoUrl: String? = null
)

// 2. Tabel BABS
data class BabItem(
    val id: Int? = null,
    @SerializedName("user_id") val userId: Int,
    val number: Int,
    val title: String,
    val category: String,
    val content: String,
    val status: String,
    @SerializedName("is_bookmarked") val isBookmarked: String
)

// 3. Tabel LEVELS
data class LevelItem(
    val id: Int? = null,
    @SerializedName("user_id") val userId: Int? = null,
    @SerializedName("level_number") val levelNumber: Int? = null,
    @SerializedName("x_fraction") val xFraction: Float? = null,
    @SerializedName("y_dp") val yDp: Float? = null,
    val status: String? = null,
    val stars: Int? = null
)

// 4. Tabel QUESTIONS
data class QuestionItem(
    val id: Int? = null,
    @SerializedName("level_id") val levelId: Int,
    @SerializedName("game_type") val gameType: String,
    val prompt: String,
    @SerializedName("image_url") val imageUrl: String? = null,
    @SerializedName("correct_answer") val correctAnswer: String,
    @SerializedName("options_json") val optionsJson: String
)