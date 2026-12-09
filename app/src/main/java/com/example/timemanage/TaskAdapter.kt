package com.example.timemanage

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.timemanage.R
import com.example.timemanage_demo.Task

class `TaskAdapter.kt`(
    private val taskList: List<Task>,
    private val onCheckChanged: (Task, Boolean) -> Unit,
    private val onEditClick: (Task) -> Unit,
    private val onDeleteClick: (Task) -> Unit
) : RecyclerView.Adapter<`TaskAdapter.kt`.TaskViewHolder>() {

    class TaskViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cbTask: CheckBox = itemView.findViewById(R.id.cb_task)
        val tvTitle: TextView = itemView.findViewById(R.id.tv_item_title)
        val tvDesc: TextView = itemView.findViewById(R.id.tv_item_desc)
        val tvInfo: TextView = itemView.findViewById(R.id.tv_item_info)
        val btnEdit: TextView = itemView.findViewById(R.id.tv_btn_edit)
        val btnDelete: TextView = itemView.findViewById(R.id.tv_btn_delete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_task, parent, false)
        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = taskList.get(position)

        // 标题拼接
        var displayTitle = task.title
        if (task.isPinned) {
            displayTitle = "📌 [置顶] " + task.title
        }
        holder.tvTitle.text = displayTitle
        holder.tvDesc.text = task.desc
        holder.tvInfo.text = task.category + " | " + task.deadline

        // 关键：防止列表复用时状态错乱
        holder.cbTask.setOnCheckedChangeListener(null)
        holder.cbTask.setChecked(task.isCompleted)

        // 勾选点击事件
        holder.cbTask.setOnClickListener { view ->
            val isChecked = holder.cbTask.isChecked
            onCheckChanged(task, isChecked)
        }

        holder.btnEdit.setOnClickListener { onEditClick(task) }
        holder.btnDelete.setOnClickListener { onDeleteClick(task) }
    }

    override fun getItemCount(): Int {
        return taskList.size
    }
}