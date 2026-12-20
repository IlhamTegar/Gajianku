package com.zeichi01.gajianku.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zeichi01.gajianku.data.local.AppDatabase
import com.zeichi01.gajianku.data.local.entity.Category
import com.zeichi01.gajianku.data.local.entity.Preset
import com.zeichi01.gajianku.data.local.entity.PresetItem
import com.zeichi01.gajianku.data.repository.PresetRepository
import com.zeichi01.gajianku.domain.SupportedBanks
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val db: AppDatabase
) : ViewModel() {

    private val presetRepository = PresetRepository(db.presetDao(), db.categoryDao())

    fun updateBank(bankName: String) {
        if (SupportedBanks.all.none { it.displayName == bankName }) return
        viewModelScope.launch {
            val user = db.userDao().getUserOnce() ?: return@launch
            db.userDao().update(user.copy(bankName = bankName))
        }
    }

    val presets: StateFlow<List<Preset>> = db.presetDao().getAllPresets().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val categories: StateFlow<List<Category>> = db.categoryDao().getAll().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    fun createCustomPreset(name: String, percentages: Map<Long, Float>) {
        val cleanName = name.trim()
        if (cleanName.isEmpty() || presets.value.size >= 5) return
        viewModelScope.launch {
            val currentCategories = presetRepository.getAllCategories().first()
            val items = currentCategories.mapNotNull { category ->
                percentages[category.id]?.let { percentage ->
                    PresetItem(
                        presetId = 0,
                        categoryId = category.id,
                        percentage = percentage
                    )
                }
            }
            presetRepository.savePreset(
                presetId = null,
                name = cleanName,
                items = items
            )
        }
    }

    fun updateActivePreset(presetId: Long) {
        viewModelScope.launch {
            val presetExists = db.presetDao().getPresetById(presetId) != null
            if (!presetExists) return@launch
            val user = db.userDao().getUserOnce() ?: return@launch
            db.userDao().update(user.copy(activePresetId = presetId))
        }
    }

    fun updateOtherIncomeEmergencyPercent(percent: Int) {
        if (percent !in 0..100) return
        viewModelScope.launch {
            val user = db.userDao().getUserOnce() ?: return@launch
            db.userDao().update(user.copy(otherIncomeEmergencyPercent = percent))
        }
    }

    fun updatePayday(payday: Int?) {
        if (payday != null && payday !in 1..31) return
        viewModelScope.launch {
            val user = db.userDao().getUserOnce() ?: return@launch
            db.userDao().update(user.copy(payday = payday))
        }
    }
}
