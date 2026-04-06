package com.financecompanion.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.financecompanion.R
import com.financecompanion.data.local.entity.TransactionCategory
import com.financecompanion.databinding.FragmentDashboardBinding
import com.financecompanion.ui.transactions.TransactionAdapter
import com.financecompanion.utils.formatCurrency
import com.financecompanion.viewmodel.FinanceViewModel
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import kotlinx.coroutines.*

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!
    private val viewModel: FinanceViewModel by activityViewModels()
    private lateinit var recentAdapter: TransactionAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupPieChart()
        observeData()
        setupClicks()
    }

    private fun setupRecyclerView() {
        recentAdapter = TransactionAdapter { transaction ->
            val action = DashboardFragmentDirections
                .actionDashboardFragmentToAddEditTransactionFragment(transaction.id)
            findNavController().navigate(action)
        }
        binding.rvRecentTransactions.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = recentAdapter
            isNestedScrollingEnabled = false
        }
    }

    private fun setupPieChart() {
        binding.pieChart.apply {
            description.isEnabled = false
            isDrawHoleEnabled = true
            holeRadius = 58f
            transparentCircleRadius = 61f
            setDrawCenterText(true)
            centerText = "Spending"
            legend.isEnabled = false
        }
    }

    private fun observeData() {
        viewModel.balance.observe(viewLifecycleOwner) { balance ->
            binding.tvBalance.text = (balance ?: 0.0).formatCurrency()
            binding.tvBalance.alpha = 0f
            binding.tvBalance.animate().alpha(1f).setDuration(500).start()
        }
        viewModel.totalIncome.observe(viewLifecycleOwner) {
            binding.tvIncome.text = (it ?: 0.0).formatCurrency()
        }
        viewModel.totalExpenses.observe(viewLifecycleOwner) {
            binding.tvExpenses.text = (it ?: 0.0).formatCurrency()
        }
        viewModel.transactions.observe(viewLifecycleOwner) { all ->
            val recent = all.take(5)
            recentAdapter.submitList(recent)
            binding.tvNoTransactions.visibility =
                if (recent.isEmpty()) View.VISIBLE else View.GONE

            CoroutineScope(Dispatchers.IO).launch {
                val spending = viewModel.getSpendingByCategory()
                withContext(Dispatchers.Main) { updatePieChart(spending) }
            }
        }
    }

    private fun updatePieChart(spending: Map<TransactionCategory, Double>) {
        if (spending.isEmpty()) return
        val colors = listOf(
            0xFFFF6B6B.toInt(), 0xFF4ECDC4.toInt(), 0xFF45B7D1.toInt(),
            0xFF96CEB4.toInt(), 0xFFFFCC02.toInt(), 0xFFDDA0DD.toInt()
        )
        val entries = spending.entries.map { (cat, amount) ->
            PieEntry(amount.toFloat(), cat.emoji)
        }
        val dataSet = PieDataSet(entries, "").apply {
            this.colors = colors.take(entries.size)
            sliceSpace = 2f
            valueTextSize = 0f
        }
        binding.pieChart.data = PieData(dataSet)
        binding.pieChart.invalidate()
    }

    private fun setupClicks() {
        binding.fabAddTransaction.setOnClickListener {
            findNavController().navigate(
                R.id.action_dashboardFragment_to_addEditTransactionFragment
            )
        }
        binding.tvSeeAll.setOnClickListener {
            findNavController().navigate(
                R.id.action_dashboardFragment_to_transactionsFragment
            )
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}