package com.financecompanion.ui.transactions

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.financecompanion.data.local.entity.Transaction
import com.financecompanion.data.local.entity.TransactionCategory
import com.financecompanion.data.local.entity.TransactionType
import com.financecompanion.databinding.FragmentAddEditTransactionBinding
import com.financecompanion.utils.toFormattedDate
import com.financecompanion.viewmodel.FinanceViewModel
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.snackbar.Snackbar

class AddEditTransactionFragment : Fragment() {

    private var _binding: FragmentAddEditTransactionBinding? = null
    private val binding get() = _binding!!
    private val viewModel: FinanceViewModel by activityViewModels()
    private val args: AddEditTransactionFragmentArgs by navArgs()

    private var selectedDate = System.currentTimeMillis()
    private var editingTransaction: Transaction? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAddEditTransactionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupCategoryDropdown()
        setupDatePicker()

        val id = args.transactionId
        if (id != -1L) loadForEdit(id)

        binding.btnSave.setOnClickListener { saveTransaction() }
        binding.btnCancel.setOnClickListener { findNavController().navigateUp() }
    }

    private fun setupCategoryDropdown() {
        val items = TransactionCategory.values().map { "${it.emoji} ${it.displayName}" }
        binding.actvCategory.setAdapter(
            ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, items)
        )
    }

    private fun setupDatePicker() {
        binding.tvDate.text = selectedDate.toFormattedDate()
        binding.tvDate.setOnClickListener {
            MaterialDatePicker.Builder.datePicker()
                .setTitleText("Select Date")
                .setSelection(selectedDate)
                .build()
                .also { picker ->
                    picker.addOnPositiveButtonClickListener { sel ->
                        selectedDate = sel
                        binding.tvDate.text = sel.toFormattedDate()
                    }
                    picker.show(parentFragmentManager, "date_picker")
                }
        }
    }

    private fun loadForEdit(id: Long) {
        viewModel.transactions.observe(viewLifecycleOwner) { list ->
            val t = list.find { it.id == id } ?: return@observe
            editingTransaction = t
            binding.etAmount.setText(t.amount.toString())
            binding.etNote.setText(t.note)
            selectedDate = t.date
            binding.tvDate.text = t.date.toFormattedDate()
            binding.actvCategory.setText("${t.category.emoji} ${t.category.displayName}", false)
            if (t.type == TransactionType.INCOME) binding.rgType.check(binding.rbIncome.id)
            else binding.rgType.check(binding.rbExpense.id)
            binding.btnSave.text = "Update"
        }
    }

    private fun saveTransaction() {
        val amount = binding.etAmount.text.toString().toDoubleOrNull()
        if (amount == null || amount <= 0) {
            Snackbar.make(binding.root, "Enter a valid amount", Snackbar.LENGTH_SHORT).show()
            return
        }
        val categoryText = binding.actvCategory.text.toString()
        val category = TransactionCategory.values()
            .find { categoryText.contains(it.displayName) } ?: TransactionCategory.OTHER
        val type = if (binding.rbIncome.isChecked) TransactionType.INCOME else TransactionType.EXPENSE
        val note = binding.etNote.text.toString()

        if (editingTransaction != null) {
            viewModel.updateTransaction(editingTransaction!!.copy(
                amount = amount, type = type, category = category, note = note, date = selectedDate
            ))
        } else {
            viewModel.insertTransaction(
                Transaction(amount = amount, type = type, category = category, note = note, date = selectedDate)
            )
        }
        findNavController().navigateUp()
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}