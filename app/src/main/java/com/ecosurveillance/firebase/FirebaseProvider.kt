package com.ecosurveillance.firebase

import com.google.firebase.Firebase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore

object FirebaseProvider {
    fun getFirestoreOrNull(): FirebaseFirestore? = try {
        Firebase.firestore
    } catch (_: Throwable) {
        null
    }
}


