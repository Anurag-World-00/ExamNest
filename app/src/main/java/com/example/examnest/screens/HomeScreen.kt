package com.example.examnest.screens

import android.app.Activity
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.material3.windowsizeclass.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.examnest.models.SemesterModel
import com.example.examnest.navigation.Routes
import kotlinx.coroutines.launch

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3WindowSizeClassApi::class
)
@Composable
fun HomeScreen(navController: NavController) {

    val activity = LocalActivity.current
    val windowSize = calculateWindowSizeClass(activity as Activity)
    val isCompact = windowSize.widthSizeClass == WindowWidthSizeClass.Compact
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val drawerItems = listOf(
        SemesterModel(title = "About", onClick = { navController.navigate(Routes.AboutRoute) }),
        SemesterModel(title = "Settings", onClick = {}),
    )

    val listOfSem = listOf(
        SemesterModel("1") { navController.navigate(Routes.SubjectRoute("1")) },
        SemesterModel("2") { navController.navigate(Routes.SubjectRoute("2")) },
        SemesterModel("3") { navController.navigate(Routes.SubjectRoute("3")) },
        SemesterModel("4") { navController.navigate(Routes.SubjectRoute("4")) },
        SemesterModel("5") { navController.navigate(Routes.SubjectRoute("5")) },
        SemesterModel("6") { navController.navigate(Routes.SubjectRoute("6")) },
    )

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = MaterialTheme.colorScheme.surface
            ) {
                Spacer(modifier = Modifier.height(40.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            scope.launch { drawerState.close() }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Menu"
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "ExamNest",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                drawerItems.forEach { item ->
                    Text(
                        text = item.title,
                        fontSize = 20.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(15.dp)
                            .clickable {
                                item.onClick()
                                scope.launch { drawerState.close() }
                            }
                    )
                }
            }
        }
    ) {

        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text("HomeScreen", fontSize = 25.sp, fontWeight = FontWeight.SemiBold)
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = { scope.launch { drawerState.open() } }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "Menu"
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

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 10.dp),
            ) {
                LazyVerticalGrid(columns = GridCells.Fixed(2)) {
                    items(listOfSem) {
                        CustomCard(
                            isCompact = isCompact,
                            semester = it.title,
                            onClick = it.onClick
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CustomCard(isCompact: Boolean, semester: String, onClick: () -> Unit) {

    Card(
        modifier = Modifier
            .clickable { onClick() }
            .height(if (isCompact) 200.dp else 220.dp)
            .fillMaxWidth()
            .padding(20.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(semester, fontSize = 35.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(if (isCompact) 10.dp else 12.dp))
            Text("Semester $semester", fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
