package com.ramazanturkeli.kitapligim

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

data class ClubBookPost(
    val id: String = "",
    val title: String = "",
    val author: String = "",
    val comment: String = "",
    val userEmail: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

class FirebaseClubRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    fun currentUserEmail(): String? = auth.currentUser?.email

    suspend fun signUp(email: String, password: String): Result<Unit> = runCatching {
        auth.createUserWithEmailAndPassword(email.trim(), password).await()
    }

    suspend fun signIn(email: String, password: String): Result<Unit> = runCatching {
        auth.signInWithEmailAndPassword(email.trim(), password).await()
    }

    fun signOut() {
        auth.signOut()
    }

    suspend fun addBookPost(title: String, author: String, comment: String): Result<Unit> = runCatching {
        val user = auth.currentUser ?: error("Önce giriş yapmalısın.")
        val data = hashMapOf(
            "title" to title.trim(),
            "author" to author.trim(),
            "comment" to comment.trim(),
            "userEmail" to (user.email ?: "anonim"),
            "createdAt" to System.currentTimeMillis()
        )
        db.collection("club_books").add(data).await()
    }

    suspend fun getBookPosts(): Result<List<ClubBookPost>> = runCatching {
        val snap = db.collection("club_books")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .get()
            .await()

        snap.documents.map { doc ->
            ClubBookPost(
                id = doc.id,
                title = doc.getString("title").orEmpty(),
                author = doc.getString("author").orEmpty(),
                comment = doc.getString("comment").orEmpty(),
                userEmail = doc.getString("userEmail").orEmpty(),
                createdAt = doc.getLong("createdAt") ?: 0L
            )
        }
    }
}