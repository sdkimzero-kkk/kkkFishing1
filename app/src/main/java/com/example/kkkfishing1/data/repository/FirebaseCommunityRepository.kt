package com.example.kkkfishing1.data.repository

import android.content.Context
import com.example.kkkfishing1.data.model.BoardType
import com.example.kkkfishing1.data.model.CommunityPost
import com.example.kkkfishing1.data.model.FishSpecies
import com.example.kkkfishing1.data.model.PostCategory
import com.example.kkkfishing1.data.model.PostComment
import com.example.kkkfishing1.data.model.SeaRegion
import com.example.kkkfishing1.data.model.UserProfile
import com.example.kkkfishing1.platform.PhotoCompressor
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.firestore
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageException
import com.google.firebase.storage.storage
import com.google.firebase.storage.storageMetadata
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.tasks.await
import java.util.UUID

class FirebaseCommunityRepository(
    context: Context,
    private val photoCompressor: PhotoCompressor
) : CommunityRepository {

    private val appContext = context.applicationContext

    private val isFirebaseInitialized: Boolean
        get() = FirebaseApp.getApps(appContext).isNotEmpty()

    private val firestore: FirebaseFirestore?
        get() = if (isFirebaseInitialized) Firebase.firestore else null

    private val storage: FirebaseStorage?
        get() = if (isFirebaseInitialized) Firebase.storage else null

    override fun observePosts(): Flow<List<CommunityPost>> {
        val db = firestore ?: return flowOf(emptyList())
        return callbackFlow {
            val registration = db.collection(POSTS_COLLECTION)
                .orderBy(FIELD_CREATED_AT, Query.Direction.DESCENDING)
                .limit(FEED_LIMIT)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        trySend(emptyList())
                        return@addSnapshotListener
                    }
                    val posts = snapshot?.documents
                        ?.mapNotNull(::toCommunityPost)
                        .orEmpty()
                    trySend(posts)
                }
            awaitClose { registration.remove() }
        }
    }

    override fun observeComments(postId: String): Flow<List<PostComment>> {
        val db = firestore ?: return flowOf(emptyList())
        return callbackFlow {
            val registration = db.collection(POSTS_COLLECTION)
                .document(postId)
                .collection(COMMENTS_COLLECTION)
                .orderBy(FIELD_CREATED_AT, Query.Direction.ASCENDING)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        trySend(emptyList())
                        return@addSnapshotListener
                    }
                    val comments = snapshot?.documents
                        ?.mapNotNull(::toPostComment)
                        .orEmpty()
                    trySend(comments)
                }
            awaitClose { registration.remove() }
        }
    }

    override suspend fun getPostById(postId: String): CommunityResult<CommunityPost> {
        val db = firestore ?: return CommunityResult.Failure(CommunityError.FIREBASE_NOT_CONFIGURED)
        return try {
            val snapshot = db.collection(POSTS_COLLECTION).document(postId).get().await()
            val post = if (snapshot.exists()) toCommunityPost(snapshot) else null
            if (post != null) {
                CommunityResult.Success(post)
            } else {
                CommunityResult.Failure(CommunityError.NOT_FOUND)
            }
        } catch (e: Exception) {
            CommunityResult.Failure(mapException(e))
        }
    }

    override suspend fun createPost(request: CreatePostRequest): CommunityResult<CommunityPost> {
        val db = firestore ?: return CommunityResult.Failure(CommunityError.FIREBASE_NOT_CONFIGURED)
        val docRef = db.collection(POSTS_COLLECTION).document()
        val postId = docRef.id

        val uploadedUrls = mutableListOf<String>()
        val uploadedPaths = mutableListOf<String>()

        if (request.photoUris.isNotEmpty()) {
            val firebaseStorage = storage
                ?: return CommunityResult.Failure(CommunityError.STORAGE_UPLOAD_FAILED)

            try {
                for (uri in request.photoUris) {
                    val jpegBytes = photoCompressor.compressToJpegBytes(uri)
                        ?: throw IllegalStateException("Photo compression failed")
                    val path = "posts/${request.author.uid}/$postId/${UUID.randomUUID()}.jpg"
                    val ref = firebaseStorage.reference.child(path)
                    val metadata = storageMetadata {
                        contentType = "image/jpeg"
                    }
                    ref.putBytes(jpegBytes, metadata).await()
                    val downloadUrl = ref.downloadUrl.await().toString()
                    uploadedPaths.add(path)
                    uploadedUrls.add(downloadUrl)
                }
            } catch (e: Exception) {
                cleanupUploadedPhotos(uploadedPaths)
                return CommunityResult.Failure(
                    if (e is StorageException) CommunityError.STORAGE_UPLOAD_FAILED else mapException(e)
                )
            }
        }

        val normalizedCategory = if (request.boardType == BoardType.CATCH_PHOTO) {
            PostCategory.CATCH_PHOTO
        } else {
            request.category
        }
        val normalizedSpecies = request.fishSpecies.distinct()
        val trimmedTitle = request.title.trim()
        val trimmedContent = request.content.trim()
        val trimmedLocation = request.locationName.trim()
        val trimmedNickname = request.author.nickname.trim()

        val payload = hashMapOf(
            FIELD_POST_ID to postId,
            FIELD_BOARD_TYPE to request.boardType.firestoreValue,
            FIELD_CATEGORY to normalizedCategory.firestoreValue,
            FIELD_AUTHOR_UID to request.author.uid,
            FIELD_AUTHOR_NICKNAME to trimmedNickname,
            FIELD_TITLE to trimmedTitle,
            FIELD_CONTENT to trimmedContent,
            FIELD_SEA_REGION to (request.seaRegion?.firestoreValue ?: ""),
            FIELD_LOCATION_NAME to trimmedLocation,
            FIELD_FISH_SPECIES to normalizedSpecies.map { it.firestoreValue },
            FIELD_IMAGE_URLS to uploadedUrls,
            FIELD_IMAGE_PATHS to uploadedPaths,
            FIELD_COMMENT_COUNT to 0,
            FIELD_CREATED_AT to FieldValue.serverTimestamp()
        )

        return try {
            docRef.set(payload).await()
            CommunityResult.Success(
                CommunityPost(
                    postId = postId,
                    boardType = request.boardType,
                    category = normalizedCategory,
                    authorUid = request.author.uid,
                    authorNickname = trimmedNickname,
                    title = trimmedTitle,
                    content = trimmedContent,
                    seaRegion = request.seaRegion,
                    locationName = trimmedLocation,
                    fishSpecies = normalizedSpecies,
                    imageUrls = uploadedUrls,
                    imagePaths = uploadedPaths,
                    commentCount = 0,
                    createdAtEpochMs = System.currentTimeMillis()
                )
            )
        } catch (e: Exception) {
            cleanupUploadedPhotos(uploadedPaths)
            CommunityResult.Failure(mapException(e))
        }
    }

    override suspend fun deletePost(post: CommunityPost): CommunityResult<Unit> {
        val db = firestore ?: return CommunityResult.Failure(CommunityError.FIREBASE_NOT_CONFIGURED)
        return try {
            db.collection(POSTS_COLLECTION).document(post.postId).delete().await()
            cleanupUploadedPhotos(post.imagePaths)
            CommunityResult.Success(Unit)
        } catch (e: Exception) {
            CommunityResult.Failure(mapException(e))
        }
    }

    override suspend fun addComment(
        postId: String,
        author: UserProfile,
        content: String
    ): CommunityResult<PostComment> {
        val db = firestore ?: return CommunityResult.Failure(CommunityError.FIREBASE_NOT_CONFIGURED)
        val commentRef = db.collection(POSTS_COLLECTION)
            .document(postId)
            .collection(COMMENTS_COLLECTION)
            .document()
        val commentId = commentRef.id
        val trimmedContent = content.trim()
        val trimmedNickname = author.nickname.trim()

        val payload = hashMapOf(
            FIELD_COMMENT_ID to commentId,
            FIELD_POST_ID to postId,
            FIELD_AUTHOR_UID to author.uid,
            FIELD_AUTHOR_NICKNAME to trimmedNickname,
            FIELD_CONTENT to trimmedContent,
            FIELD_CREATED_AT to FieldValue.serverTimestamp()
        )

        return try {
            commentRef.set(payload).await()
            CommunityResult.Success(
                PostComment(
                    commentId = commentId,
                    postId = postId,
                    authorUid = author.uid,
                    authorNickname = trimmedNickname,
                    content = trimmedContent,
                    createdAtEpochMs = System.currentTimeMillis()
                )
            )
        } catch (e: Exception) {
            CommunityResult.Failure(mapException(e))
        }
    }

    override suspend fun deleteComment(postId: String, commentId: String): CommunityResult<Unit> {
        val db = firestore ?: return CommunityResult.Failure(CommunityError.FIREBASE_NOT_CONFIGURED)
        return try {
            db.collection(POSTS_COLLECTION)
                .document(postId)
                .collection(COMMENTS_COLLECTION)
                .document(commentId)
                .delete()
                .await()
            CommunityResult.Success(Unit)
        } catch (e: Exception) {
            CommunityResult.Failure(mapException(e))
        }
    }

    private suspend fun cleanupUploadedPhotos(paths: List<String>) {
        val firebaseStorage = storage ?: return
        for (path in paths) {
            runCatching {
                firebaseStorage.reference.child(path).delete().await()
            }
        }
    }

    private fun toCommunityPost(doc: DocumentSnapshot): CommunityPost? {
        val postId = doc.getString(FIELD_POST_ID) ?: doc.id
        val authorUid = doc.getString(FIELD_AUTHOR_UID) ?: return null
        val authorNickname = doc.getString(FIELD_AUTHOR_NICKNAME) ?: return null
        val speciesRaw = (doc.get(FIELD_FISH_SPECIES) as? List<*>)?.filterIsInstance<String>().orEmpty()
        val imageUrls = (doc.get(FIELD_IMAGE_URLS) as? List<*>)?.filterIsInstance<String>().orEmpty()
        val imagePaths = (doc.get(FIELD_IMAGE_PATHS) as? List<*>)?.filterIsInstance<String>().orEmpty()

        return CommunityPost(
            postId = postId,
            boardType = BoardType.fromFirestore(doc.getString(FIELD_BOARD_TYPE)),
            category = PostCategory.fromFirestore(doc.getString(FIELD_CATEGORY)),
            authorUid = authorUid,
            authorNickname = authorNickname,
            title = doc.getString(FIELD_TITLE).orEmpty(),
            content = doc.getString(FIELD_CONTENT).orEmpty(),
            seaRegion = SeaRegion.fromFirestore(doc.getString(FIELD_SEA_REGION)),
            locationName = doc.getString(FIELD_LOCATION_NAME).orEmpty(),
            fishSpecies = speciesRaw.mapNotNull(FishSpecies::fromFirestore),
            imageUrls = imageUrls,
            imagePaths = imagePaths,
            commentCount = (doc.getLong(FIELD_COMMENT_COUNT) ?: 0L).toInt(),
            createdAtEpochMs = doc.getTimestamp(FIELD_CREATED_AT)?.toDate()?.time ?: 0L
        )
    }

    private fun toPostComment(doc: DocumentSnapshot): PostComment? {
        val commentId = doc.getString(FIELD_COMMENT_ID) ?: doc.id
        val postId = doc.getString(FIELD_POST_ID) ?: return null
        val authorUid = doc.getString(FIELD_AUTHOR_UID) ?: return null
        val authorNickname = doc.getString(FIELD_AUTHOR_NICKNAME) ?: return null
        val content = doc.getString(FIELD_CONTENT) ?: return null

        return PostComment(
            commentId = commentId,
            postId = postId,
            authorUid = authorUid,
            authorNickname = authorNickname,
            content = content,
            createdAtEpochMs = doc.getTimestamp(FIELD_CREATED_AT)?.toDate()?.time ?: 0L
        )
    }

    private fun mapException(error: Exception): CommunityError {
        return when (error) {
            is FirebaseNetworkException -> CommunityError.NETWORK_ERROR
            is StorageException -> CommunityError.STORAGE_UPLOAD_FAILED
            is FirebaseFirestoreException -> when (error.code) {
                FirebaseFirestoreException.Code.PERMISSION_DENIED -> CommunityError.PERMISSION_DENIED
                FirebaseFirestoreException.Code.UNAVAILABLE -> CommunityError.NETWORK_ERROR
                FirebaseFirestoreException.Code.NOT_FOUND -> CommunityError.NOT_FOUND
                else -> CommunityError.UNKNOWN
            }
            else -> CommunityError.UNKNOWN
        }
    }

    companion object {
        private const val POSTS_COLLECTION = "posts"
        private const val COMMENTS_COLLECTION = "comments"
        private const val FEED_LIMIT = 100L

        private const val FIELD_POST_ID = "postId"
        private const val FIELD_COMMENT_ID = "commentId"
        private const val FIELD_BOARD_TYPE = "boardType"
        private const val FIELD_CATEGORY = "category"
        private const val FIELD_AUTHOR_UID = "authorUid"
        private const val FIELD_AUTHOR_NICKNAME = "authorNickname"
        private const val FIELD_TITLE = "title"
        private const val FIELD_CONTENT = "content"
        private const val FIELD_SEA_REGION = "seaRegion"
        private const val FIELD_LOCATION_NAME = "locationName"
        private const val FIELD_FISH_SPECIES = "fishSpecies"
        private const val FIELD_IMAGE_URLS = "imageUrls"
        private const val FIELD_IMAGE_PATHS = "imagePaths"
        private const val FIELD_COMMENT_COUNT = "commentCount"
        private const val FIELD_CREATED_AT = "createdAt"
    }
}
