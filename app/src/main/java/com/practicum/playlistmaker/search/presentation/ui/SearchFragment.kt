package com.practicum.playlistmaker.search.presentation.ui

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.databinding.FragmentSearchBinding
import com.practicum.playlistmaker.search.domain.entities.Track
import com.practicum.playlistmaker.search.presentation.SearchViewModel
import com.practicum.playlistmaker.search.presentation.ui.models.SearchState
import com.practicum.playlistmaker.utils.Constants
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel

class SearchFragment : Fragment() {

    lateinit var binding: FragmentSearchBinding

    private val searchViewModel: SearchViewModel by viewModel()

    private lateinit var sharedPrefs: SharedPreferences
    private lateinit var listener: SharedPreferences.OnSharedPreferenceChangeListener

    private var searchQuery: String = ""
    private var trackList = ArrayList<Track>()
    private var searchAdapter = SearchAdapter(trackList)
    private var historyTracks = ArrayList<Track>()
    private var historyAdapter = SearchAdapter(historyTracks)

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentSearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        observeViewModel()

        binding.recyclerViewSearch.adapter = searchAdapter
        sharedPrefs = requireContext().getSharedPreferences(
            Constants.PLAYLISTMAKER_SHAREDPREFS,
            AppCompatActivity.MODE_PRIVATE
        )

        loadSearchHistory()

        setupHistoryVisibility()

        observePreferences()

        setupKeyboardSearch()

        setupTextInput()

        setupButtons()

