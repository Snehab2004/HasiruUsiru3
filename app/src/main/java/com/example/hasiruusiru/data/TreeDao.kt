package com.example.hasiruusiru.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface TreeDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTree(tree: Tree)

    @Query("SELECT * FROM trees")
    fun getAllTrees(): Flow<List<Tree>>

    @Query("SELECT * FROM trees WHERE isSynced = 0")
    suspend fun getUnsyncedTrees(): List<Tree>

    @Query("UPDATE trees SET isSynced = 1 WHERE id = :id")
    suspend fun markSynced(id: String)
}