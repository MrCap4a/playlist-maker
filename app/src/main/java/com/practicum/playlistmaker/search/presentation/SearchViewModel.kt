package com.practicum.playlistmaker.search.presentation

import android.app.Application
import androidx.lifecycle.viewModelScope
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.search.domain.interfaces.SearchInteractor
import com.practicum.playlistmaker.search.domain.entities.Track
import com.practicum.playlistmaker.search.presentation.ui.models.SearchState
import com.practicum.playlistmaker.utils.Constants.Companion.SEARCH_DEBOUNCE_DELAY_MILLIS
import com.practicum.playlistmaker.utils.BaseViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SearchViewModel(application: Application, private val searchInteractor: SearchInteractor) :
    BaseViewModel<SearchState>(application) {
    private val resultList = ArrayList<Track>()

    private var lastQuery: String? = ""

    private var debounceJob: Job? = null

    fun searchRequest(newSearchText: String) {
        if (newSearchText.isNotEmpty()) {
            pushState(SearchState.Loading)

            viewModelScope.launch {
                searchInteractor.searchTracks(newSearchText)
                    .collect { searchResult ->
                        val items = searchResult.list
                        val statusMessage = searchResult.message

                        if (items != null) {
                            resultList.clear()
                            resultList.addAll(items)
                        }
                        when {
                            statusMessage != null -> {
                                if (statusMessage == getApplication<Application>().getString(
                                        R.string.nothing_found
                                    )
                                ) {
                                    pushState(
                                        SearchState.Empty(
                                            getApplication<Application>().getString(
                                                R.string.nothing_found
                                            )
                                        )
                                    )
                                } else {
                                    pushState(
                                        SearchState.Error(
                                            getApplication<Application>().getString(
                                                R.string.something_went_wrong
                                            )
                                        )
                                    )
                                }
                            }

                            else -> {
                                pushState(SearchState.Content(tracks = resultList))
                            }
                        }
                    }
            }
        }
    }

    fun searchDebounce(newSearchText: String) {
        debounceJob?.cancel()
        debounceJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_DELAY_MILLIS)
            lastQuery = newSearchText
            searchRequest(newSearchText)
        }
    }

    private fun pushState(state: SearchState) {
        updateState(state)
    }

    suspend fun getData(): List<Track> {
        return searchInteractor.getHistoryList()
    }

    fun clearHistory() {
        searchInteractor.clearHistory()
    }
}