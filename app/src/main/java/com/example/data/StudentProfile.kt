package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class StudentProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentName: String = "Atris",
    val avatarEmoji: String = "🚀",
    val soundEnabled: Boolean = true,
    val totalStars: Long = 0L,
    val quizzesCompleted: Long = 0L,
    val gamesCompleted: Long = 0L,
    val completedLessonIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentName: String = "Nxënës",
    val avatarEmoji: String = "🚀",
    val totalStars: Long = 0L,
    val lessonsCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
