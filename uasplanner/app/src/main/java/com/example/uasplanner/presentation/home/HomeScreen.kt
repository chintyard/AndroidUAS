package com.example.uasplanner.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import coil.compose.AsyncImage
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.uasplanner.data.model.UserData
import com.example.uasplanner.presentation.components.ContentCard
import com.example.uasplanner.presentation.components.LoadingState
import com.example.uasplanner.presentation.components.UserProfileHeader
import java.util.*

enum class ContentFilter {
    ALL, COMPLETED, UPCOMING
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    user: UserData,
    onNavigateToCreate: () -> Unit,
    onNavigateToEdit: (String) -> Unit,
    onSignOut: () -> Unit,
    viewModel: HomeViewModel = viewModel()
) {
    val contents by viewModel.contents.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    var showDeleteDialog by remember { mutableStateOf(false) }
    var contentToDelete by remember { mutableStateOf<String?>(null) }
    var selectedFilter by remember { mutableStateOf(ContentFilter.ALL) }
    var searchQuery by remember { mutableStateOf("") }

    // ===== WARNA =====
    val DarkBrown = Color(0xFF6E5034)
    val Cream = Color(0xFFEFE1B5)
    val White = Color.White
    val Orange = Color(0xFFFF9644)

    // ===== PROGRESS CALCULATION =====
    val totalContents = contents.size
    val completedContents = contents.count { it.isCompleted }
    val progress = if (totalContents > 0) {
        completedContents.toFloat() / totalContents
    } else {
        0f
    }

    // ===== DELETE DIALOG =====
    if (showDeleteDialog && contentToDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Hapus Konten") },
            text = { Text("Yakin ingin menghapus konten ini?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        contentToDelete?.let { viewModel.deleteContent(it) }
                        showDeleteDialog = false
                        contentToDelete = null
                    }
                ) {
                    Text("Hapus", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    // ===== FILTER + SEARCH =====
    val filteredContents = contents
        .filter {
            when (selectedFilter) {
                ContentFilter.ALL -> true
                ContentFilter.COMPLETED -> it.isCompleted
                ContentFilter.UPCOMING -> !it.isCompleted
            }
        }
        .filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
                    it.description.contains(searchQuery, ignoreCase = true)
        }

    Scaffold(
        containerColor = White,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Contently",
                        color = White,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DarkBrown
                ),
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToCreate,
                containerColor = DarkBrown,
                contentColor = White,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(White)
                .padding(padding)
        ) {

            // ===== PROFILE CARD =====
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Cream
                ),
                elevation = CardDefaults.cardElevation(6.dp)
            ) {
                UserProfileHeader(
                    user = user,
                    onSignOutClick = onSignOut,
                    modifier = Modifier.padding(16.dp)
                )
            }

            // ===== PROGRESS BAR (JIKA ADA KONTEN) =====
            if (totalContents > 0) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Cream
                    ),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        // Header
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Progress",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = DarkBrown
                            )
                            Text(
                                text = "$completedContents / $totalContents",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = DarkBrown
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Progress Bar
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(12.dp),
                            color = DarkBrown,
                            trackColor = White,
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Percentage
                        Text(
                            text = "${(progress * 100).toInt()}% Selesai",
                            style = MaterialTheme.typography.bodyMedium,
                            color = DarkBrown
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }

            // ===== SEARCH BAR =====
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Cari konten...") },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = "Search")
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // ===== FILTER =====
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedFilter == ContentFilter.ALL,
                    onClick = { selectedFilter = ContentFilter.ALL },
                    label = { Text("Semua") }
                )
                FilterChip(
                    selected = selectedFilter == ContentFilter.COMPLETED,
                    onClick = { selectedFilter = ContentFilter.COMPLETED },
                    label = { Text("Selesai") }
                )
                FilterChip(
                    selected = selectedFilter == ContentFilter.UPCOMING,
                    onClick = { selectedFilter = ContentFilter.UPCOMING },
                    label = { Text("Mendatang") }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // ===== CONTENT LIST =====
            when {
                isLoading -> {
                    LoadingState(
                        modifier = Modifier.fillMaxSize(),
                        message = "Memuat konten..."
                    )
                }

                errorMessage != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = errorMessage ?: "Terjadi kesalahan",
                            color = Color.Red
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { viewModel.retryLoading() }) {
                            Text("Coba Lagi")
                        }
                    }
                }

                filteredContents.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (searchQuery.isNotEmpty()) {
                                    "Konten tidak ditemukan"
                                } else {
                                    "Belum ada konten"
                                },
                                style = MaterialTheme.typography.bodyLarge
                            )
                            if (searchQuery.isEmpty()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Tap + untuk membuat konten",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.Gray
                                )
                            }
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = filteredContents,
                            key = { it.id }
                        ) { content ->
                            ContentCard(
                                content = content,
                                onEditClick = { onNavigateToEdit(content.id) },
                                onDeleteClick = {
                                    contentToDelete = content.id
                                    showDeleteDialog = true
                                },
                                onToggleComplete = {
                                    viewModel.toggleComplete(
                                        content.id,
                                        !content.isCompleted
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}