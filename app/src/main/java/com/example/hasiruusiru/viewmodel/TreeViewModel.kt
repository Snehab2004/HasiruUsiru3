package com.example.hasiru_usiru.viewmodel

import android.app.Application
import androidx.lifecycle.*
import com.example.hasiruusiru.data.*
import kotlinx.coroutines.launch
import java.util.UUID

class TreeViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getDatabase(application).treeDao()

    private val repo = TreeRepository(
        dao,
        FirebaseService()
    )

    val trees: LiveData<List<Tree>> =
        repo.trees.asLiveData()

    init {

        viewModelScope.launch {
            repo.syncPendingTrees()
        }

        repo.observeRemoteTrees()
    }

    fun addTree(
        lat: Double,
        lng: Double,
        species: String,
        girth: Double,
        oxygen: Double,
        isEmptyPit: Boolean,
        imageUri: String?
    ) {

        val tree = Tree(

            id = UUID.randomUUID().toString(),

            lat = lat,

            lng = lng,

            species = species,

            girth = girth,

            oxygen = oxygen,

            isEmptyPit = isEmptyPit,

            imageUri = imageUri
        )

        viewModelScope.launch {

            repo.addTree(tree)
        }
    }
}