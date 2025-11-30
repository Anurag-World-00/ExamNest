package com.example.examnest.screens

import android.annotation.SuppressLint
import android.app.Activity
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.examnest.R
import com.example.examnest.navigation.Routes
import com.example.examnest.ui.theme.BgDark
import com.example.examnest.ui.theme.LoaderBrownDark
import com.example.examnest.ui.theme.LoaderBrownLight
import com.spr.jetpack_loading.components.indicators.BallPulseRiseIndicator
import kotlinx.coroutines.delay

@SuppressLint("ContextCastToActivity")
@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Composable
fun SplashScreen(navController: NavHostController) {

    val activity = LocalActivity.current
        ?: LocalContext.current as? Activity
        ?: return

    val windowSize = calculateWindowSizeClass(activity as Activity)
    val isCompact = windowSize.widthSizeClass == WindowWidthSizeClass.Compact

    LaunchedEffect(Unit) {
        delay(2000)
        navController.navigate(Routes.HomeRoutes) {
            popUpTo(Routes.SplashRoutes) { inclusive = true }
            launchSingleTop = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Image(
            painter = painterResource(R.drawable.cloud),
            contentDescription = null,
            modifier = Modifier.size(if (isCompact) 150.dp else 200.dp),
            colorFilter = if (isSystemInDarkTheme())
                ColorFilter.tint(Color.White)
            else
                null
        )

        Spacer(Modifier.height(if (isCompact) 20.dp else 15.dp))


        BallPulseRiseIndicator(
            color = if (MaterialTheme.colorScheme.background == BgDark)
                LoaderBrownDark
            else
                LoaderBrownLight,
            ballDiameter = 60f,
            animationDuration = 2000
        )


        Spacer(Modifier.height(if (isCompact) 20.dp else 15.dp))

        Text(
            text = "ExamNest",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
