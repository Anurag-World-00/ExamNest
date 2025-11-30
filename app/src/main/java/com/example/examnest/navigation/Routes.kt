package com.example.examnest.navigation

import kotlinx.serialization.Serializable

sealed class Routes {


    @Serializable
    data object SplashRoutes : Routes()

    @Serializable
    data object HomeRoutes : Routes()

    @Serializable
    data object AboutRoute : Routes()

    @Serializable
    data class SubjectRoute(
        val semester : String
    ) : Routes()

    @Serializable
    data class SpecificSubjectRoute(
        val subjectName : String
    ) : Routes()


    @Serializable
    data class PdfViewerScreenRoute(
        val pdfUrl : String,
        val pdfName : String
    ) : Routes()




}