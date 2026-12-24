package com.example.kkkfishing1.data.repository

import android.content.Context
import com.example.kkkfishing1.data.model.FishSpecies
import com.example.kkkfishing1.data.model.PaidCatchReport
import com.example.kkkfishing1.data.model.SeaRegion
import com.example.kkkfishing1.data.model.UserProfile
import com.example.kkkfishing1.data.model.YoutubePromo
import com.example.kkkfishing1.domain.ParsedYoutubeLink
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.tasks.await
import java.util.UUID

class FirebasePromoRepository(
    private val context: Context
) : PromoRepository {

    private fun isFirebaseReady(): Boolean = FirebaseApp.getApps(context).isNotEmpty()

    override suspend fun fetchPaidCatches(): Result<List<PaidCatchReport>> {
        if (!isFirebaseReady()) return Result.success(emptyList())
        return runCatching {
            val snapshot = Firebase.firestore
                .collection(COLLECTION_PAID_CATCHES)
                .orderBy(FIELD_CREATED_AT, Query.Direction.DESCENDING)
                .limit(60)
                .get()
                .await()
            snapshot.documents.mapNotNull { doc ->
                val data = doc.data ?: return@mapNotNull null
                val rawSpecies = (data["fishSpecies"] as? List<*>)?.filterIsInstance<String>().orEmpty()
                PaidCatchReport(
                    reportId = data["reportId"] as? String ?: doc.id,
                    authorUid = data["authorUid"] as? String ?: "",
                    authorNickname = data["authorNickname"] as? String ?: "",
                    parkName = data["parkName"] as? String ?: "",
                    seaRegion = SeaRegion.fromFirestore(data["seaRegion"] as? String) ?: SeaRegion.OTHER,
                    fishSpecies = rawSpecies.mapNotNull { FishSpecies.fromFirestore(it) },
                    summary = data["summary"] as? String ?: "",
                    contactInfo = data["contactInfo"] as? String ?: "",
                    createdAtEpochMs = doc.getTimestamp(FIELD_CREATED_AT)?.toDate()?.time ?: 0L
                )
            }
        }
    }

    override suspend fun createPaidCatch(
        author: UserProfile,
        parkName: String,
        seaRegion: SeaRegion,
        fishSpecies: List<FishSpecies>,
        summary: String,
        contactInfo: String
    ): Result<PaidCatchReport> {
        if (!isFirebaseReady()) {
            return Result.failure(IllegalStateException("Firebase not configured"))
        }
        val reportId = UUID.randomUUID().toString()
        val payload = hashMapOf<String, Any>(
            "reportId" to reportId,
            "authorUid" to author.uid,
            "authorNickname" to author.nickname,
            "parkName" to parkName.trim(),
            "seaRegion" to seaRegion.firestoreValue,
            "fishSpecies" to fishSpecies.map { it.firestoreValue },
            "summary" to summary.trim(),
            "contactInfo" to contactInfo.trim(),
            FIELD_CREATED_AT to FieldValue.serverTimestamp()
        )
        return runCatching {
            Firebase.firestore
                .collection(COLLECTION_PAID_CATCHES)
                .document(reportId)
                .set(payload)
                .await()
            PaidCatchReport(
                reportId = reportId,
                authorUid = author.uid,
                authorNickname = author.nickname,
                parkName = parkName.trim(),
                seaRegion = seaRegion,
                fishSpecies = fishSpecies,
                summary = summary.trim(),
                contactInfo = contactInfo.trim(),
                createdAtEpochMs = System.currentTimeMillis()
            )
        }
    }

    override suspend fun deletePaidCatch(reportId: String): Result<Unit> {
        if (!isFirebaseReady()) {
            return Result.failure(IllegalStateException("Firebase not configured"))
        }
        return runCatching {
            Firebase.firestore
                .collection(COLLECTION_PAID_CATCHES)
                .document(reportId)
                .delete()
                .await()
        }
    }

    override suspend fun fetchYoutubePromos(): Result<List<YoutubePromo>> {
        if (!isFirebaseReady()) return Result.success(emptyList())
        return runCatching {
            val snapshot = Firebase.firestore
                .collection(COLLECTION_YOUTUBE_PROMOS)
                .orderBy(FIELD_CREATED_AT, Query.Direction.DESCENDING)
                .limit(60)
                .get()
                .await()
            snapshot.documents.mapNotNull { doc ->
                val data = doc.data ?: return@mapNotNull null
                YoutubePromo(
                    promoId = data["promoId"] as? String ?: doc.id,
                    authorUid = data["authorUid"] as? String ?: "",
                    authorNickname = data["authorNickname"] as? String ?: "",
                    youtubeUrl = data["youtubeUrl"] as? String ?: return@mapNotNull null,
                    videoId = data["videoId"] as? String ?: "",
                    thumbnailUrl = data["thumbnailUrl"] as? String ?: "",
                    createdAtEpochMs = doc.getTimestamp(FIELD_CREATED_AT)?.toDate()?.time ?: 0L
                )
            }
        }
    }

    override suspend fun createYoutubePromo(
        author: UserProfile,
        parsedLink: ParsedYoutubeLink
    ): Result<YoutubePromo> {
        if (!isFirebaseReady()) {
            return Result.failure(IllegalStateException("Firebase not configured"))
        }
        val promoId = UUID.randomUUID().toString()
        val payload = hashMapOf<String, Any>(
            "promoId" to promoId,
            "authorUid" to author.uid,
            "authorNickname" to author.nickname,
            "youtubeUrl" to parsedLink.normalizedUrl,
            "videoId" to parsedLink.videoId,
            "thumbnailUrl" to parsedLink.thumbnailUrl,
            FIELD_CREATED_AT to FieldValue.serverTimestamp()
        )
        return runCatching {
            Firebase.firestore
                .collection(COLLECTION_YOUTUBE_PROMOS)
                .document(promoId)
                .set(payload)
                .await()
            YoutubePromo(
                promoId = promoId,
                authorUid = author.uid,
                authorNickname = author.nickname,
                youtubeUrl = parsedLink.normalizedUrl,
                videoId = parsedLink.videoId,
                thumbnailUrl = parsedLink.thumbnailUrl,
                createdAtEpochMs = System.currentTimeMillis()
            )
        }
    }

    override suspend fun deleteYoutubePromo(promoId: String): Result<Unit> {
        if (!isFirebaseReady()) {
            return Result.failure(IllegalStateException("Firebase not configured"))
        }
        return runCatching {
            Firebase.firestore
                .collection(COLLECTION_YOUTUBE_PROMOS)
                .document(promoId)
                .delete()
                .await()
        }
    }

    private companion object {
        const val COLLECTION_PAID_CATCHES = "paid_catches"
        const val COLLECTION_YOUTUBE_PROMOS = "youtube_promos"
        const val FIELD_CREATED_AT = "createdAt"
    }
}
