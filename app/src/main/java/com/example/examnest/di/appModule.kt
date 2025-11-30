package com.example.examnest.di

import com.example.examnest.repo.Repo
import com.example.examnest.repoImpl.RepoImpl
import com.example.examnest.useCase.GetPdfDetailsUseCase
import com.example.examnest.useCase.GetSubjectsBySemUseCase
import com.example.examnest.viewModel.MyViewModel
import com.google.firebase.firestore.FirebaseFirestore
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single<FirebaseFirestore> { FirebaseFirestore.getInstance() }

    single<Repo> { RepoImpl(fireStore = get<FirebaseFirestore>()) }
    factory <GetSubjectsBySemUseCase>{ GetSubjectsBySemUseCase(get<Repo>()) }
    factory <GetPdfDetailsUseCase>{ GetPdfDetailsUseCase(get<Repo>()) }

    viewModel { MyViewModel(getSubjectsBySemUseCase = get() , getPdfDetailsUseCase = get()) }
}