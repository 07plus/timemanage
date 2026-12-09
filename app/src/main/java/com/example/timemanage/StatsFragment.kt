package com.example.timemanage

import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.formatter.PercentFormatter
import com.github.mikephil.charting.utils.ColorTemplate
import java.util.ArrayList

class `StatsFragment.kt` : Fragment() {

    private var _binding: View? = null
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var barChart: BarChart
    private lateinit var pieChart: PieChart

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // 确保你的 XML 文件名是 fragment_stats
        val view = inflater.inflate(R.layout.fragment_stats, container, false)
        _binding = view
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        dbHelper = DatabaseHelper(requireContext())

        barChart = view.findViewById(R.id.barChart_focus)
        pieChart = view.findViewById(R.id.pieChart_completion)

        // 初始化图表样式
        barChart.getDescription().setEnabled(false)
        barChart.getLegend().setEnabled(false)
        barChart.setScaleEnabled(false)
        barChart.getAxisRight().setEnabled(false)
        barChart.getAxisLeft().setAxisMinimum(0f)

        pieChart.getDescription().setEnabled(false)
        pieChart.setDrawHoleEnabled(true)
        pieChart.setHoleRadius(55f)
        pieChart.setTransparentCircleRadius(60f)
        pieChart.setUsePercentValues(true)
        pieChart.getLegend().setTextColor(Color.BLACK)
        pieChart.getLegend().setTextSize(12f)
        val btnRefresh = view.findViewById<ImageView>(R.id.iv_refresh_stats)
        btnRefresh.setOnClickListener {
            // 重新加载图表数据
            loadChartData()
            // 提示用户
            android.widget.Toast.makeText(requireContext(), "统计已刷新", android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    // 每次切回该页面时，重新加载数据（实现实时更新的关键）
    override fun onResume() {
        super.onResume()
        loadChartData()
    }

    private fun loadChartData() {
        try {
            // ================= 1. 加载柱状图数据 =================
            val focusData = dbHelper.getLast7DaysFocusData()
            val entries = ArrayList<BarEntry>()
            val labels = ArrayList<String>()

            if (focusData.isEmpty()) {
                entries.add(BarEntry(0f, 0f))
                labels.add("无")
            } else {
                // 普通 for 循环，不用 forEach
                for (i in 0 until focusData.size) {
                    val pair = focusData.get(i)
                    val dateLabel = pair.first
                    val minutes = pair.second

                    // 添加数据点
                    entries.add(BarEntry(i.toFloat(), minutes.toFloat()))
                    // 添加 X 轴标签
                    labels.add(dateLabel)
                }
            }

            val barDataSet = BarDataSet(entries, "专注分钟数")
            barDataSet.setColors(ColorTemplate.MATERIAL_COLORS)
            barDataSet.setValueTextSize(12f)

            val barData = BarData(barDataSet)
            barChart.setData(barData)

            val xAxis = barChart.getXAxis()
            xAxis.setValueFormatter(IndexAxisValueFormatter(labels))
            xAxis.setPosition(XAxis.XAxisPosition.BOTTOM)
            xAxis.setDrawGridLines(false)
            xAxis.setGranularity(1f)

            barChart.invalidate() // 刷新图表

            // ================= 2. 加载环形图数据 =================
            val stats = dbHelper.getTaskCompletionData() // 获取真实的 TaskStats 对象
            val total = stats.total
            val completed = stats.completed
            val pending = stats.pending

            if (total == 0) {
                // 如果没有任何任务，清除图表
                pieChart.clear()
            } else {
                val pieEntries = ArrayList<PieEntry>()
                if (completed > 0) {
                    pieEntries.add(PieEntry(completed.toFloat(), "已完成"))
                }
                if (pending > 0) {
                    pieEntries.add(PieEntry(pending.toFloat(), "未完成"))
                }

                if (pieEntries.size > 0) {
                    val pieDataSet = PieDataSet(pieEntries, "")
                    val colors = ArrayList<Int>()
                    colors.add(Color.parseColor("#00BFFF"))
                    colors.add(Color.parseColor("#E0E0E0"))
                    pieDataSet.setColors(colors)
                    pieDataSet.setValueTextSize(14f)
                    pieDataSet.setValueTextColor(Color.parseColor("#2B7CF6"))
                    pieDataSet.setValueLinePart1OffsetPercentage(80f)
                    val pieData = PieData(pieDataSet)
                    pieData.setValueFormatter(PercentFormatter(pieChart))

                    pieChart.setData(pieData)
                    pieChart.invalidate() // 刷新图表
                }
            }

        }

        catch (e: Exception) {
            // 如果出错，在 Logcat 打印出来
            e.printStackTrace()
            Log.e("Stats_Error", "图表加载失败: " + e.message)
        }
        val totalMinutes=dbHelper.getTotalFocusMinutes()
        val hours=totalMinutes/60
        val minutes=totalMinutes%60
        val tvTotalTime=view?.findViewById<TextView>(R.id.tv_total_hours)
        if(tvTotalTime!=null){
            tvTotalTime.text=String.format("%d小时%d分钟",hours,minutes)
        }

    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}


