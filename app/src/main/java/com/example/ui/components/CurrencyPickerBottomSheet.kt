package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CurrencyInfo
import com.example.model.SupportedCurrencies
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrencyPickerBottomSheet(
    selectedCurrencyCode: String,
    title: String = "Select Currency",
    onCurrencySelected: (CurrencyInfo) -> Unit,
    onDismiss: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }

    val categories = listOf("All", "Popular", "Gulf & Arab", "Asia", "Europe & West")

    val filteredList = remember(searchQuery, selectedCategory) {
        SupportedCurrencies.ALL.filter { currency ->
            val matchesSearch = searchQuery.isBlank() ||
                currency.code.contains(searchQuery, ignoreCase = true) ||
                currency.name.contains(searchQuery, ignoreCase = true) ||
                currency.country.contains(searchQuery, ignoreCase = true)

            val matchesCategory = when (selectedCategory) {
                "Popular" -> currency.code in listOf("JOD", "PKR", "SAR", "AED", "USD", "EUR", "GBP")
                "Gulf & Arab" -> currency.code in listOf("JOD", "SAR", "AED", "QAR", "KWD", "OMR", "BHD", "EGP")
                "Asia" -> currency.code in listOf("PKR", "INR", "BDT", "CNY", "JPY", "MYR", "SGD", "THB")
                "Europe & West" -> currency.code in listOf("USD", "EUR", "GBP", "CAD", "AUD", "CHF", "TRY")
                else -> true
            }

            matchesSearch && matchesCategory
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ElegantDarkSurface,
        dragHandle = {
            BottomSheetDefaults.DragHandle(color = ElegantDarkOutline)
        },
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        modifier = Modifier.testTag("currency_picker_bottom_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = ElegantDarkOnSurface
                )

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = ElegantDarkOnSurfaceVariant
                    )
                }
            }

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("currency_search_input"),
                placeholder = {
                    Text(
                        text = "Search currency, country, or code (e.g. SAR, Riyal, USD)...",
                        style = MaterialTheme.typography.bodySmall,
                        color = ElegantDarkOnSurfaceVariant
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = LavenderPrimary
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear",
                                tint = ElegantDarkOnSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = LavenderPrimary,
                    unfocusedBorderColor = ElegantDarkOutline,
                    focusedTextColor = ElegantDarkOnSurface,
                    unfocusedTextColor = ElegantDarkOnSurface,
                    focusedContainerColor = ElegantDarkSurfaceElevated,
                    unfocusedContainerColor = ElegantDarkSurfaceElevated
                ),
                shape = RoundedCornerShape(16.dp),
                singleLine = true
            )

            // Category Filter Chips
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { cat ->
                    val isSelected = cat == selectedCategory
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) LavenderPrimary else ElegantDarkSurfaceElevated,
                        modifier = Modifier
                            .clickable { selectedCategory = cat }
                            .border(
                                width = 1.dp,
                                color = if (isSelected) LavenderPrimary else ElegantDarkOutline,
                                shape = RoundedCornerShape(12.dp)
                            )
                    ) {
                        Text(
                            text = cat,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            ),
                            color = if (isSelected) LavenderOnPrimary else ElegantDarkOnSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Currency List
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (filteredList.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No matching currencies found.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ElegantDarkOnSurfaceVariant
                            )
                        }
                    }
                } else {
                    items(filteredList, key = { it.code }) { item ->
                        val isSelected = item.code.equals(selectedCurrencyCode, ignoreCase = true)
                        CurrencyListItem(
                            currency = item,
                            isSelected = isSelected,
                            onSelect = {
                                onCurrencySelected(item)
                                onDismiss()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CurrencyListItem(
    currency: CurrencyInfo,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onSelect() }
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = if (isSelected) LavenderPrimary else ElegantDarkOutline.copy(alpha = 0.5f),
                shape = RoundedCornerShape(16.dp)
            )
            .testTag("currency_item_${currency.code}"),
        color = if (isSelected) LavenderPrimary.copy(alpha = 0.12f) else ElegantDarkSurfaceElevated,
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Flag Box
            Surface(
                shape = CircleShape,
                color = ElegantDarkOutline.copy(alpha = 0.6f),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = currency.flag,
                        fontSize = 22.sp
                    )
                }
            }

            // Currency Details
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = currency.code,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (isSelected) LavenderPrimary else ElegantDarkOnSurface
                    )
                    Text(
                        text = "• ${currency.symbol}",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = ElegantDarkOnSurfaceVariant
                    )
                }
                Text(
                    text = "${currency.name} (${currency.country})",
                    style = MaterialTheme.typography.bodySmall,
                    color = ElegantDarkOnSurfaceVariant
                )
            }

            if (isSelected) {
                Surface(
                    shape = CircleShape,
                    color = LavenderPrimary,
                    modifier = Modifier.size(24.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Selected",
                            tint = LavenderOnPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}
