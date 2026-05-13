package com.example.hasiruusiru.data

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseService {

    private val db = FirebaseFirestore.getInstance()

    suspend fun uploadTree(tree: Tree) {
        db.collection("trees")
            .document(tree.id)
            .set(tree)
            .await()
    }

    fun listenToTrees(): Flow<List<Tree>> = callbackFlow {

        val listener = db.collection("trees")
            .addSnapshotListener { snapshot, _ ->

                val trees = snapshot?.documents?.mapNotNull {
                    it.toObject(Tree::class.java)
                } ?: emptyList()

                trySend(trees)
            }

        awaitClose { listener.remove() }
    }
}