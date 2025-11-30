package com.example.examnest.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.examnest.common.ResultedState
import com.example.examnest.models.PdfModel
import com.example.examnest.models.SubjectModel
import com.example.examnest.useCase.GetPdfDetailsUseCase
import com.example.examnest.useCase.GetSubjectsBySemUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MyViewModel(
    private val getSubjectsBySemUseCase: GetSubjectsBySemUseCase,
    private val getPdfDetailsUseCase: GetPdfDetailsUseCase
) : ViewModel() {

    private val _getSubjectsBySemState = MutableStateFlow(GetSubjectsBySemDc())
    val getSubjectsBySemState = _getSubjectsBySemState.asStateFlow()

    private val _getPdfDetailsState = MutableStateFlow(GetPdfDetailsDc())
    val getPdfDetailsState = _getPdfDetailsState.asStateFlow()


    fun getSubjectBySem(sem: String) {


        viewModelScope.launch(Dispatchers.IO) {

            _getSubjectsBySemState.value = _getSubjectsBySemState.value.copy(
                loading = true
            )
            when (val result = getSubjectsBySemUseCase.invoke(sem = sem)) {
                is ResultedState.Success -> {
                    _getSubjectsBySemState.value = _getSubjectsBySemState.value.copy(
                        data = result.data,
                        loading = false
                    )
                }

                is ResultedState.Error -> {
                    _getSubjectsBySemState.value = _getSubjectsBySemState.value.copy(
                        error = result.error,
                        loading = false
                    )
                }

                ResultedState.Loading -> {

                }
            }
        }
    }


    fun getPdfDetails(domainName: String, domainValue: String) {
        viewModelScope.launch(Dispatchers.IO) {

            _getPdfDetailsState.value = _getPdfDetailsState.value.copy(
                loading = true,

                )

            when (val result =
                getPdfDetailsUseCase(domainName = domainName, domainValue = domainValue)
            ) {

                is ResultedState.Error -> {
                    _getPdfDetailsState.value = _getPdfDetailsState.value.copy(
                        loading = false,
                        error = result.error,
                        data = emptyList()
                    )
                }

                is ResultedState.Success -> {
                    _getPdfDetailsState.value = _getPdfDetailsState.value.copy(
                        loading = false,
                        data = result.data,

                        )
                }

                ResultedState.Loading -> Unit
            }
        }
    }


}

data class GetSubjectsBySemDc(
    val data: List<SubjectModel> = emptyList(),
    val loading: Boolean = false,
    val error: String = ""
)

data class GetPdfDetailsDc(
    val data: List<PdfModel> = emptyList(),
    val loading: Boolean = false,
    val error: String = ""
)