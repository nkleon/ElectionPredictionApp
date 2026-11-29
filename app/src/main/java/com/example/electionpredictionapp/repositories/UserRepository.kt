package com.example.electionpredictionapp.repositories

import com.example.electionpredictionapp.dependencyinjection.FirebaseInstances
import com.example.electionpredictionapp.dataclasses.User
import kotlinx.coroutines.tasks.await

object UserRepository {
    suspend fun getUser(uid: String): User? {
        val snapshot = FirebaseInstances.firestoreInst
            .collection("users").document(uid)
            .get().await()
        return if (snapshot.exists()) snapshot.toObject(User::class.java) else null
    }
    suspend fun getAllUsers(): List<User> {
        val snapshot = FirebaseInstances.firestoreInst
            .collection("users")
            .get().await()
        return snapshot.toObjects(User::class.java)
    }

    suspend fun updateUser(userId: String, firstName: String, lastName: String, dateOfBirth: String, gender: String) {
        val updates = mapOf(
            "firstName" to firstName,
            "lastName" to lastName,
            "dateOfBirth" to dateOfBirth,
            "gender" to gender
        )
        FirebaseInstances.firestoreInst
            .collection("users")
            .document(userId)
            .update(updates)
            .await()
    }
}