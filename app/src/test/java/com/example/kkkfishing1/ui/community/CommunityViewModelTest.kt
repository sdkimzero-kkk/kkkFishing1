package com.example.kkkfishing1.ui.community

import com.example.kkkfishing1.R
import com.example.kkkfishing1.data.model.AuthProvider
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CommunityViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val userA = UserProfile("uid-a", "a@test.com", "바다왕", AuthProvider.EMAIL)
    private val userB = UserProfile("uid-b", "b@test.com", "갯바위", AuthProvider.GOOGLE)

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun feedStateFiltersChatCategoriesCatchSpeciesAndMyPosts() = runTest {
        val repo = FakeCommunityRepository(
            initialPosts = listOf(
                samplePost("p1", BoardType.CHAT, PostCategory.ECO_CLEANUP, userA, listOf(FishSpecies.BLACK_PORGY)),
                samplePost("p2", BoardType.CHAT, PostCategory.POINT_SHARE, userB, listOf(FishSpecies.ROCKFISH)),
                samplePost("p3", BoardType.CATCH_PHOTO, PostCategory.CATCH_PHOTO, userA, listOf(FishSpecies.BLACK_PORGY, FishSpecies.FLOUNDER))
            )
        )
        val viewModel = CommunityViewModel(repo)
        advanceUntilIdle()

        val feed = viewModel.feedState.value
        assertEquals(3, feed.recentHomePosts.size)
        assertEquals(2, feed.chatPosts(null).size)
        assertEquals(1, feed.chatPosts(PostCategory.ECO_CLEANUP).size)
        assertEquals(1, feed.catchPhotoPosts(FishSpecies.BLACK_PORGY).size)
        assertEquals(0, feed.catchPhotoPosts(FishSpecies.MACKEREL).size)
        assertEquals(2, feed.myPosts(userA.uid).size)
    }

    @Test
    fun createChatPostSuccessUpdatesFeedAndInvokesCallback() = runTest {
        val repo = FakeCommunityRepository()
        val viewModel = CommunityViewModel(repo)
        var succeeded = false

        viewModel.createPost(
            boardType = BoardType.CHAT,
            category = PostCategory.ECO_CLEANUP,
            author = userA,
            title = "포항 방파제 쓰레기 수거 인증",
            content = "오늘 낚시 후 주변 쓰레기 두 봉투 정리했습니다!",
            seaRegion = SeaRegion.EAST,
            locationName = "포항 구룡포",
            fishSpecies = listOf(FishSpecies.ROCKFISH),
            photoUris = emptyList(),
            onSuccess = { succeeded = true }
        )
        advanceUntilIdle()

        assertTrue(succeeded)
        assertNull(viewModel.composerState.value.errorMessageResId)
        assertEquals(1, viewModel.feedState.value.allPosts.size)
    }

    @Test
    fun catchPhotoWithoutPhotoShowsValidationErrorWithoutCallingRepository() = runTest {
        val repo = FakeCommunityRepository()
        val viewModel = CommunityViewModel(repo)

        viewModel.createPost(
            boardType = BoardType.CATCH_PHOTO,
            category = PostCategory.CATCH_PHOTO,
            author = userA,
            title = "",
            content = "",
            seaRegion = SeaRegion.WEST,
            locationName = "태안 안면도",
            fishSpecies = emptyList(),
            photoUris = emptyList()
        )
        advanceUntilIdle()

        assertEquals(R.string.error_catch_photo_required, viewModel.composerState.value.errorMessageResId)
        assertEquals(0, repo.createCallCount)
    }

    @Test
    fun addAndDeleteCommentUpdatesDetailComments() = runTest {
        val post = samplePost("p1", BoardType.CHAT, PostCategory.FREE_TALK, userA, emptyList())
        val repo = FakeCommunityRepository(initialPosts = listOf(post))
        val viewModel = CommunityViewModel(repo)

        viewModel.loadPostDetail("p1")
        advanceUntilIdle()
        assertEquals("p1", viewModel.detailState.value.post?.postId)

        viewModel.addComment("p1", userB, "좋은 조황이네요!")
        advanceUntilIdle()
        assertEquals(1, viewModel.detailState.value.comments.size)

        val commentId = viewModel.detailState.value.comments.first().commentId
        viewModel.deleteComment("p1", commentId)
        advanceUntilIdle()
        assertEquals(0, viewModel.detailState.value.comments.size)
    }

    private fun samplePost(
        id: String,
        boardType: BoardType,
        category: PostCategory,
        author: UserProfile,
        species: List<FishSpecies>
    ) = CommunityPost(
        postId = id,
        boardType = boardType,
        category = category,
        authorUid = author.uid,
        authorNickname = author.nickname,
        title = "제목 $id",
        content = "테스트 본문 내용입니다 $id",
        seaRegion = SeaRegion.WEST,
        locationName = "태안 방파제",
        fishSpecies = species,
        imageUrls = if (boardType == BoardType.CATCH_PHOTO) listOf("https://example.com/1.jpg") else emptyList(),
        imagePaths = if (boardType == BoardType.CATCH_PHOTO) listOf("posts/${author.uid}/$id/1.jpg") else emptyList(),
        commentCount = 0,
        createdAtEpochMs = 1_700_000_000_000L
    )

    private class FakeCommunityRepository(
        initialPosts: List<CommunityPost> = emptyList()
    ) : CommunityRepository {
        private val postsFlow = MutableStateFlow(initialPosts)
        private val commentsFlow = MutableStateFlow<Map<String, List<PostComment>>>(emptyMap())
        var createCallCount: Int = 0

        override fun observePosts(): Flow<List<CommunityPost>> = postsFlow

        override fun observeComments(postId: String): Flow<List<PostComment>> {
            return commentsFlow.map { it[postId].orEmpty() }
        }

        override suspend fun getPostById(postId: String): CommunityResult<CommunityPost> {
            val found = postsFlow.value.firstOrNull { it.postId == postId }
            return if (found != null) CommunityResult.Success(found)
            else CommunityResult.Failure(CommunityError.NOT_FOUND)
        }

        override suspend fun createPost(request: CreatePostRequest): CommunityResult<CommunityPost> {
            createCallCount++
            val post = CommunityPost(
                postId = "post-$createCallCount",
                boardType = request.boardType,
                category = request.category,
                authorUid = request.author.uid,
                authorNickname = request.author.nickname,
                title = request.title.trim(),
                content = request.content.trim(),
                seaRegion = request.seaRegion,
                locationName = request.locationName.trim(),
                fishSpecies = request.fishSpecies,
                imageUrls = emptyList(),
                imagePaths = emptyList(),
                commentCount = 0,
                createdAtEpochMs = System.currentTimeMillis()
            )
            postsFlow.value = listOf(post) + postsFlow.value
            return CommunityResult.Success(post)
        }

        override suspend fun deletePost(post: CommunityPost): CommunityResult<Unit> {
            postsFlow.value = postsFlow.value.filterNot { it.postId == post.postId }
            return CommunityResult.Success(Unit)
        }

        override suspend fun addComment(
            postId: String,
            author: UserProfile,
            content: String
        ): CommunityResult<PostComment> {
            val existing = commentsFlow.value[postId].orEmpty()
            val comment = PostComment(
                commentId = "c-${existing.size + 1}",
                postId = postId,
                authorUid = author.uid,
                authorNickname = author.nickname,
                content = content.trim(),
                createdAtEpochMs = System.currentTimeMillis()
            )
            commentsFlow.value = commentsFlow.value + (postId to (existing + comment))
            return CommunityResult.Success(comment)
        }

        override suspend fun deleteComment(postId: String, commentId: String): CommunityResult<Unit> {
            val updated = commentsFlow.value[postId].orEmpty().filterNot { it.commentId == commentId }
            commentsFlow.value = commentsFlow.value + (postId to updated)
            return CommunityResult.Success(Unit)
        }
    }
}
