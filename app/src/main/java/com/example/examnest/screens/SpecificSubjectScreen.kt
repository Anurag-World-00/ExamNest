package com.example.examnest.screens

import android.app.Activity
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.material3.windowsizeclass.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.examnest.common.SUBJECT_NAME
import com.example.examnest.navigation.Routes
import com.example.examnest.screens.helper.EmptyScreen
import com.example.examnest.screens.helper.ErrorScreen
import com.example.examnest.screens.helper.ProgressScreen
import com.example.examnest.ui.theme.BgDark
import com.example.examnest.viewModel.MyViewModel
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3WindowSizeClassApi::class, ExperimentalMaterial3Api::class)
@Composable
fun SpecificSubjectScreen(
    viewModel: MyViewModel = koinViewModel(),
    subjectName: String,
    navController: NavController
) {

    val state by viewModel.getPdfDetailsState.collectAsState()
    val activity = LocalActivity.current

    val windowSize = calculateWindowSizeClass(activity as Activity)
    val isCompact = windowSize.widthSizeClass == WindowWidthSizeClass.Compact

    LaunchedEffect(subjectName) {
        viewModel.getPdfDetails(
            domainValue = subjectName,
            domainName = SUBJECT_NAME
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(subjectName, fontSize = 25.sp, fontWeight = FontWeight.SemiBold)
                },
                navigationIcon = {
                    IconButton(onClick = {
                        navController.navigateUp()
                    }  , colors = IconButtonDefaults.iconButtonColors(
                        contentColor =    if (MaterialTheme.colorScheme.background == BgDark)
                            Color.White
                        else
                            Color.Black,
                    )) {
                        Icon(Icons.Filled.ArrowBack , contentDescription = null ,
                            modifier = Modifier.size(26.dp))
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
                    viewModel.getPdfDetails(
                        domainValue = subjectName,
                        domainName = SUBJECT_NAME
                    )
                })
            }

            state.error.isNotEmpty() -> {
                ErrorScreen(
                    onClick = {
                        viewModel.getPdfDetails(
                            domainValue = subjectName,
                            domainName = SUBJECT_NAME
                        )
                    },
                    errorMessage = state.error.toString()
                )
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
                        items(state.data, key = { it.pdfId }) {
                            CustomSubjectCard(
                                isCompact = isCompact,
                                subjectName = it.year.toString()
                            ) {
                                navController.navigate(
                                    Routes.PdfViewerScreenRoute(
                                        pdfUrl = it.pdfUrl,
                                        pdfName = "${it.pdfTitle}${it.year}"
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
