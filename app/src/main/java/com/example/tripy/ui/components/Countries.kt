package com.example.tripy.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.tripy.domain.model.Country
import com.example.tripy.domain.model.CountryItem
import com.example.tripy.domain.model.CountryMark
import com.example.tripy.domain.model.CountryStatus
import com.example.tripy.ui.theme.tripyColors

/** Drapeau arrondi et bordé, en cache disque grâce à Coil (visible hors ligne une fois chargé). */
@Composable
fun FlagImage(url: String?, width: Dp, height: Dp, modifier: Modifier = Modifier, cornerRadius: Dp = 6.dp) {
    val shape = RoundedCornerShape(cornerRadius)
    AsyncImage(
        model = url,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(width, height)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(1.dp, MaterialTheme.colorScheme.outline, shape),
    )
}

/** « Tokyo · Asie » */
fun Country.subtitle(): String = listOfNotNull(capital, continent?.label).joinToString(" · ")

/** Ligne de pays (Explorer, et plus tard la bucket list). */
@Composable
fun CountryRow(item: CountryItem, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        FlagImage(item.country.flagUrl, width = 48.dp, height = 34.dp)
        Column(Modifier.weight(1f)) {
            Text(item.country.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                item.country.subtitle(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        item.mark?.let { StatusBadge(it) }
    }
}

/** Pastille « Visité » (accent) ou « À visiter » (ambre). */
@Composable
fun StatusBadge(mark: CountryMark, modifier: Modifier = Modifier) {
    val visited = mark.status == CountryStatus.VISITED
    Row(
        modifier = modifier
            .height(28.dp)
            .clip(CircleShape)
            .background(if (visited) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            if (visited) Icons.Outlined.Check else Icons.Outlined.BookmarkBorder,
            contentDescription = null,
            tint = if (visited) MaterialTheme.colorScheme.primary else MaterialTheme.tripyColors.wish,
            modifier = Modifier.width(14.dp),
        )
        Text(if (visited) "Visité" else "À visiter", style = MaterialTheme.typography.labelSmall)
    }
}
