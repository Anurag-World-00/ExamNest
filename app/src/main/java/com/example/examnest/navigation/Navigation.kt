package com.example.examnest.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.examnest.screens.AboutScreen
import com.example.examnest.screens.HomeScreen
import com.example.examnest.screens.PdfViewerScreen
import com.example.examnest.screens.SpecificSubjectScreen
import com.example.examnest.screens.SplashScreen
import com.example.examnest.screens.SubjectScreen

@Composable
fun Navigation() {

    val navController = rememberNavController()


    NavHost(navController = navController, startDestination = Routes.SplashRoutes) {


        composable<Routes.HomeRoutes>() {
            HomeScreen(navController)
        }


        composable<Routes.SplashRoutes>() {
            SplashScreen(navController)
        }

        composable<Routes.SplashRoutes>() {
            SplashScreen(navController)
        }

        composable<Routes.AboutRoute>() {
            AboutScreen(navController)
        }

        composable<Routes.SubjectRoute>() {
            val data = it.toRoute<Routes.SubjectRoute>()
            SubjectScreen(semester = data.semester, navController = navController)
        }

        composable<Routes.SpecificSubjectRoute>() {
            val data = it.toRoute<Routes.SpecificSubjectRoute>()
            SpecificSubjectScreen(subjectName = data.subjectName, navController = navController)
        }

        composable<Routes.PdfViewerScreenRoute>() {
            val data = it.toRoute<Routes.PdfViewerScreenRoute>()
            PdfViewerScreen(pdfUrl = data.pdfUrl, pdfName = data.pdfName) {
                navController.navigateUp()
            }
        }


    }

}