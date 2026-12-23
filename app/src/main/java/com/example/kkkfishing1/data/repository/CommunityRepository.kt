package com.example.kkkfishing1.data.repository

import android.net.Uri
import com.example.kkkfishing1.data.model.BoardType
import com.example.kkkfishing1.data.model.CommunityPost
import com.example.kkkfishing1.data.model.FishSpecies
import com.example.kkkfishing1.data.model.PostCategory
import com.example.kkkfishing1.data.model.PostComment
import com.example.kkkfishing1.data.model.SeaRegion
import com.example.kkkfishing1.data.model.UserProfile
import kotlinx.coroutines.flow.Flow

enum class CommunityError {
    FIREBASE_NOT_CONFIGURED,
    PERMISSION_DENIED,
    STORAGE_UPLOAD_FAILED,
    NETWORK_ERROR,
    NOT_FOUND,
    UNKNOWN
}

sealed interface CommunityResult<out T> {
    data class Success<T>(val data: T) : CommunityResult<T>
    data class Failure(val error: CommunityError) : CommunityResult<Nothing>
}

data class CreatePostRequest(
    val boardType: BoardType,
    val category: PostCategory,
    val author: UserProfile,
    val title: String,
    val content: String,
    val seaRegion: SeaRegion?,
    val locationName: String,
    val fishSpecies: List<FishSpecies>,
    val photoUris: List<Uri>
)

interface CommunityRepository {
    fun observePosts(): Flow<List<CommunityPost>>
    fun observeComments(postId: String): Flow<List<PostComment>>
    suspend fun getPostById(postId: String): CommunityResult<CommunityPost>
    suspend fun createPost(request: CreatePostRequest): CommunityResult<CommunityPost>
    suspend fun deletePost(post: CommunityPost): CommunityResult<Unit>
    suspend fun addComment(postId: String, author: UserProfile, content: String): CommunityResult<PostComment>
    suspend fun deleteComment(postId: String, commentId: String): CommunityResult<Unit>
}
