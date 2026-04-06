package com.financecompanion.ui.transactions

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.financecompanion.R
import com.financecompanion.databinding.FragmentTransactionsBinding
import com.financecompanion.viewmodel.FinanceViewModel
import com.google.android.material.snackbar.Snackbar

class TransactionsFragment : Fragment() {

    private var _binding: FragmentTransactionsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: FinanceViewModel by activityViewModels()
    private lateinit var adapter: TransactionAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentTransactionsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupSearch()
        setupSwipeToDelete()
        observeData()

        binding.fabAdd.setOnClickListener {
            findNavController().navigate(R.id.action_transactionsFragment_to_addEditTransactionFragment)
        }
    }

    private fun setupRecyclerView() {
        adapter = TransactionAdapter { transaction ->
            val action = TransactionsFragmentDirections
                .actionTransactionsFragmentToAddEditTransactionFragment(transaction.id)
            findNavController().navigate(action)
        }
        binding.rvTransactions.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@TransactionsFragment.adapter
        }
    }

    private fun setupSearch() {
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?) = false
            override fun onQueryTextChange(newText: String?): Boolean {
                viewModel.setSearchQuery(newText ?: "")
                return true
            }
        })
    }

    private fun observeData() {
        viewModel.transactions.observe(viewLifecycleOwner) { list ->
            adapter.submitList(list)
            binding.tvEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    private fun setupSwipeToDelete() {
        val swipe = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(rv: RecyclerView, vh: RecyclerView.ViewHolder, t: RecyclerView.ViewHolder) = false
            override fun onSwiped(vh: RecyclerView.ViewHolder, dir: Int) {
                val transaction = adapter.currentList[vh.adapterPosition]
                viewModel.deleteTransaction(transaction.id)
                Snackbar.make(binding.root, "Deleted", Snackbar.LENGTH_LONG)
                    .setAction("Undo") { viewModel.insertTransaction(transaction) }
                    .show()
            }
        }
        ItemTouchHelper(swipe).attachToRecyclerView(binding.rvTransactions)
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}