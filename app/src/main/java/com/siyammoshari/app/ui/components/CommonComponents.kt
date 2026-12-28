package com.siyammoshari.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.siyammoshari.app.ui.theme.BrandGold
import com.siyammoshari.app.ui.theme.DeepInk
import com.siyammoshari.app.ui.theme.DeepTeal
import com.siyammoshari.app.ui.theme.GoldContainer
import com.siyammoshari.app.ui.theme.MutedInk
import com.siyammoshari.app.ui.theme.OnGoldContainer
import com.siyammoshari.app.ui.theme.OnTealContainer
import com.siyammoshari.app.ui.theme.PureWhite
import com.siyammoshari.app.ui.theme.SoftOutline
import com.siyammoshari.app.ui.theme.TealContainer

fun netColorFromBengaliName(colorName: String): Color {
    return when {
        colorName.contains("আকাশী") || colorName.contains("নীল") -> Color(0xFF4BA3E3)
        colorName.contains("গোলাপি") -> Color(0xFFE57CA3)
        colorName.contains("সাদা") -> Color(0xFFFAF9F5)
        colorName.contains("সবুজ") -> Color(0xFF3E9C67)
        colorName.contains("বেগুনি") -> Color(0xFF8A5EC2)
        colorName.contains("লাল") || colorName.contains("মেরুন") -> Color(0xFFC04545)
        colorName.contains("হলুদ") || colorName.contains("সোনালী") -> BrandGold
        else -> DeepTeal
    }
}

@Composable
fun ColorChip(colorName: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = PureWhite,
        border = BorderStroke(1.dp, SoftOutline)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(netColorFromBengaliName(colorName))
                    .border(0.75.dp, SoftOutline, CircleShape)
            )
            Text(
                text = colorName,
                style = MaterialTheme.typography.labelMedium,
                color = DeepInk
            )
        }
    }
}

@Composable
fun OfferBadge(text: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = GoldContainer,
        border = BorderStroke(1.dp, BrandGold.copy(alpha = 0.45f))
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = OnGoldContainer
        )
    }
}

@Composable
fun TealBadge(text: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = TealContainer
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = OnTealContainer
        )
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp),
        shape = RoundedCornerShape(16.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, SoftOutline.copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(44.dp),
                tint = DeepTeal.copy(alpha = 0.7f)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = DeepInk,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MutedInk,
                textAlign = TextAlign.Center
            )
        }
    }
}
