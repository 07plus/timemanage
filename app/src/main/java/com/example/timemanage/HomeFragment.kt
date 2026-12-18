package com.example.timemanage

import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.timemanage.databinding.FragmentHomeBinding
import com.example.timemanage.DatabaseHelper
import com.example.timemanage.TaskAdapter
import java.text.SimpleDateFormat
import java.util.*
import kotlin.jvm.java

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var dbHelper: DatabaseHelper

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        dbHelper = DatabaseHelper(requireContext())

        //判断时间，并显示正确的文字
        val username = arguments?.getString("USER_NAME") ?: "同学"
        val now = Date()
        val calendar = Calendar.getInstance()
        calendar.setTime(now)
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        var greetingPrefix = "晚上好"
        if (hour < 12) {
            greetingPrefix = "上午好"
        } else if (hour < 18) {
            greetingPrefix = "下午好"
        }
        binding.tvGreeting.text = "${username},${greetingPrefix}"

        val dateFormat = SimpleDateFormat("MM月dd日", Locale.CHINA)
        binding.tvDate.text = dateFormat.format(now)

        //点击头像进入个人信息界面
        binding.ivAvatar.setOnClickListener {
            val intent = Intent(requireContext(), PersionalActivity::class.java)
            intent.putExtra("USER_NAME", username)
            startActivity(intent)
        }

        //添加待办
        binding.btnAddTask.setOnClickListener {
            val intent = Intent(requireContext(), AddTaskActivity::class.java)
            startActivity(intent)
        }
    }
        //刷新头像和新添待办
    override fun onResume() {
        super.onResume()
        loadAvatar()
        loadTaskList()
    }

    //读取更换的头像，并显示在主页Home Fragment
    private fun loadAvatar() {
        val ivAvatar = view?.findViewById<ImageView>(R.id.iv_avatar) ?: return

        val uriString = requireContext()
            .getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
            .getString("USER_AVATAR_URI", null)


        try {
            ivAvatar.setImageURI(Uri.parse(uriString))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // 查数据库，刷新待办列表和三个统计数字
    private fun loadTaskList() {
        val taskList = dbHelper.getAllTasks()


        val adapter = TaskAdapter(
            taskList,
            onCheckChanged = { task, isChecked ->
                dbHelper.updateTaskStatus(task.id, isChecked)
                loadTaskList()
            },
            // 点编辑：带任务信息跳到 AddTaskActivity
            onEditClick = { task ->
                val intent = Intent(requireContext(), AddTaskActivity::class.java)
                intent.putExtra("TASK_ID", task.id)
                intent.putExtra("TASK_TITLE", task.title)
                intent.putExtra("TASK_DESC", task.desc)
                intent.putExtra("TASK_CATEGORY", task.category)
                intent.putExtra("TASK_DEADLINE", task.deadline)
                intent.putExtra("TASK_PINNED", task.isPinned)
                startActivity(intent)
            },
            // 点删除：弹确认框，确认后删除并刷新
            onDeleteClick = { task ->
                val builder = AlertDialog.Builder(requireContext())
                builder.setTitle("删除待办")
                builder.setMessage("确定要删除【" + task.title + "】吗？")


                builder.setPositiveButton("确定", DialogInterface.OnClickListener { dialog, which ->
                    val success = dbHelper.deleteTask(task.id)
                    if (success) {
                        Toast.makeText(requireContext(), "删除成功", Toast.LENGTH_SHORT).show()
                        loadTaskList()
                    }
                })

                builder.setNegativeButton("取消", null)
                val dialog = builder.create()
                dialog.show()
            }
        )

        binding.rvTodoList.layoutManager = LinearLayoutManager(requireContext())
        binding.rvTodoList.adapter = adapter

        //实时更新专注时间和项目数量
        val todayCount = dbHelper.getTodayTaskCount()
        binding.tvTodayCount.text = "${todayCount}项"

        val upcomingCount = dbHelper.getUpcomingDDLCount()
        binding.tvDdlCount.text = "${upcomingCount}项"

        val focusMInutes=dbHelper.getTodayFocusMinutes()
        binding.tvFocusTime.text="${focusMInutes}分钟"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onHiddenChanged(hidden: Boolean) {
        super.onHiddenChanged(hidden)
        if (!hidden) {
            loadAvatar()
            loadTaskList()
        }
    }
}