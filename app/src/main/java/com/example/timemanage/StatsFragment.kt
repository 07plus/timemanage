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

class StatsFragment : Fragment() {

    private var _binding: View? = null
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var barChart: BarChart
    private lateinit var pieChart: PieChart

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        val view = inflater.inflate(R.layout.fragment_starts, container, false)
        _binding = view
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        dbHelper = DatabaseHelper(requireContext())

        barChart = view.findViewById(R.id.barChart_focus)
        pieChart = view.findViewById(R.id.pieChart_completion)

        // 柱状图外观设置
        barChart.getDescription().setEnabled(false)
        barChart.getLegend().setEnabled(false)
        barChart.setScaleEnabled(false)
        barChart.getAxisRight().setEnabled(false)
        barChart.getAxisLeft().setAxisMinimum(0f)

        // 饼图外观设置
        pieChart.getDescription().setEnabled(false)
        pieChart.setDrawHoleEnabled(true)
        pieChart.setHoleRadius(55f)
        pieChart.setTransparentCircleRadius(60f)
        pieChart.setUsePercentValues(true)
        pieChart.getLegend().setTextColor(Color.BLACK)
        pieChart.getLegend().setTextSize(12f)

        //刷新按钮
        val btnRefresh = view.findViewById<ImageView>(R.id.iv_refresh_stats)
        btnRefresh.setOnClickListener {

            loadChartData()

            android.widget.Toast.makeText(requireContext(), "统计已刷新", android.widget.Toast.LENGTH_SHORT).show()
        }
    }


    //加载图表
    override fun onResume() {
        super.onResume()
        loadChartData()
    }

    // 读取数据库并刷新两张图
    private fun loadChartData() {
        try {
            //柱状图
            val focusData = dbHelper.getLast7DaysFocusData()
            val entries = ArrayList<BarEntry>()
            val labels = ArrayList<String>()

            if (focusData.isEmpty()) {
                entries.add(BarEntry(0f, 0f))
                labels.add("无")
            } else {
                for (i in 0 until focusData.size) {
                    val pair = focusData.get(i)
                    val dateLabel = pair.first
                    val minutes = pair.second

                    entries.add(BarEntry(i.toFloat(), minutes.toFloat()))

                    labels.add(dateLabel)
                }
            }

            val barDataSet = BarDataSet(entries, "专注分钟数")
            barDataSet.colors = ColorTemplate.MATERIAL_COLORS.toList()
            barDataSet.setValueTextSize(12f)

            val barData = BarData(barDataSet)
            barChart.setData(barData)

            val xAxis = barChart.getXAxis()
            xAxis.setValueFormatter(IndexAxisValueFormatter(labels))
            xAxis.setPosition(XAxis.XAxisPosition.BOTTOM)
            xAxis.setDrawGridLines(false)
            xAxis.setGranularity(1f)

            barChart.invalidate()


            //图饼，待办率
            val stats = dbHelper.getTaskCompletionData()
            val total = stats.total
            val completed = stats.completed
            val pending = stats.pending

            if (total == 0) {
                // 没有任何待办，清空饼图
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
                    pieChart.invalidate()
                }
            }

        }

        catch (e: Exception) {

            e.printStackTrace()
            Log.e("Stats_Error", "图表加载失败: " + e.message)
        }
        //专注时长统计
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


