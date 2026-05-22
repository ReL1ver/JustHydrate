package com.example.justhydrate.ui

import android.app.Dialog
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.ViewModelProvider
import com.example.justhydrate.R
import com.example.justhydrate.data.entity.UserProfile
import com.example.justhydrate.databinding.DialogSettingsBinding

class SettingsDialogFragment : DialogFragment() {

    private lateinit var binding: DialogSettingsBinding
    private lateinit var viewModel: MainViewModel

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        binding = DialogSettingsBinding.inflate(layoutInflater)
        viewModel = ViewModelProvider(requireActivity())[MainViewModel::class.java]

        loadCurrentSettings()

        return AlertDialog.Builder(requireContext())
            .setTitle(R.string.settings_title)
            .setView(binding.root)
            .setPositiveButton(R.string.save) { _, _ ->
                saveSettings()
            }
            .setNegativeButton(R.string.cancel, null)
            .create()
    }

    private fun loadCurrentSettings() {
        viewModel.userProfile.value?.let { profile ->
            binding.editTextDailyGoal.setText(profile.dailyGoalMl.toString())
            binding.editTextReminderInterval.setText(profile.reminderIntervalMinutes.toString())
            binding.editTextWakeUpTime.setText(profile.wakeUpTime)
            binding.editTextSleepTime.setText(profile.sleepTime)
        }
    }

    private fun saveSettings() {
        val dailyGoal = binding.editTextDailyGoal.text.toString().toIntOrNull() ?: 2000
        val reminderInterval = binding.editTextReminderInterval.text.toString().toIntOrNull() ?: 60
        val wakeUpTime = binding.editTextWakeUpTime.text.toString().ifEmpty { "08:00" }
        val sleepTime = binding.editTextSleepTime.text.toString().ifEmpty { "22:00" }

        val profile = UserProfile(
            dailyGoalMl = dailyGoal,
            reminderIntervalMinutes = reminderInterval,
            wakeUpTime = wakeUpTime,
            sleepTime = sleepTime,
            glassSizeMl = 250
        )

        viewModel.updateProfile(profile)
    }
}