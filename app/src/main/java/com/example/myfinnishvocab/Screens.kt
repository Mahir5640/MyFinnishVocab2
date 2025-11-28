package com.example.myfinnishvocab

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// --- Screen 1: Home (List of Words) ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: WordViewModel,
    onAddClick: () -> Unit,
    onWordClick: (Int) -> Unit
) {
    val words by viewModel.allWords.collectAsState()

    Scaffold(
        topBar = { TopAppBar(title = { Text("My Finnish Vocab") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClick) {
                Icon(Icons.Default.Add, contentDescription = "Add Word")
            }
        }
    ) { padding ->
        if (words.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("No words yet. Add one!", style = MaterialTheme.typography.bodyLarge)
            }
        } else {
            LazyColumn(modifier = Modifier.padding(padding)) {
                items(words) { word ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp)
                            .clickable { onWordClick(word.id) },
                        elevation = CardDefaults.cardElevation(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(text = word.finnishWord, style = MaterialTheme.typography.titleMedium)
                                Text(text = word.category, style = MaterialTheme.typography.bodySmall)
                            }
                            IconButton(onClick = { viewModel.deleteWord(word) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete")
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- Screen 2: Add Word (Input) ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddWordScreen(viewModel: WordViewModel, onBack: () -> Unit) {
    var finnish by remember { mutableStateOf("") }
    var english by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("General") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add New Word") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp)) {
            OutlinedTextField(
                value = finnish,
                onValueChange = { finnish = it },
                label = { Text("Finnish Word") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = english,
                onValueChange = { english = it },
                label = { Text("English Translation") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = category,
                onValueChange = { category = it },
                label = { Text("Category (e.g. Food)") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    viewModel.addWord(finnish, english, category)
                    onBack()
                },
                enabled = finnish.isNotBlank() && english.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save Word")
            }
        }
    }
}

// --- Screen 3: Detail / Quiz Mode ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(viewModel: WordViewModel, wordId: Int?, onBack: () -> Unit) {
    val words by viewModel.allWords.collectAsState()
    val word = words.find { it.id == wordId }
    var showTranslation by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Practice Mode") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentAlignment = Alignment.Center
        ) {
            if (word != null) {
                Card(
                    modifier = Modifier
                        .size(300.dp, 200.dp)
                        .clickable { showTranslation = !showTranslation },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (showTranslation) word.englishWord else word.finnishWord,
                                style = MaterialTheme.typography.displayMedium
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = if (showTranslation) "(English)" else "(Tap to see meaning)",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            } else {
                Text("Word not found.")
            }
        }
    }
}