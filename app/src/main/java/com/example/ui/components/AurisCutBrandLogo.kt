package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.AurisTheme

/**
 * Canonical AurisCut brand mark: #FFB020 tile (32.4% corner radius)
 * containing the #1A1403 split play-triangle emblem from the prompt.
 */
@Composable
fun AurisCutLogoTile(
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    contentDescription: String? = "AurisCut Logo"
) {
    val colors = AurisTheme.colors
    val cornerDp = size * 0.324f

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerDp))
            .background(colors.amber)
            .let { base ->
                if (contentDescription != null) {
                    base.semantics { this.contentDescription = contentDescription }
                } else {
                    base
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_splash_logo_upper),
            contentDescription = null,
            modifier = Modifier.fillMaxSize()
        )
        Image(
            painter = painterResource(id = R.drawable.ic_splash_logo_lower),
            contentDescription = null,
            modifier = Modifier.fillMaxSize()
        )
    }
}
