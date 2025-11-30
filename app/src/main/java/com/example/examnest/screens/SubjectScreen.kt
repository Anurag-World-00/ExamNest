package com.example.examnest.screens

import android.app.Activity
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.examnest.navigation.Routes
import com.example.examnest.screens.helper.EmptyScreen
import com.example.examnest.screens.helper.ErrorScreen
import com.example.examnest.screens.helper.ProgressScreen
import com.example.examnest.ui.theme.BgDark
import com.example.examnest.viewModel.MyViewModel
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3WindowSizeClassApi::class, ExperimentalMaterial3Api::class)
@Composable
fun SubjectScreen(
    viewModel: MyViewModel = koinViewModel(),
    semester: String,
    navController: NavHostController
) {

    val state by viewModel.getSubjectsBySemState.collectAsState()
    val activity = LocalActivity.current

    val windowSize = calculateWindowSizeClass(activity as Activity)
    val isCompact = windowSize.widthSizeClass == WindowWidthSizeClass.Compact

    LaunchedEffect(semester) {
        viewModel.getSubjectBySem(semester)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("SubjectScreen", fontSize = 25.sp, fontWeight = FontWeight.SemiBold)
                },
                navigationIcon = {
                    IconButton(onClick = {
                        navController.navigateUp()
                    }, colors = IconButtonDefaults.iconButtonColors(
                        contentColor = if (MaterialTheme.colorScheme.background == BgDark) Color.White
                        else
                            Color.Black,
                    )) {
                        Icon(
                            Icons.Filled.ArrowBack,
                            contentDescription = null,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->

        when {
            state.loading -> ProgressScreen()

            state.data.isEmpty() -> {
                EmptyScreen(onClick = {
                    viewModel.getSubjectBySem(semester)
                })
            }

            state.error.isNotEmpty() -> {
                ErrorScreen(onClick = {
                    viewModel.getSubjectBySem(semester)
                }, errorMessage = state.error.toString())
            }

            state.data.isNotEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 15.dp, vertical = 20.dp)
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(vertical = 5.dp)
                    ) {
                        items(state.data, key = { it.subjectId }) {
                            CustomSubjectCard(
                                isCompact = isCompact,
                                subjectName = it.subjectName
                            ) {
                                navController.navigate(
                                    Routes.SpecificSubjectRoute(subjectName = it.subjectName)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun CustomSubjectCard(
    subjectName: String,
    isCompact: Boolean,
    onClick: () -> Unit = {}
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 15.dp)
            .height(if (isCompact) 80.dp else 110.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Place,
                contentDescription = "Subject icon",
                modifier = Modifier.size(if (isCompact) 48.dp else 56.dp)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Text(
                text = subjectName,
                fontSize = if (isCompact) 18.sp else 22.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

