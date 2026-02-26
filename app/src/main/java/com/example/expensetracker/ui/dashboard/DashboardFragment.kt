package com.example.expensetracker.ui.dashboard

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.expensetracker.data.model.Resource
import com.example.expensetracker.databinding.FragmentDashboardBinding
import com.example.expensetracker.ui.MainActivity
import com.example.expensetracker.utils.formatCurrency
import com.example.expensetracker.viewmodel.ExpenseViewModel
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.utils.ColorTemplate

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ExpenseViewModel by activityViewModels()

    // Pie chart colors
    private val chartColors = listOf(
        Color.parseColor("#6C63FF"),
        Color.parseColor("#FF6584"),
        Color.parseColor("#43B89C"),
        Color.parseColor("#FF8C42"),
        Color.parseColor("#4BC6B9"),
        Color.parseColor("#FFC107"),
        Color.parseColor("#7C4DFF"),
        Color.parseColor("#FF5252"),
        Color.parseColor("#00BCD4"),
        Color.parseColor("#8BC34A")
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val mainActivity = activity as? MainActivity
        binding.tvUserName.text = "Hello, ${mainActivity?.expenseViewModel?.let {
            com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.displayName ?: "User"
        }}"

        observeStats()
        setupPieChart()
        setupLineChart()
    }

    private fun observeStats() {
        viewModel.totalExpense.observe(viewLifecycleOwner) {
            binding.tvTotalExpense.text = it.formatCurrency()
        }

        viewModel.monthlyExpense.observe(viewLifecycleOwner) {
            binding.tvMonthlyExpense.text = it.formatCurrency()
        }

        viewModel.categoryBreakdown.observe(viewLifecycleOwner) { breakdown ->
            updatePieChart(breakdown)
        }

        viewModel.monthlyTrend.observe(viewLifecycleOwner) { trend ->
            updateLineChart(trend)
        }
    }

    private fun setupPieChart() {
        binding.pieChart.apply {
            description.isEnabled = false
            isDrawHoleEnabled = true
            holeRadius = 45f
            setHoleColor(Color.TRANSPARENT)
            transparentCircleRadius = 50f
            legend.isEnabled = true
            setEntryLabelColor(Color.WHITE)
            setEntryLabelTextSize(10f)
            animateY(800)
        }
    }

    private fun updatePieChart(breakdown: Map<String, Double>) {
        if (breakdown.isEmpty()) return
        val entries = breakdown.entries.mapIndexed { _, entry ->
            PieEntry(entry.value.toFloat(), entry.key)
        }
        val dataSet = PieDataSet(entries, "Categories").apply {
            colors = chartColors
            sliceSpace = 3f
            selectionShift = 5f
            valueTextColor = Color.WHITE
            valueTextSize = 11f
        }
        binding.pieChart.data = PieData(dataSet)
        binding.pieChart.invalidate()
    }

    private fun setupLineChart() {
        binding.lineChart.apply {
            description.isEnabled = false
            setTouchEnabled(true)
            isDragEnabled = true
            setScaleEnabled(true)
            setPinchZoom(true)
            xAxis.apply {
                granularity = 1f
                setDrawGridLines(false)
            }
            axisLeft.setDrawGridLines(true)
            axisRight.isEnabled = false
            legend.isEnabled = true
            animateX(800)
        }
    }

    private fun updateLineChart(trend: Map<String, Double>) {
        if (trend.isEmpty()) return
        val keys = trend.keys.toList()
        val entries = keys.mapIndexed { index, key ->
            Entry(index.toFloat(), trend[key]!!.toFloat())
        }
        val dataSet = LineDataSet(entries, "Monthly Spending").apply {
            color = Color.parseColor("#6C63FF")
            valueTextColor = Color.parseColor("#6C63FF")
            lineWidth = 2.5f
            circleRadius = 4f
            setCircleColor(Color.parseColor("#6C63FF"))
            mode = LineDataSet.Mode.CUBIC_BEZIER
            setDrawFilled(true)
            fillColor = Color.parseColor("#6C63FF")
            fillAlpha = 40
        }
        binding.lineChart.xAxis.valueFormatter = IndexAxisValueFormatter(keys)
        binding.lineChart.data = LineData(dataSet)
        binding.lineChart.invalidate()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}