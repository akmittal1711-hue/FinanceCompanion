package com.financecompanion.ui.theme

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.financecompanion.databinding.FragmentSettingsBinding
import com.financecompanion.utils.ThemePreferenceManager

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Restore saved choice
        when (ThemePreferenceManager.getSavedTheme(requireContext())) {
            ThemePreferenceManager.THEME_LIGHT  -> binding.rgTheme.check(binding.rbLight.id)
            ThemePreferenceManager.THEME_DARK   -> binding.rgTheme.check(binding.rbDark.id)
            else                                -> binding.rgTheme.check(binding.rbSystem.id)
        }

        binding.rgTheme.setOnCheckedChangeListener { _, checkedId ->
            val theme = when (checkedId) {
                binding.rbLight.id -> ThemePreferenceManager.THEME_LIGHT
                binding.rbDark.id  -> ThemePreferenceManager.THEME_DARK
                else               -> ThemePreferenceManager.THEME_SYSTEM
            }
            ThemePreferenceManager.saveTheme(requireContext(), theme)
            ThemePreferenceManager.applyTheme(theme)
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}