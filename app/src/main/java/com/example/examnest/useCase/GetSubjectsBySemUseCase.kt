package com.example.examnest.useCase

import com.example.examnest.repo.Repo

class GetSubjectsBySemUseCase(private val repo: Repo) {

    suspend operator fun invoke(sem: String) = repo.getSubjectsBySemester(sem)

}