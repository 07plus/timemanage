package com.example.timemanage

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.text.SimpleDateFormat
import java.util.*

data class Task(
    val id: Int,
    val title: String,
    val desc: String,
    val category: String,
    val deadline: String,
    val isPinned: Boolean,
    val isCompleted: Boolean
)

data class TaskStats(
    val total: Int,
    val completed: Int,
    val pending: Int
)
class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, "TimeManage.db", null, 2) {
    override fun onCreate(db: SQLiteDatabase?) {
        if (db == null) return

        db.execSQL("CREATE TABLE users (id INTEGER PRIMARY KEY AUTOINCREMENT, username TEXT UNIQUE, password TEXT)")
        db.execSQL("CREATE TABLE tasks (id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT, description TEXT, category TEXT, deadline TEXT, isPinned INTEGER, isCompleted INTEGER)")
        db.execSQL("CREATE TABLE focus_records (id INTEGER PRIMARY KEY AUTOINCREMENT, date TEXT, duration_minutes INTEGER, goal TEXT)")
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        if (db == null) return
        db.execSQL("DROP TABLE IF EXISTS users")
        db.execSQL("DROP TABLE IF EXISTS tasks")
        db.execSQL("DROP TABLE IF EXISTS focus_records")
        onCreate(db)
    }

    // 注册：插入 users 表；失败（如用户名重复）返回 false
    fun insertUser(username: String, password: String): Boolean {
        val db = writableDatabase

        val sql = "INSERT INTO users (username, password) VALUES ('$username', '$password')"
        try {
            db.execSQL(sql)
            return true
        } catch (e: Exception) {
            return false
        }
    }

    // 登录校验：查 users 表里账号密码同时匹配的记录
    fun checkLogin(username: String, password: String): Boolean {
        val db = readableDatabase
        val sql = "SELECT * FROM users WHERE username = '$username' AND password = '$password'"
        val cursor = db.rawQuery(sql, null)

        val isMatch = cursor.count > 0
        cursor.close()
        return isMatch
    }

    // 新增待办：默认未完成
    fun insertTask(
        title: String,
        desc: String,
        category: String,
        deadline: String,
        isPinned: Boolean
    ): Boolean {
        val db = writableDatabase
        val values = ContentValues()
        values.put("title", title)
        values.put("description", desc)
        values.put("category", category)
        values.put("deadline", deadline)
        values.put("isPinned", if (isPinned) 1 else 0)
        values.put("isCompleted", 0)
        return db.insert("tasks", null, values) != -1L
    }

    // 修改待办：按 id 更新内容
    fun updateTask(
        id: Int,
        title: String,
        desc: String,
        category: String,
        deadline: String,
        isPinned: Boolean
    ): Boolean {
        val db = writableDatabase
        val values = ContentValues()
        values.put("title", title)
        values.put("description", desc)
        values.put("category", category)
        values.put("deadline", deadline)
        values.put("isPinned", if (isPinned) 1 else 0)
        return db.update("tasks", values, "id=?", arrayOf(id.toString())) > 0
    }

    // 只改完成状态（勾选复选框）
    fun updateTaskStatus(id: Int, isCompleted: Boolean): Boolean {
        val db = writableDatabase
        val values = ContentValues()
        values.put("isCompleted", if (isCompleted) 1 else 0)
        return db.update("tasks", values, "id=?", arrayOf(id.toString())) > 0
    }