        setupClearHistoryButton()
    }

    private fun setupButtons() {
        binding.placeholderSearchButton.setOnClickListener {
            searchViewModel.searchRequest(searchQuery)
        }
    }

    private fun setupKeyboardSearch() {
        binding.searchActivityEdittext.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                if (searchQuery.isNotEmpty()) {
                    searchViewModel.searchRequest(searchQuery)
                }
                true
            }
            false
        }
    }

    private fun observePreferences() {
        listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
            lifecycleScope.launch {
                historyTracks = searchViewModel.getData() as ArrayList<Track>
                historyAdapter = SearchAdapter(historyTracks)
                binding.recyclerViewListenedTracks.adapter = historyAdapter
                historyAdapter.notifyItemRangeChanged(0, historyTracks.lastIndex)
            }
        }
        sharedPrefs.registerOnSharedPreferenceChangeListener(listener)
    }

    private fun setupHistoryVisibility() {
        binding.searchActivityEdittext.setOnFocusChangeListener { _, hasFocus ->
            binding.layoutOfListenedTracks.visibility =
                if (hasFocus && searchQuery.isEmpty() && historyTracks.isNotEmpty()) {
                    View.VISIBLE
                } else {
                    View.GONE
                }
            binding.recyclerViewSearch.isVisible = !binding.layoutOfListenedTracks.isVisible
        }
    }

    private fun observeViewModel() {
        searchViewModel.observeStateLiveData().observe(viewLifecycleOwner) {
            render(it)
        }
    }

    private fun setupClearHistoryButton() {
        binding.searchHistoryClearButton.setOnClickListener {
            searchViewModel.clearHistory()
            lifecycleScope.launch {
                historyTracks = searchViewModel.getData() as ArrayList<Track>
                historyAdapter = SearchAdapter(historyTracks)
                binding.recyclerViewListenedTracks.adapter = historyAdapter
                historyAdapter.notifyItemRangeChanged(0, historyTracks.lastIndex)
                clearSearchState()
                Toast.makeText(requireContext(), "История очищена", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupTextInput() {
        binding.searchClearEdittextImageview.setOnClickListener {
            binding.searchActivityEdittext.setText("")
            clearSearchState()
            hideKeyboard()
            binding.searchActivityEdittext.requestFocus()
        }

        val textWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                binding.searchClearEdittextImageview.visibility = clearButtonVisibility(s)
                searchQuery = s.toString().trim()

                if (searchQuery != "") {
                    searchViewModel.searchDebounce(searchQuery)
                }

                if (binding.searchActivityEdittext.hasFocus() && searchQuery.isNotEmpty()) {
                    binding.layoutOfListenedTracks.visibility = View.GONE
                }
                if (binding.searchActivityEdittext.hasFocus() && searchQuery.isEmpty() && historyTracks.isNotEmpty()) {
                    binding.layoutOfListenedTracks.visibility = View.VISIBLE
                }
                if (searchQuery.isEmpty() && historyTracks.isNotEmpty()) {
                    trackList.clear()
                    searchAdapter.setTracks(trackList)
                    searchAdapter.notifyItemRangeChanged(0, trackList.lastIndex)
                    clearSearchState()
                }
            }

            override fun afterTextChanged(s: Editable?) {}
        }
        binding.searchActivityEdittext.addTextChangedListener(textWatcher)
    }

    private fun hideKeyboard() {
        val view: View? = requireActivity().currentFocus
        if (view != null) {
            val imm =
                requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(requireView().windowToken, 0)
        }
    }

    private fun loadSearchHistory() {
        lifecycleScope.launch {
            historyTracks = searchViewModel.getData() as ArrayList<Track>
            historyAdapter = SearchAdapter(historyTracks)
            binding.recyclerViewListenedTracks.adapter = historyAdapter
            historyAdapter.notifyItemRangeChanged(0, historyTracks.lastIndex)
        }
    }

    private fun render(state: SearchState) {
        when (state) {
            is SearchState.Loading -> showLoading()
            is SearchState.Error -> showError(state.errorMessage)
            is SearchState.Empty -> showEmpty(state.message)
            is SearchState.Content -> showContent(state.tracks)
        }
    }

    private fun showLoading() {
        binding.recyclerViewSearch.visibility = View.GONE
        binding.layoutOfListenedTracks.visibility = View.GONE
        binding.placeholderSearchScreenText.visibility = View.GONE
        binding.placeholderSearchScreenImage.visibility = View.GONE
        binding.placeholderSearchButton.visibility = View.GONE
        binding.progressBar.visibility = View.VISIBLE
        hideKeyboard()
    }

    private fun showError(errorMessage: String) {
        binding.recyclerViewSearch.visibility = View.GONE
        binding.layoutOfListenedTracks.visibility = View.GONE
        binding.placeholderSearchScreenText.visibility = View.VISIBLE
        binding.placeholderSearchScreenImage.visibility = View.VISIBLE
        binding.placeholderSearchButton.visibility = View.VISIBLE
        binding.progressBar.visibility = View.GONE
        binding.placeholderSearchScreenText.text = errorMessage
        binding.placeholderSearchScreenImage.setImageResource(R.drawable.placeholder_no_network)
    }

    private fun showEmpty(emptyMessage: String) {
        showError(emptyMessage)
        binding.placeholderSearchScreenImage.setImageResource(R.drawable.placeholder_nothing_found)
        binding.placeholderSearchButton.visibility = View.GONE
        binding.placeholderSearchScreenText.visibility = View.VISIBLE
        binding.placeholderSearchScreenImage.visibility = View.VISIBLE
    }

    private fun showContent(trackList: List<Track>) {
        binding.recyclerViewSearch.visibility = View.VISIBLE
        binding.layoutOfListenedTracks.visibility = View.GONE
        binding.placeholderSearchScreenImage.visibility = View.GONE
        binding.placeholderSearchScreenText.visibility = View.GONE
        binding.placeholderSearchButton.visibility = View.GONE
        binding.progressBar.visibility = View.GONE
        searchAdapter.setTracks(trackList)
    }

    private fun clearSearchState() {
        trackList.clear()
        searchAdapter.setTracks(trackList)
        searchAdapter.notifyItemRangeChanged(0, trackList.lastIndex)
        binding.placeholderSearchScreenText.visibility = View.GONE
        binding.placeholderSearchScreenImage.visibility = View.GONE
        binding.placeholderSearchButton.visibility = View.GONE
        binding.layoutOfListenedTracks.visibility = View.GONE
    }

    private fun clearButtonVisibility(s: CharSequence?): Int {
        return if (s.isNullOrEmpty()) View.GONE else View.VISIBLE
    }
}
