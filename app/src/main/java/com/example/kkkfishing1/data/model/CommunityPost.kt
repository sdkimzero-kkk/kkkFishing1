package com.example.kkkfishing1.data.model

data class CommunityPost(
    val postId: String,
    val boardType: BoardType,
    val category: PostCategory,
    val authorUid: String,
    val authorNickname: String,
    val title: String,
    val content: String,
    val seaRegion: SeaRegion?,
    val locationName: String,
    val fishSpecies: List<FishSpecies>,
    val imageUrls: List<String>,
    val imagePaths: List<String>,
    val commentCount: Int,
    val createdAtEpochMs: Long
)

data class PostComment(
    val commentId: String,
    val postId: String,
    val authorUid: String,
    val authorNickname: String,
    val content: String,
    val createdAtEpochMs: Long
)
