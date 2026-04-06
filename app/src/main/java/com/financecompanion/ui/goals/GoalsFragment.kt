package com.financecompanion.ui.goals

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.financecompanion.data.local.entity.SavingsGoal
import com.financecompanion.databinding.FragmentGoalsBinding
import com.financecompanion.utils.formatCurrency
import com.financecompanion.viewmodel.FinanceViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.text.SimpleDateFormat
import java.util.*

class GoalsFragment : Fragment() {

    private var _binding: FragmentGoalsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: FinanceViewModel by activityViewModels()

    private val currentMonthYear: String
        get() = SimpleDateFormat("MM-yyyy", Locale.getDefault()).format(Date())

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentGoalsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.refreshGoalForMonth(currentMonthYear)
        observeGoal()
        binding.btnCreateGoal.setOnClickListener { showCreateDialog() }
        binding.btnAddSavings.setOnClickListener { showAddSavingsDialog() }
        binding.btnDeleteGoal.setOnClickListener { deleteGoal() }
    }

    private fun observeGoal() {
        viewModel.currentMonthGoal.observe(viewLifecycleOwner) { goal ->
            if (goal == null) {
                binding.layoutNoGoal.visibility = View.VISIBLE
                binding.layoutGoal.visibility   = View.GONE
            } else {
                binding.layoutNoGoal.visibility = View.GONE
                binding.layoutGoal.visibility   = View.VISIBLE
                binding.tvGoalTitle.text   = goal.title
                binding.tvGoalTarget.text  = "Target: ${goal.targetAmount.formatCurrency()}"
                binding.tvGoalCurrent.text = "Saved: ${goal.currentAmount.formatCurrency()}"
                binding.tvGoalPercent.text = "${goal.progressPercent}%"
                binding.progressBar.progress = goal.progressPercent
                binding.tvGoalStatus.text = if (goal.isCompleted) "🎉 Goal Completed!"
                else "${(goal.targetAmount - goal.currentAmount).formatCurrency()} remaining"
            }
        }
    }

    private fun showCreateDialog() {
        val layout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL; setPadding(48, 16, 48, 0)
        }
        val etTitle  = EditText(requireContext()).apply { hint = "Goal title" }
        val etAmount = EditText(requireContext()).apply {
            hint = "Target amount"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        }
        layout.addView(etTitle); layout.addView(etAmount)
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Create Monthly Goal").setView(layout)
            .setPositiveButton("Create") { _, _ ->
                val amount = etAmount.text.toString().toDoubleOrNull() ?: return@setPositiveButton
                viewModel.insertGoal(SavingsGoal(
                    title = etTitle.text.toString().ifBlank { "Savings Goal" },
                    targetAmount = amount, monthYear = currentMonthYear
                ))
                viewModel.refreshGoalForMonth(currentMonthYear)
            }
            .setNegativeButton("Cancel", null).show()
    }

    private fun showAddSavingsDialog() {
        val etAmount = EditText(requireContext()).apply {
            hint = "Amount to add"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
            setPadding(48, 16, 48, 0)
        }
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Add Savings").setView(etAmount)
            .setPositiveButton("Add") { _, _ ->
                val amount = etAmount.text.toString().toDoubleOrNull() ?: return@setPositiveButton
                val goal = viewModel.currentMonthGoal.value ?: return@setPositiveButton
                viewModel.addToGoal(goal, amount)
                viewModel.refreshGoalForMonth(currentMonthYear)
            }
            .setNegativeButton("Cancel", null).show()
    }

    private fun deleteGoal() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Delete Goal").setMessage("Are you sure?")
            .setPositiveButton("Delete") { _, _ ->
                val goal = viewModel.currentMonthGoal.value ?: return@setPositiveButton
                viewModel.deleteGoal(goal.id, currentMonthYear)
            }
            .setNegativeButton("Cancel", null).show()
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}