package com.practicum.playlistmaker.settings.presentation.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.practicum.playlistmaker.databinding.FragmentSettingsBinding
import com.practicum.playlistmaker.settings.presentation.SettingsViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

class SettingsFragment : Fragment() {

    private lateinit var binding: FragmentSettingsBinding

    private val settingsViewModel: SettingsViewModel by viewModel()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        observeTheme()
        setupSupportEmailButton()
        setupShareAppButton()
        setupUserAgreementButton()
        setupThemeSwitch()
    }

    private fun setupSupportEmailButton() {
        binding.settingsScreenSendMailSupportTextview.setOnClickListener {
            settingsViewModel.sendEmail()
        }
    }

    private fun setupShareAppButton() {
        binding.settingsScreenShareappTextview.setOnClickListener {
            settingsViewModel.shareApp()
        }
    }

    private fun setupUserAgreementButton() {
        binding.settingsScreenUserAgreementTextview.setOnClickListener {
            settingsViewModel.openLink()
        }
    }

    private fun setupThemeSwitch() {
        binding.switchDarkTheme.setOnCheckedChangeListener { _, checked ->
            settingsViewModel.setTheme(checked)
        }
    }

    private fun observeTheme() {
        settingsViewModel.isNightLiveData.observe(viewLifecycleOwner) {
            binding.switchDarkTheme.isChecked = it
        }
    }
}
