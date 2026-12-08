package com.example.ucp2.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ucp2.ui.theme.StatusAvailable
import com.example.ucp2.ui.theme.StatusSold

/**
 * Tabel ringkasan jumlah hewan di dashboard:
 *
 * | Total | Tersedia | Terjual |
 * |   5   |    3     |    2    |
 *
 * Kolom bisa diketuk untuk langsung memfilter daftar.
 */
@Composable
fun SummaryTable(
    total: Int,
    tersedia: Int,
    terjual: Int,
    onTotalClick: () -> Unit,
    onTersediaClick: () -> Unit,
    onTerjualClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(Modifier.height(IntrinsicSize.Min)) {
            SummaryColumn("Total", total, MaterialTheme.colorScheme.primary, onTotalClick, Modifier.weight(1f))
            VerticalDivider(Modifier.fillMaxHeight())
            SummaryColumn("Tersedia", tersedia, StatusAvailable, onTersediaClick, Modifier.weight(1f))
            VerticalDivider(Modifier.fillMaxHeight())
            SummaryColumn("Terjual", terjual, StatusSold, onTerjualClick, Modifier.weight(1f))
        }
    }
}

@Composable
private fun SummaryColumn(
    label: String,
    value: Int,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Baris header tabel
        Row(
            Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                Modifier
                    .size(8.dp)
                    .background(color, CircleShape)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        HorizontalDivider()
        // Baris nilai
        Text(
            value.toString(),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = color,
            modifier = Modifier.padding(vertical = 10.dp)
        )
    }
}
