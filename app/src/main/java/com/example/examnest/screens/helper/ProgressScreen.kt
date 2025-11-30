package com.example.examnest.screens.helper

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.spr.jetpack_loading.components.indicators.BallPulseRiseIndicator
import androidx.compose.material3.MaterialTheme
import com.example.examnest.ui.theme.BgDark
import com.example.examnest.ui.theme.LoaderBrownDark
import com.example.examnest.ui.theme.LoaderBrownLight

@Composable
fun ProgressScreen() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        BallPulseRiseIndicator(
            color = if (MaterialTheme.colorScheme.background == BgDark)
                LoaderBrownDark
            else
                LoaderBrownLight,
            ballDiameter = 60f,
            animationDuration = 2000
        )
    }
}
