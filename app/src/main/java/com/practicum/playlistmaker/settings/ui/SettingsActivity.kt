package com.practicum.playlistmaker.settings.ui

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.creator.Creator
import com.practicum.playlistmaker.core.ui.initializeToolbar
import com.practicum.playlistmaker.databinding.ActivitySettingsBinding

class SettingsActivity : AppCompatActivity() {
    val viewModel: SettingsViewModel by viewModels {
        SettingsViewModel.getFactory(
            Creator.sharingInteractor, Creator.darkThemeInteractor,
            Creator.themeApplier)
    }
    lateinit var binding: ActivitySettingsBinding

    override fun onCreate(svedInstanceState: Bundle?) {
        super.onCreate(svedInstanceState)
        enableEdgeToEdge()
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.settings)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initializeToolbar(R.string.settings)

        binding.settingsButtonShareApp.setOnClickListener {
            viewModel.shareLinkApp()
        }

        binding.settingsButtonWriteToSupport.setOnClickListener {
            viewModel.openEmailSupport()
        }

        binding.settingsButtonUserAgreement.setOnClickListener {
            viewModel.openUserAgreement()
        }

        viewModel.themeSwitcherIsChecked.observe(this) {
            binding.themeSwitcher.isChecked = it
        }

        binding.themeSwitcher.setOnCheckedChangeListener { _, checked ->
            viewModel.themeSwitch(checked)
        }

        viewModel.message.observe(this) {
            Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
        }
    }
}

