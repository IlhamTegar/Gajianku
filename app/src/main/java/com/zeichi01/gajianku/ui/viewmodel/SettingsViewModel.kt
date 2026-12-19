package com.zeichi01.gajianku.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zeichi01.gajianku.data.local.AppDatabase
import com.zeichi01.gajianku.domain.SupportedBanks
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val db: AppDatabase
) : ViewModel() {

    fun updateBank(bankName: String) {
        if (SupportedBanks.all.none { it.displayName == bankName }) return
        viewModelScope.launch {
            val user = db.userDao().getUserOnce() ?: return@launch
            db.userDao().update(user.copy(bankName = bankName))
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
