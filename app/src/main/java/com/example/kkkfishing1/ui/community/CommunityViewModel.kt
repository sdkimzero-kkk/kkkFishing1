package com.example.kkkfishing1.ui.community

import android.net.Uri
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.kkkfishing1.R
import com.example.kkkfishing1.data.model.BoardType
import com.example.kkkfishing1.data.model.CommunityPost
import com.example.kkkfishing1.data.model.FishSpecies
import com.example.kkkfishing1.data.model.PostCategory
import com.example.kkkfishing1.data.model.PostComment
import com.example.kkkfishing1.data.model.SeaRegion
import com.example.kkkfishing1.data.model.UserProfile
import com.example.kkkfishing1.data.repository.CommunityError
import com.example.kkkfishing1.data.repository.CommunityRepository
import com.example.kkkfishing1.data.repository.CommunityResult
import com.example.kkkfishing1.data.repository.CreatePostRequest
import com.example.kkkfishing1.domain.PostValidator
import com.example.kkkfishing1.platform.ExtractedPhotoLocation
import com.example.kkkfishing1.platform.PhotoLocationExtractor
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CommunityFeedUiState(
    val allPosts: List<CommunityPost> = emptyList(),
    val isLoading: Boolean = true
) {
    val recentHomePosts: List<CommunityPost>
        get() = allPosts.take(5)

    fun chatPosts(category: PostCategory?): List<CommunityPost> {
        val chatOnly = allPosts.filter { it.boardType == BoardType.CHAT }
        return if (category == null) chatOnly else chatOnly.filter { it.category == category }
    }

    fun catchPhotoPosts(species: FishSpecies?): List<CommunityPost> {
        val catchOnly = allPosts.filter { it.boardType == BoardType.CATCH_PHOTO }
        return if (species == null) catchOnly else catchOnly.filter { species in it.fishSpecies }
    }

    fun myPosts(uid: String): List<CommunityPost> {
        return allPosts.filter { it.authorUid == uid }
    }
}

data class PostDetailUiState(
    val post: CommunityPost? = null,
    val comments: List<PostComment> = emptyList(),
    val isLoading: Boolean = false,
    val isNotFound: Boolean = false,
    val isSubmittingComment: Boolean = false,
    val isDeleting: Boolean = false,
    @param:StringRes val errorMessageResId: Int? = null
)

data class PostComposerUiState(
    val isSubmitting: Boolean = false,
    @param:StringRes val errorMessageResId: Int? = null
)

