package com.financecompanion.ui.insights

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.financecompanion.data.local.entity.TransactionType
import com.financecompanion.databinding.FragmentInsightsBinding
import com.financecompanion.utils.formatCurrency
import com.financecompanion.viewmodel.FinanceViewModel
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import kotlinx.coroutines.*
import java.util.*

class InsightsFragment : Fragment() {

    private var _binding: FragmentInsightsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: FinanceViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentInsightsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupBarChart()
        observeData()
    }

    private fun setupBarChart() {
        binding.barChart.apply {
            description.isEnabled = false
            setFitBars(true)
            legend.isEnabled = false
            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                granularity = 1f
                setDrawGridLines(false)
            }
            axisLeft.axisMinimum = 0f
            axisRight.isEnabled = false
            animateY(800)
        }
    }

    private fun observeData() {
        viewModel.transactions.observe(viewLifecycleOwner) { transactions ->
            if (transactions.isEmpty()) {
                binding.tvNoData.visibility = View.VISIBLE
                return@observe
            }
            binding.tvNoData.visibility = View.GONE

            val cal = Calendar.getInstance()
            val thisWeekEnd   = cal.timeInMillis
            cal.add(Calendar.DAY_OF_YEAR, -7); val thisWeekStart = cal.timeInMillis
            cal.add(Calendar.DAY_OF_YEAR, -7); val lastWeekStart = cal.timeInMillis

            val thisWeek = transactions.filter {
                it.type == TransactionType.EXPENSE && it.date in thisWeekStart..thisWeekEnd
            }.sumOf { it.amount }

            val lastWeek = transactions.filter {
                it.type == TransactionType.EXPENSE && it.date in lastWeekStart..thisWeekStart
            }.sumOf { it.amount }

            binding.tvThisWeek.text = thisWeek.formatCurrency()
            binding.tvLastWeek.text = lastWeek.formatCurrency()
            val diff = thisWeek - lastWeek
            binding.tvWeekComparison.text = when {
                diff > 0 -> "↑ ${diff.formatCurrency()} more than last week"
                diff < 0 -> "↓ ${(-diff).formatCurrency()} less than last week"
                else     -> "Same as last week"
            }

            CoroutineScope(Dispatchers.IO).launch {
                val spending = viewModel.getSpendingByCategory()
                    .entries.sortedByDescending { it.value }.take(6)
                withContext(Dispatchers.Main) {
                    val entries = spending.mapIndexed { i, (_, v) -> BarEntry(i.toFloat(), v.toFloat()) }
                    val labels  = spending.map { (cat, _) -> cat.emoji }
                    val colors  = listOf(
                        Color.parseColor("#FF6B6B"), Color.parseColor("#4ECDC4"),
                        Color.parseColor("#45B7D1"), Color.parseColor("#96CEB4"),
                        Color.parseColor("#FFCC02"), Color.parseColor("#DDA0DD")
                    )
                    val dataSet = BarDataSet(entries, "").apply {
                        this.colors = colors.take(entries.size); valueTextSize = 10f
                    }
                    binding.barChart.apply {
                        data = BarData(dataSet)
                        xAxis.valueFormatter = IndexAxisValueFormatter(labels)
                        invalidate()
                    }
                    spending.firstOrNull()?.let { (cat, amount) ->
                        binding.tvHighestCategory.text = "${cat.emoji} ${cat.displayName}"
                        binding.tvHighestAmount.text   = amount.formatCurrency()
                    }
                }
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}