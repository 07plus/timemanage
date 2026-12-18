package com.example.timemanage

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.timemanage.R
import com.example.timemanage.Task

class TaskAdapter(
    private val taskList: List<Task>,
    private val onCheckChanged: (Task, Boolean) -> Unit,
    private val onEditClick: (Task) -> Unit,
    private val onDeleteClick: (Task) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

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

         // 置顶任务在标题前加标记
        var displayTitle = task.title
        if (task.isPinned) {
            displayTitle = " [置顶] " + task.title
        }
        holder.tvTitle.text = displayTitle
        holder.tvDesc.text = task.desc
        holder.tvInfo.text = task.category + " | " + task.deadline


        holder.cbTask.setOnCheckedChangeListener(null)
        holder.cbTask.setChecked(task.isCompleted)

        // 用户点击勾选，把状态交给首页回调
        holder.cbTask.setOnClickListener { view ->
            val isChecked = holder.cbTask.isChecked
            onCheckChanged(task, isChecked)
        }

        // 编辑、删除按钮
        holder.btnEdit.setOnClickListener { onEditClick(task) }
        holder.btnDelete.setOnClickListener { onDeleteClick(task) }
    }

    override fun getItemCount(): Int {
        return taskList.size
    }
}