package com.practicum.playlistmaker.utils

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData

abstract class BaseViewModel<T>(application: Application) : AndroidViewModel(application) {

    private val stateMutableLiveData = MutableLiveData<T>()

    fun observeStateLiveData(): LiveData<T> = stateMutableLiveData

    fun getCurrentState(): T? = stateMutableLiveData.value

    protected fun updateState(state: T) {
        stateMutableLiveData.postValue(state)
    }

    protected fun updateStateSync(state: T) {
        stateMutableLiveData.value = state
    }
}
