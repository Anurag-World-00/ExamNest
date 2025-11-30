package com.example.examnest.repo

import com.example.examnest.common.ResultedState
import com.example.examnest.models.PdfModel
import com.example.examnest.models.SubjectModel

interface Repo {
    suspend fun getSubjectsBySemester(semester: String): ResultedState<List<SubjectModel>>

    suspend fun getPdfDetails(
        domainName: String,
        domainValue: String
    ): ResultedState<List<PdfModel>>
}