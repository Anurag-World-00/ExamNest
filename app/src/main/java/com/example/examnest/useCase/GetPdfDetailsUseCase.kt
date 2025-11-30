package com.example.examnest.useCase

import com.example.examnest.repo.Repo

class GetPdfDetailsUseCase(
    private val repo: Repo
) {

    suspend operator fun invoke(domainName: String, domainValue: String) =
        repo.getPdfDetails(domainName = domainName, domainValue)
}