class CommunityViewModel(
    private val repository: CommunityRepository,
    private val photoLocationExtractor: PhotoLocationExtractor? = null
) : ViewModel() {

    private val _feedState = MutableStateFlow(CommunityFeedUiState())
    val feedState: StateFlow<CommunityFeedUiState> = _feedState.asStateFlow()

    private val _detailState = MutableStateFlow(PostDetailUiState())
    val detailState: StateFlow<PostDetailUiState> = _detailState.asStateFlow()

    private val _composerState = MutableStateFlow(PostComposerUiState())
    val composerState: StateFlow<PostComposerUiState> = _composerState.asStateFlow()

    private var commentsJob: Job? = null

    init {
        viewModelScope.launch {
            repository.observePosts().collect { posts ->
                _feedState.update {
                    it.copy(allPosts = posts, isLoading = false)
                }
            }
        }
    }

    fun loadPostDetail(postId: String) {
        commentsJob?.cancel()
        val cached = _feedState.value.allPosts.firstOrNull { it.postId == postId }
        _detailState.value = PostDetailUiState(
            post = cached,
            comments = emptyList(),
            isLoading = cached == null,
            isNotFound = false
        )

        viewModelScope.launch {
            when (val result = repository.getPostById(postId)) {
                is CommunityResult.Success -> {
                    _detailState.update {
                        it.copy(post = result.data, isLoading = false, isNotFound = false)
                    }
                }

                is CommunityResult.Failure -> {
                    if (result.error == CommunityError.NOT_FOUND) {
                        _detailState.update {
                            it.copy(post = null, isLoading = false, isNotFound = true)
                        }
                    } else {
                        _detailState.update {
                            it.copy(
                                isLoading = false,
                                errorMessageResId = mapCommunityError(result.error)
                            )
                        }
                    }
                }
            }
        }

        commentsJob = viewModelScope.launch {
            repository.observeComments(postId).collect { comments ->
                _detailState.update { it.copy(comments = comments) }
            }
        }
    }

    fun extractLocationFromPhotos(
        uris: List<Uri>,
        onResult: (ExtractedPhotoLocation?) -> Unit
    ) {
        val extractor = photoLocationExtractor
        if (extractor == null || uris.isEmpty()) {
            onResult(null)
            return
        }
        viewModelScope.launch {
            var found: ExtractedPhotoLocation? = null
            for (uri in uris) {
                found = extractor.extractCoarseLocation(uri)
                if (found != null) break
            }
            onResult(found)
        }
    }

    fun createPost(
        boardType: BoardType,
        category: PostCategory,
        author: UserProfile,
        title: String,
        content: String,
        seaRegion: SeaRegion?,
        locationName: String,
        fishSpecies: List<FishSpecies>,
        photoUris: List<Uri>,
        onSuccess: () -> Unit = {}
    ) {
        if (_composerState.value.isSubmitting) return

        val validationError = PostValidator.validatePost(
            boardType = boardType,
            title = title,
            content = content,
            seaRegion = seaRegion,
            locationName = locationName,
            fishSpecies = fishSpecies,
            photoCount = photoUris.size
        )
        if (validationError != null) {
            _composerState.update {
                it.copy(errorMessageResId = mapValidationError(validationError))
            }
            return
        }

        _composerState.update { it.copy(isSubmitting = true, errorMessageResId = null) }

        viewModelScope.launch {
            val request = CreatePostRequest(
                boardType = boardType,
                category = category,
                author = author,
                title = title,
                content = content,
                seaRegion = seaRegion,
                locationName = locationName,
                fishSpecies = fishSpecies,
                photoUris = photoUris
            )
            when (val result = repository.createPost(request)) {
                is CommunityResult.Success -> {
                    _composerState.value = PostComposerUiState(isSubmitting = false, errorMessageResId = null)
                    onSuccess()
                }

                is CommunityResult.Failure -> {
                    _composerState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessageResId = mapCommunityError(result.error)
                        )
                    }
                }
            }
        }
    }

    fun addComment(
        postId: String,
        author: UserProfile,
        content: String,
        onSuccess: () -> Unit = {}
    ) {
        if (_detailState.value.isSubmittingComment) return

        val validationError = PostValidator.validateComment(content)
        if (validationError != null) {
            _detailState.update {
                it.copy(errorMessageResId = mapValidationError(validationError))
            }
            return
        }

        _detailState.update { it.copy(isSubmittingComment = true, errorMessageResId = null) }

        viewModelScope.launch {
            when (val result = repository.addComment(postId, author, content)) {
                is CommunityResult.Success -> {
                    _detailState.update { it.copy(isSubmittingComment = false, errorMessageResId = null) }
                    onSuccess()
                }

                is CommunityResult.Failure -> {
                    _detailState.update {
                        it.copy(
                            isSubmittingComment = false,
                            errorMessageResId = mapCommunityError(result.error)
                        )
                    }
                }
            }
        }
    }

    fun deletePost(post: CommunityPost, onDeleted: () -> Unit = {}) {
        if (_detailState.value.isDeleting) return
        _detailState.update { it.copy(isDeleting = true, errorMessageResId = null) }

        viewModelScope.launch {
            when (val result = repository.deletePost(post)) {
                is CommunityResult.Success -> {
                    _detailState.update { it.copy(isDeleting = false, post = null) }
                    onDeleted()
                }

                is CommunityResult.Failure -> {
                    _detailState.update {
                        it.copy(
                            isDeleting = false,
                            errorMessageResId = mapCommunityError(result.error)
                        )
                    }
                }
            }
        }
    }

    fun deleteComment(postId: String, commentId: String) {
        viewModelScope.launch {
            val result = repository.deleteComment(postId, commentId)
            if (result is CommunityResult.Failure) {
                _detailState.update {
                    it.copy(errorMessageResId = mapCommunityError(result.error))
                }
            }
        }
    }

    fun clearComposerError() {
        _composerState.update { it.copy(errorMessageResId = null) }
    }

    fun clearDetailError() {
        _detailState.update { it.copy(errorMessageResId = null) }
    }

    @StringRes
    private fun mapValidationError(error: PostValidator.ValidationError): Int {
        return when (error) {
            PostValidator.ValidationError.CHAT_TITLE_INVALID -> R.string.error_post_title_invalid
            PostValidator.ValidationError.CHAT_CONTENT_INVALID -> R.string.error_post_content_invalid
            PostValidator.ValidationError.TITLE_TOO_LONG -> R.string.error_post_title_too_long
            PostValidator.ValidationError.CONTENT_TOO_LONG -> R.string.error_post_content_too_long
            PostValidator.ValidationError.CATCH_PHOTO_REQUIRED -> R.string.error_catch_photo_required
            PostValidator.ValidationError.PHOTO_LIMIT_EXCEEDED -> R.string.error_catch_photo_limit
            PostValidator.ValidationError.CATCH_REGION_REQUIRED -> R.string.error_catch_region_required
            PostValidator.ValidationError.CATCH_LOCATION_REQUIRED -> R.string.error_catch_location_required
            PostValidator.ValidationError.LOCATION_TOO_LONG -> R.string.error_location_too_long
            PostValidator.ValidationError.SPECIES_LIMIT_EXCEEDED -> R.string.error_species_limit
            PostValidator.ValidationError.COMMENT_INVALID -> R.string.error_comment_invalid
        }
    }

    @StringRes
    private fun mapCommunityError(error: CommunityError): Int {
        return when (error) {
            CommunityError.FIREBASE_NOT_CONFIGURED -> R.string.error_auth_firebase_not_configured
            CommunityError.PERMISSION_DENIED -> R.string.error_community_permission
            CommunityError.STORAGE_UPLOAD_FAILED -> R.string.error_community_storage_failed
            CommunityError.NETWORK_ERROR -> R.string.error_community_network
            CommunityError.NOT_FOUND -> R.string.post_detail_not_found
            CommunityError.UNKNOWN -> R.string.error_community_unknown
        }
    }

    companion object {
        fun provideFactory(
            repository: CommunityRepository,
            photoLocationExtractor: PhotoLocationExtractor
        ): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return CommunityViewModel(
                        repository = repository,
                        photoLocationExtractor = photoLocationExtractor
                    ) as T
                }
            }
        }
    }
}
