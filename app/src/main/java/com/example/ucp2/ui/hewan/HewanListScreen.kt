package com.example.ucp2.ui.hewan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ucp2.data.model.Hewan
import com.example.ucp2.di.ViewModelFactory
import com.example.ucp2.ui.components.EmptyView
import com.example.ucp2.ui.components.ErrorView
import com.example.ucp2.ui.components.HewanCard
import com.example.ucp2.ui.components.LoadingView
import com.example.ucp2.ui.components.SummaryTable
import com.example.ucp2.utils.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanListScreen(
    username: String?,
    onHewanClick: (Int) -> Unit,
    onAddClick: () -> Unit,
    onProfileClick: () -> Unit,
    viewModel: HewanViewModel = viewModel(factory = ViewModelFactory.Factory)
) {
    val listState by viewModel.hewanListState.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    val query by viewModel.searchQuery.collectAsStateWithLifecycle()
    val filter by viewModel.statusFilter.collectAsStateWithLifecycle()
    val summary by viewModel.summary.collectAsStateWithLifecycle()

    // Dipanggil setiap layar ini tampil (termasuk saat kembali dari Detail/Form)
    // sehingga data selalu sinkron dengan database.
    LaunchedEffect(Unit) { viewModel.loadHewan() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("TernakKU", fontWeight = FontWeight.Bold)
                        if (!username.isNullOrBlank()) {
                            Text("Halo, $username", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                },
                actions = {
                    // tombol Keluar ada di halaman Profil
                    IconButton(onClick = onProfileClick) {
                        Icon(Icons.Default.AccountCircle, contentDescription = "Profil")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddClick,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Tambah") }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Tabel ringkasan jumlah Total / Tersedia / Terjual (tampil setelah data dimuat)
            summary?.let { s ->
                SummaryTable(
                    total = s.total,
                    tersedia = s.tersedia,
                    terjual = s.terjual,
                    onTotalClick = { viewModel.onStatusFilterChange(StatusFilter.SEMUA) },
                    onTersediaClick = { viewModel.onStatusFilterChange(StatusFilter.TERSEDIA) },
                    onTerjualClick = { viewModel.onStatusFilterChange(StatusFilter.TERJUAL) },
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp)
                )
            }

            SearchAndFilter(
                query = query,
                onQueryChange = viewModel::onSearchQueryChange,
                filter = filter,
                onFilterChange = viewModel::onStatusFilterChange
            )

            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = { viewModel.loadHewan(isRefresh = true) },
                modifier = Modifier.fillMaxSize()
            ) {
                when (val state = listState) {
                    is UiState.Idle, is UiState.Loading -> LoadingView()
                    is UiState.Error -> ScrollableBox {
                        ErrorView(state.message, onRetry = { viewModel.loadHewan() })
                    }
                    is UiState.Success -> {
                        if (state.data.isEmpty()) {
                            ScrollableBox {
                                if (query.isNotBlank() || filter != StatusFilter.SEMUA) {
                                    EmptyView("Tidak ditemukan", "Tidak ada hewan yang cocok dengan pencarian/filter.")
                                } else {
                                    EmptyView("Katalog masih kosong", "Tekan tombol Tambah untuk menambahkan hewan pertama.")
                                }
                            }
                        } else {
                            HewanList(state.data, onHewanClick)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchAndFilter(
    query: String,
    onQueryChange: (String) -> Unit,
    filter: StatusFilter,
    onFilterChange: (StatusFilter) -> Unit
) {
    Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Cari nama atau jenis hewan...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "Hapus pencarian")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(28.dp)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatusFilter.entries.forEach { item ->
                FilterChip(
                    selected = filter == item,
                    onClick = { onFilterChange(item) },
                    label = { Text(item.label) }
                )
            }
        }
    }
}

@Composable
private fun HewanList(items: List<Hewan>, onHewanClick: (Int) -> Unit) {
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(items, key = { it.id }) { hewan ->
            HewanCard(hewan = hewan, onClick = { onHewanClick(hewan.id) })
        }
    }
}

/** Agar pull-to-refresh tetap bisa ditarik walau isinya hanya pesan kosong/error. */
@Composable
private fun ScrollableBox(content: @Composable () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) { content() }
}
