package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ConversionRecord
import com.example.ui.theme.*
import com.example.util.CalculatorEngine
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HistoryAndSavedScreen(
    records: List<ConversionRecord>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onToggleFavorite: (ConversionRecord) -> Unit,
    onDeleteRecord: (ConversionRecord) -> Unit,
    onClearHistory: (keepFavorites: Boolean) -> Unit,
    onApplyRecord: (ConversionRecord) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedFilter by remember { mutableStateOf("All") }
    var showClearDialog by remember { mutableStateOf(false) }

    val filteredRecords = records.filter { record ->
        val matchesSearch = searchQuery.isEmpty() ||
                record.note.contains(searchQuery, ignoreCase = true) ||
                record.inputFormatted.contains(searchQuery, ignoreCase = true) ||
                record.outputFormatted.contains(searchQuery, ignoreCase = true) ||
                record.breakdownSummary.contains(searchQuery, ignoreCase = true)

        val matchesFilter = when (selectedFilter) {
            "Favorites" -> record.isFavorite
            "JOD → PKR" -> record.direction == "JOD_TO_PKR"
            "PKR → JOD" -> record.direction == "PKR_TO_JOD"
            "Cash Tally" -> record.direction.startsWith("CASH_TALLY")
            else -> true
        }

        matchesSearch && matchesFilter
    }

    val dateFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = { Text("Search history, slips, notes...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = LavenderPrimary) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear search", tint = ElegantDarkOnSurfaceVariant)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("history_search_input")
        )

        // Filter chips & Clear button row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            LazyRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(listOf("All", "Cash Tally", "Favorites", "JOD → PKR", "PKR → JOD")) { filter ->
                    val isSelected = selectedFilter == filter
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter) },
                        shape = RoundedCornerShape(10.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = LavenderPrimary,
                            selectedLabelColor = LavenderOnPrimary,
                            containerColor = ElegantDarkSurface,
                            labelColor = ElegantDarkOnSurface
                        ),
                        modifier = Modifier.testTag("filter_chip_$filter")
                    )
                }
            }

            if (records.isNotEmpty()) {
                IconButton(
                    onClick = { showClearDialog = true },
                    modifier = Modifier.testTag("clear_history_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteSweep,
                        contentDescription = "Clear History",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        if (filteredRecords.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.HistoryToggleOff,
                        contentDescription = null,
                        tint = ElegantDarkOnSurfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.size(56.dp)
                    )
                    Text(
                        text = if (searchQuery.isNotEmpty()) "No results matching '$searchQuery'" else "No calculation history yet",
                        style = MaterialTheme.typography.bodyLarge,
                        color = ElegantDarkOnSurfaceVariant
                    )
                    Text(
                        text = "Calculations and cash tally slips saved will appear here.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ElegantDarkOnSurfaceVariant.copy(alpha = 0.7f)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredRecords, key = { it.id }) { record ->
                    val isTally = record.direction.startsWith("CASH_TALLY")
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = ElegantDarkSurface),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, ElegantDarkOutline, RoundedCornerShape(20.dp))
                            .testTag("history_record_${record.id}")
                            .clickable { onApplyRecord(record) }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    val iconLabel = when (record.direction) {
                                        "CASH_TALLY_JOD" -> "🧾 JOD Cash Tally"
                                        "CASH_TALLY_PKR" -> "🧾 PKR Cash Tally"
                                        "JOD_TO_PKR" -> "🇯🇴 ➔ 🇵🇰"
                                        else -> "🇵🇰 ➔ 🇯🇴"
                                    }
                                    Text(
                                        text = iconLabel,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (isTally) LavenderPrimary else ElegantDarkOnSurface
                                    )

                                    Text(
                                        text = "• ${dateFormat.format(Date(record.timestamp))}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ElegantDarkOnSurfaceVariant
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { onToggleFavorite(record) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (record.isFavorite) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                            contentDescription = "Favorite",
                                            tint = if (record.isFavorite) JodGoldAccent else ElegantDarkOnSurfaceVariant
                                        )
                                    }

                                    IconButton(
                                        onClick = { onDeleteRecord(record) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.DeleteOutline,
                                            contentDescription = "Delete",
                                            tint = ElegantDarkOnSurfaceVariant
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "${if (isTally) "Total" else "Sent"}: ${record.inputFormatted}",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = ElegantDarkOnSurface
                                    )
                                    Text(
                                        text = "Rate: 1 JOD = ${CalculatorEngine.formatNumber(record.rateUsed)} PKR",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ElegantDarkOnSurfaceVariant
                                    )
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = record.outputFormatted,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = LavenderPrimary
                                    )
                                }
                            }

                            if (record.note.isNotEmpty()) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = ElegantDarkSurfaceElevated
                                ) {
                                    Text(
                                        text = "📌 ${record.note}",
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ElegantDarkOnSurfaceVariant
                                    )
                                }
                            }

                            if (record.breakdownSummary.isNotEmpty()) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = ElegantDarkBackground.copy(alpha = 0.5f)
                                ) {
                                    Text(
                                        text = record.breakdownSummary,
                                        modifier = Modifier.padding(8.dp),
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                        color = ElegantDarkOnSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, ElegantDarkOutline, RoundedCornerShape(14.dp)),
                        shape = RoundedCornerShape(14.dp),
                        color = ElegantDarkSurfaceElevated.copy(alpha = 0.6f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Code,
                                contentDescription = null,
                                tint = LavenderPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Developed by M. Safeer Akbar",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = LavenderPrimary
                            )
                        }
                    }
                }
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = ElegantDarkSurface,
            shape = RoundedCornerShape(24.dp),
            title = { Text("Clear History", color = ElegantDarkOnSurface) },
            text = { Text("Do you want to clear only standard history or include bookmarked favorites as well?", color = ElegantDarkOnSurfaceVariant) },
            confirmButton = {
                Button(
                    onClick = {
                        onClearHistory(false)
                        showClearDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Clear All")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        onClearHistory(true)
                        showClearDialog = false
                    }
                ) {
                    Text("Keep Favorites", color = LavenderPrimary)
                }
            }
        )
    }
}