    // 查全部待办：置顶优先 → 未完成优先 → 截止日期早的优先
    fun getAllTasks(): List<Task> {
        val taskList = ArrayList<Task>()
        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT * FROM tasks ORDER BY isPinned DESC, isCompleted ASC, deadline ASC",
            null
        )

        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow("id"))
                val title = cursor.getString(cursor.getColumnIndexOrThrow("title"))
                val desc = cursor.getString(cursor.getColumnIndexOrThrow("description"))
                val category = cursor.getString(cursor.getColumnIndexOrThrow("category"))
                val deadline = cursor.getString(cursor.getColumnIndexOrThrow("deadline"))

                val isPinnedInt = cursor.getInt(cursor.getColumnIndexOrThrow("isPinned"))
                val isCompletedInt = cursor.getInt(cursor.getColumnIndexOrThrow("isCompleted"))

                val isPinned = isPinnedInt == 1
                val isCompleted = isCompletedInt == 1

                val task = Task(id, title, desc, category, deadline, isPinned, isCompleted)
                taskList.add(task)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return taskList
    }

    // 删除待办
    fun deleteTask(id: Int): Boolean {
        val db = writableDatabase
        return db.delete("tasks", "id=?", arrayOf(id.toString())) > 0
    }

    // 今日待办数
    fun getTodayTaskCount(): Int {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.CHINA)
        val today = sdf.format(Date())
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT COUNT(*) FROM tasks WHERE deadline = ?", arrayOf(today))
        var count = 0
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0)
        }
        cursor.close()
        return count
    }

    // 即将到来数
    fun getUpcomingDDLCount(): Int {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.CHINA)
        val today = sdf.format(Date())
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT COUNT(*) FROM tasks WHERE deadline > ? AND deadline != '无期限'",
            arrayOf(today)
        )
        var count = 0
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0)
        }
        cursor.close()
        return count
    }

    // 保存专注记录
    fun insertFocusRecord(date: String, durationMinutes: Int, goal: String): Boolean {
        val db = writableDatabase
        val values = ContentValues()
        values.put("date", date)
        values.put("duration_minutes", durationMinutes)
        values.put("goal", goal)
        return db.insert("focus_records", null, values) != -1L
    }

    // 最近 7 天每天专注分钟数
    fun getLast7DaysFocusData(): List<Pair<String, Int>> {
        val result = ArrayList<Pair<String, Int>>()
        val db = readableDatabase
        val displaySdf = SimpleDateFormat("MM-dd", Locale.CHINA)
        val querySdf = SimpleDateFormat("yyyy-MM-dd", Locale.CHINA)

        for (i in 6 downTo 0) {
            val calendar = Calendar.getInstance()
            calendar.add(Calendar.DAY_OF_YEAR, -i)
            val queryDateStr = querySdf.format(calendar.getTime())
            val displayDateStr = displaySdf.format(calendar.getTime())

            val cursor = db.rawQuery(
                "SELECT SUM(duration_minutes) FROM focus_records WHERE date = ?",
                arrayOf(queryDateStr)
            )
            var minutes = 0
            if (cursor.moveToFirst()) {
                minutes = cursor.getInt(0)
            }
            cursor.close()
            result.add(Pair(displayDateStr, minutes))
        }
        return result
    }
    // 待办完成率数据
    fun getTaskCompletionData(): TaskStats {
        val db = readableDatabase
        var total = 0
        var completed = 0

        val cursorTotal = db.rawQuery("SELECT COUNT(*) FROM tasks", null)
        if (cursorTotal.moveToFirst()) total = cursorTotal.getInt(0)
        cursorTotal.close()

        val cursorCompleted = db.rawQuery("SELECT COUNT(*) FROM tasks WHERE isCompleted = 1", null)
        if (cursorCompleted.moveToFirst()) completed = cursorCompleted.getInt(0)
        cursorCompleted.close()

        return TaskStats(total, completed, total - completed)
    }

    // 今日专注分钟
    fun getTodayFocusMinutes(): Int {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.CHINA)
        val today = sdf.format(Date())
        val db = readableDatabase


        val cursor = db.rawQuery(
            "SELECT SUM(duration_minutes) FROM focus_records WHERE date = ?",
            arrayOf(today)
        )

        var total = 0
        if (cursor.moveToFirst()) {
            total = cursor.getInt(0)
        }
        cursor.close()
        return total
    }

    // 全部专注分钟（统计页顶部总时长）
    fun getTotalFocusMinutes(): Int {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT SUM(duration_minutes) FROM focus_records", null)
        var total = 0
        if (cursor.moveToFirst()) {
            total = cursor.getInt(0)
        }
        cursor.close()
        return total
    }

}

