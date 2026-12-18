package com.zeichi01.gajianku.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zeichi01.gajianku.data.local.AppDatabase
import com.zeichi01.gajianku.data.local.entity.IncomingNotification
import com.zeichi01.gajianku.data.repository.IncomeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class IncomeViewModel(db: AppDatabase) : ViewModel() {

    private val repository = IncomeRepository(db)

    val incoming: StateFlow<List<IncomingNotification>> =
        db.notificationDao().getRecentIncoming().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun applyAsSalary(notificationId: Long) {
        apply(notificationId, IncomeRepository.IncomeClassification.SALARY)
    }

    fun applyAsOtherIncome(notificationId: Long) {
        apply(notificationId, IncomeRepository.IncomeClassification.OTHER)
    }

    fun ignore(notificationId: Long) {
        viewModelScope.launch {
            val result = repository.ignoreIncome(notificationId)
            _message.value = result.exceptionOrNull()?.localizedMessage
                ?: "Transaksi diabaikan"
        }
    }

    fun clearMessage() {
        _message.value = null
    }

    private fun apply(
        notificationId: Long,
        classification: IncomeRepository.IncomeClassification
    ) {
        viewModelScope.launch {
            val result = repository.applyIncome(notificationId, classification)
            _message.value = result.exceptionOrNull()?.localizedMessage
                ?: "Pemasukan berhasil diproses"
        }
    }
}
