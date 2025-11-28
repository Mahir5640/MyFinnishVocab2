package com.example.myfinnishvocab

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class WordViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val dao = database.wordDao()

    // Holds the list of words, auto-updates when data changes
    val allWords: StateFlow<List<Word>> = dao.getAllWords()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Function to add a new word
    fun addWord(finnish: String, english: String, category: String) {
        viewModelScope.launch {
            dao.insert(Word(finnishWord = finnish, englishWord = english, category = category))
        }
    }

    // Function to delete a word
    fun deleteWord(word: Word) {
        viewModelScope.launch {
            dao.delete(word)
        }
    }
}