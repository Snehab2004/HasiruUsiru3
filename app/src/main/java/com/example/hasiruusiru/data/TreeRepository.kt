package com.example.hasiruusiru.data

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class TreeRepository(
    private val dao: TreeDao,
    private val firebase: FirebaseService
) {

    val trees = dao.getAllTrees()

    suspend fun addTree(tree: Tree) {
        dao.insertTree(tree)

        try {
            firebase.uploadTree(tree)
            dao.markSynced(tree.id)
        } catch (_: Exception) {}
    }

    suspend fun syncPendingTrees() {
        val unsynced = dao.getUnsyncedTrees()

        unsynced.forEach {
            try {
                firebase.uploadTree(it)
                dao.markSynced(it.id)
            } catch (_: Exception) {}
        }
    }

    fun observeRemoteTrees() {
        CoroutineScope(Dispatchers.IO).launch {
            firebase.listenToTrees().collect { remoteTrees ->
                remoteTrees.forEach {
                    dao.insertTree(it.copy(isSynced = true))
                }
            }
        }
    }
}