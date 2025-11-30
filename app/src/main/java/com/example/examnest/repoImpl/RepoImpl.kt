package com.example.examnest.repoImpl

import com.example.examnest.common.PDFS
import com.example.examnest.common.ResultedState
import com.example.examnest.common.SUBJECTS
import com.example.examnest.models.PdfModel
import com.example.examnest.models.SubjectModel
import com.example.examnest.repo.Repo
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class RepoImpl(
    private val fireStore: FirebaseFirestore
) : Repo {
    override suspend fun getSubjectsBySemester(semester: String): ResultedState<List<SubjectModel>> {
        return try {

            val snapshot =
                fireStore.collection(SUBJECTS).whereEqualTo("semester", semester.toInt()).get()
                    .await()
            val list = snapshot.documents.mapNotNull {
                it.toObject(SubjectModel::class.java)
            }

            ResultedState.Success(list)

        } catch (e: Exception) {
            ResultedState.Error(e.message ?: "Unknown Firestore error")
        }
    }

    override suspend fun getPdfDetails(
        domainName: String,
        domainValue: String
    ): ResultedState<List<PdfModel>> {
        return try {

            val snapshot =
                fireStore.collection(PDFS).whereEqualTo(domainName, domainValue).get().await()
            val list = snapshot.documents.mapNotNull {
                it.toObject(PdfModel::class.java)
            }
            ResultedState.Success(list)
        } catch (e: Exception) {
            ResultedState.Error(e.message ?: "Unknown Firestore error")

        }
    }


}