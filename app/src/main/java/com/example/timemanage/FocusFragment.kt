package com.example.timemanage

import android.os.Bundle
import android.os.CountDownTimer
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import java.text.SimpleDateFormat
import java.util.*

class FocusFragment : Fragment() {

    private var _binding: View? = null

    private lateinit var tvTimer: TextView
    private lateinit var tvStatus: TextView
    private lateinit var etGoal: EditText
    private lateinit var etMinutes: EditText
    private lateinit var layoutTimeSetting: LinearLayout
    private lateinit var btnStartPause: Button
    private lateinit var btnStop: Button
    private lateinit var dbHelper: DatabaseHelper

    private var timer: CountDownTimer? = null
    private var isRunning = false
    private var isPaused = false

    // 时间
    private var totalTimeMillis: Long = 25 * 60 * 1000L
    private var timeLeftInMillis: Long = totalTimeMillis
    private var currentGoal: String = ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = inflater.inflate(R.layout.fragment_focus, container, false)
        return _binding
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        dbHelper = DatabaseHelper(requireContext())

        tvTimer = view.findViewById(R.id.tv_focus_timer)
        tvStatus = view.findViewById(R.id.tv_focus_status)
        etGoal = view.findViewById(R.id.et_focus_goal)
        etMinutes = view.findViewById(R.id.et_focus_minutes)
        layoutTimeSetting = view.findViewById(R.id.layout_time_setting)
        btnStartPause = view.findViewById(R.id.btn_start_pause)
        btnStop = view.findViewById(R.id.btn_stop)

        updateTimerText(timeLeftInMillis)


        // 开始 、暂停 、继续按钮
        btnStartPause.setOnClickListener {
            if (!isRunning && !isPaused) {
                startFocus()
            } else if (isRunning) {
                pauseFocus()
            } else if (isPaused) {
                resumeFocus()
            }
        }

        // 结束按钮
        btnStop.setOnClickListener {
            if (isRunning || isPaused) {
                showStopDialog()
            } else {
                resetFocusUI()
            }
        }
    }

    private fun startFocus() {
        val goal = etGoal.text.toString().trim()
        val minutesStr = etMinutes.text.toString().trim()

        if (goal.isEmpty()) {
            Toast.makeText(requireContext(), "请输入专注目标", Toast.LENGTH_SHORT).show()
            return
        }

        if (minutesStr.isEmpty() || minutesStr.toInt() <= 0) {
            Toast.makeText(requireContext(), "请输入正确的时间", Toast.LENGTH_SHORT).show()
            return
        }

        currentGoal = goal
        totalTimeMillis = minutesStr.toInt() * 60 * 1000L
        timeLeftInMillis = totalTimeMillis

        isRunning = true
        isPaused = false

        // 按钮文字和状态显示
        btnStartPause.text = "暂停"
        btnStop.text = "作废"
        tvStatus.text = "专注中：$currentGoal"

        etGoal.isEnabled = false
        etMinutes.isEnabled = false
        layoutTimeSetting.visibility = View.GONE

        startCountDown()
    }


    // 启动倒计时器
    private fun startCountDown() {
        timer = object : CountDownTimer(timeLeftInMillis, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                timeLeftInMillis = millisUntilFinished
                updateTimerText(timeLeftInMillis)
            }

            // 时间到：保存本次专注记录

            override fun onFinish() {
                saveRecordToDatabase(totalTimeMillis)

                isRunning = false
                isPaused = false

                tvStatus.text = "专注完成，已记录"
                btnStartPause.text = "开始专注"
                btnStop.text = "重置"

                etGoal.isEnabled = true
                etMinutes.isEnabled = true
                layoutTimeSetting.visibility = View.VISIBLE

                Toast.makeText(requireContext(), "专注完成，记录已保存", Toast.LENGTH_LONG).show()
            }
        }.start()
    }

    // 暂停：取消计时器，保存剩余时间
    private fun pauseFocus() {
        timer?.cancel()
        isRunning = false
        isPaused = true

        btnStartPause.text = "继续"
        tvStatus.text = "已暂停"
    }

    // 继续：用剩余时间重新开始
    private fun resumeFocus() {
        isPaused = false
        isRunning = true

        btnStartPause.text = "暂停"
        tvStatus.text = "专注中：$currentGoal"

        startCountDown()
    }

    // 提前结束：弹确认框，确认后不保存记录
    private fun showStopDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("结束专注")
            .setMessage("提前结束不会记录本次时长，是否确定结束？")
            .setPositiveButton("确定结束") { _, _ ->
                timer?.cancel()
                resetFocusUI()
            }
            .setNegativeButton("继续", null)
            .show()
    }

    //界面复位
    private fun resetFocusUI() {
        isRunning = false
        isPaused = false
        timeLeftInMillis = totalTimeMillis

        updateTimerText(timeLeftInMillis)

        btnStartPause.text = "开始专注"
        btnStop.text = "结束"
        tvStatus.text = "未开始"

        etGoal.isEnabled = true
        etMinutes.isEnabled = true
        layoutTimeSetting.visibility = View.VISIBLE
    }

    // 写入专注记录：今天日期、分钟数、目标
    private fun saveRecordToDatabase(totalMillis: Long) {
        val minutes = (totalMillis / 1000 / 60).toInt()
        val date = SimpleDateFormat("yyyy-MM-dd", Locale.CHINA).format(Date())
        val goal = etGoal.text.toString().trim()

        if (minutes > 0) {
            dbHelper.insertFocusRecord(date, minutes, goal)
        }
    }

    private fun updateTimerText(millis: Long) {
        val minutes = (millis / 1000) / 60
        val seconds = (millis / 1000) % 60
        tvTimer.text = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
    }

    // 视图销毁时取消计时器
    override fun onDestroyView() {
        super.onDestroyView()
        timer?.cancel()
        _binding = null
    }
}