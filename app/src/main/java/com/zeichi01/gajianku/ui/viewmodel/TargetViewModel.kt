package com.zeichi01.gajianku.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zeichi01.gajianku.data.local.AppDatabase
import com.zeichi01.gajianku.data.local.entity.SavingsTarget
import com.zeichi01.gajianku.data.repository.SavingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TargetViewModel(
    db: AppDatabase
) : ViewModel() {

    private val targetRepo = SavingsRepository(db)
    val activeTargets: StateFlow<List<SavingsTarget>> = targetRepo.getActiveTargets()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val totalCollected: StateFlow<Long> = targetRepo.getActiveBalance()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0L
        )

    val completedTargets: StateFlow<List<SavingsTarget>> = targetRepo.getCompletedTargets()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addTarget(name: String, amount: Long, priority: String) {
        viewModelScope.launch {
            targetRepo.addTarget(name = name, targetAmount = amount, priority = priority)
        }
    }

    fun updateTargetOrder(reorderedTargets: List<SavingsTarget>) {
        viewModelScope.launch {
            targetRepo.reorderTargets(
                reorderedTargets.mapIndexed { index, target -> target.copy(sortOrder = index) }
            )
        }
    }

    // DIUBAH: Kembalikan uang ke Tabungan Wajib sebelum hapus
    fun deleteTarget(target: SavingsTarget) {
        viewModelScope.launch {
            targetRepo.deleteTarget(target)
        }
    }

    fun markAsBought(target: SavingsTarget, actualPrice: Long) {
        viewModelScope.launch {
            targetRepo.markAsBought(target.id, actualPrice)
        }
    }
}