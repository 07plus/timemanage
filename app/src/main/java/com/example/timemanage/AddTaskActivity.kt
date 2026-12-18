package com.example.timemanage

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.DatePicker
import android.widget.EditText
import android.widget.Spinner
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.timemanage.DatabaseHelper
import java.util.Calendar
import kotlin.jvm.java

class AddTaskActivity : AppCompatActivity() {

    private var editTaskId: Int = -1
    private var selectedDate: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_task)

        val activity = this

        val etTitle: EditText = findViewById(R.id.et_add_title)
        val etDesc: EditText = findViewById(R.id.et_add_desc)
        val spinnerCategory: Spinner = findViewById(R.id.spinner_category)
        val tvSelectDate: TextView = findViewById(R.id.tv_select_date)
        val switchPinned: Switch = findViewById(R.id.switch_pinned)
        val btnSave: Button = findViewById(R.id.btn_save_task)
        val dbHelper: DatabaseHelper = DatabaseHelper(activity)

        val categories = arrayOf("课程", "社团", "考试", "其他")
        val adapter = ArrayAdapter(activity, android.R.layout.simple_spinner_item, categories)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerCategory.adapter = adapter

            //点击日期区域
        tvSelectDate.setOnClickListener(object : View.OnClickListener {
            override fun onClick(v: View?) {
                val calendar = Calendar.getInstance()
                val year = calendar.get(Calendar.YEAR)
                val month = calendar.get(Calendar.MONTH)
                val day = calendar.get(Calendar.DAY_OF_MONTH)

                // 选完日期的回调
                val listener = object : DatePickerDialog.OnDateSetListener {
                    override fun onDateSet(view: DatePicker?, y: Int, m: Int, d: Int) {
                        selectedDate = String.format("%04d-%02d-%02d", y, m + 1, d)
                        tvSelectDate.text = selectedDate
                    }
                }

                val dialog = DatePickerDialog(activity, listener, year, month, day)
                dialog.show()
            }
        })

        editTaskId = intent.getIntExtra("TASK_ID", -1)
        if (editTaskId != -1) {
            val oldTitle = intent.getStringExtra("TASK_TITLE")
            if (oldTitle != null) {
                etTitle.setText(oldTitle)
            }

            val oldDesc = intent.getStringExtra("TASK_DESC")
            if (oldDesc != null) {
                etDesc.setText(oldDesc)
            }

            val oldCategoryExtra = intent.getStringExtra("TASK_CATEGORY")
            var oldCategory = "其他"
            if (oldCategoryExtra != null) {
                oldCategory = oldCategoryExtra
            }
            val categoryPosition = categories.indexOf(oldCategory)
            if (categoryPosition >= 0) {
                spinnerCategory.setSelection(categoryPosition)
            } else {
                spinnerCategory.setSelection(3)
            }

            // 截止日期
            val deadlineExtra = intent.getStringExtra("TASK_DEADLINE")
            var deadline = ""
            if (deadlineExtra != null) {
                deadline = deadlineExtra
            }
            selectedDate = deadline
            if (selectedDate.isEmpty()) {
                tvSelectDate.text = "点击选择日期"
            } else {
                tvSelectDate.text = selectedDate
            }

            switchPinned.isChecked = intent.getBooleanExtra("TASK_PINNED", false)
            btnSave.text = "更新"
        }
        //保存或更新
        btnSave.setOnClickListener(object : View.OnClickListener {
            override fun onClick(v: View?) {
                val title = etTitle.text.toString().trim()
                val desc = etDesc.text.toString().trim()
                val category = spinnerCategory.selectedItem.toString()
                val isPinned = switchPinned.isChecked

                var deadline = selectedDate
                if (deadline.isEmpty()) {
                    deadline = "无期限"
                }

                if (title.isEmpty()) {
                    Toast.makeText(activity, "标题不能为空", Toast.LENGTH_SHORT).show()
                    return
                }
                // 根据 editTaskId 决定往数据库“新增”还是“更新”
                var isSuccess = false
                if (editTaskId == -1) {
                    isSuccess = dbHelper.insertTask(title, desc, category, deadline, isPinned)
                } else {
                    isSuccess = dbHelper.updateTask(editTaskId, title, desc, category, deadline, isPinned)
                }

                if (isSuccess) {
                    Toast.makeText(activity, "保存成功", Toast.LENGTH_SHORT).show()
                    finish()
                    if (deadline != "无期限" && deadline.isNotEmpty()) {
                        setAlarm(deadline, title)
                    }
                } else {
                    Toast.makeText(activity, "操作失败", Toast.LENGTH_SHORT).show()
                }
            }
        })

        // 设置截止日当天 23:59 的闹钟提醒
    } private fun setAlarm(deadlineDate: String, taskTitle: String) {
        try {

            val sdf = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.CHINA)

            val dateString = "$deadlineDate 23:59"
            val date = sdf.parse(dateString)

            if (date != null) {
                val triggerTime = date.time


                if (triggerTime <= System.currentTimeMillis()) {
                    return
                }

                //系统钟服务
                val alarmManager = getSystemService(ALARM_SERVICE) as android.app.AlarmManager


                val intent = android.content.Intent(this, ReminderReceiver::class.java)
                intent.putExtra("TASK_TITLE", taskTitle)


                val pendingIntent = android.app.PendingIntent.getBroadcast(
                    this,
                    taskTitle.hashCode(),
                    intent,
                    android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
                )

                // Android 12+ 检查是否有“精确闹钟”权限
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {

                    if (alarmManager.canScheduleExactAlarms()) {
                        alarmManager.setExactAndAllowWhileIdle(android.app.AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
                    } else {
                        // 没有精确闹钟权限，退化为不精确闹钟
                        alarmManager.set(android.app.AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
                    }
                } else {
                    alarmManager.setExactAndAllowWhileIdle(android.app.AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}