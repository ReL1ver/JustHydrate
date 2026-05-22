package com.example.justhydrate.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.justhydrate.R
import com.example.justhydrate.data.entity.WaterRecord
import com.example.justhydrate.databinding.DialogAddWaterBinding
import com.example.justhydrate.databinding.FragmentMainBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class MainFragment : Fragment() {

    private var _binding: FragmentMainBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: MainViewModel
    private lateinit var adapter: WaterRecordAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentMainBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(requireActivity())[MainViewModel::class.java]

        setupRecyclerView()
        setupClickListeners()
        observeData()
    }

    private fun setupRecyclerView() {
        adapter = WaterRecordAdapter(
            onToggle = { record -> viewModel.toggleWaterRecord(record) },
            onDelete = { record -> showDeleteConfirmation(record) }
        )

        binding.recyclerViewHistory.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@MainFragment.adapter
        }
    }

    private fun setupClickListeners() {
        binding.fabAddWater.setOnClickListener { showAddWaterDialog() }
    }

    private fun showAddWaterDialog() {
        val dialogBinding = DialogAddWaterBinding.inflate(layoutInflater)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.add_water_title)
            .setView(dialogBinding.root)
            .setPositiveButton(R.string.add) { _, _ ->
                val amount = dialogBinding.editTextAmount.text.toString().toIntOrNull()
                if (amount != null && amount > 0) {
                    viewModel.addWaterRecord(amount)
                } else {
                    Toast.makeText(requireContext(), getString(R.string.enter_amount), Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .create()
            .show()
    }

    private fun showDeleteConfirmation(record: WaterRecord) {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.delete_record)
            .setMessage(getString(R.string.delete_record_message, record.amountMl))
            .setPositiveButton(R.string.delete) { _, _ -> viewModel.deleteRecord(record) }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun observeData() {
        viewModel.userProfile.observe(viewLifecycleOwner) { profile ->
            profile?.let {
                binding.textViewDailyGoal.text = getString(R.string.goal_format, it.dailyGoalMl)
                binding.progressBarWater.max = it.dailyGoalMl
                updateProgress()
            }
        }

        viewModel.todayRecords.observe(viewLifecycleOwner) { records ->
            adapter.submitList(records)
            binding.textViewTotalRecords.text = getString(R.string.records_count, records.size)
            binding.textViewEmptyState.visibility = if (records.isEmpty()) View.VISIBLE else View.GONE
            binding.recyclerViewHistory.visibility = if (records.isEmpty()) View.GONE else View.VISIBLE
        }

        viewModel.todayTotalWater.observe(viewLifecycleOwner) { total ->
            binding.textViewCurrentWater.text = getString(R.string.water_ml, total)
            updateProgress()
        }
    }

    private fun updateProgress() {
        val total = viewModel.todayTotalWater.value ?: 0
        val profile = viewModel.userProfile.value

        profile?.let {
            binding.progressBarWater.progress = total.coerceAtMost(it.dailyGoalMl)
            val percentage = if (it.dailyGoalMl > 0) (total * 100 / it.dailyGoalMl).coerceAtMost(100) else 0

            if (total >= it.dailyGoalMl) {
                binding.textViewGoalReached.visibility = View.VISIBLE
                binding.textViewProgress.text = "100%"
            } else {
                binding.textViewGoalReached.visibility = View.GONE
                binding.textViewProgress.text = getString(R.string.percentage_format, percentage)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}