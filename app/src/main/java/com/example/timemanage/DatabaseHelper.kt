package com.example.timemanage_demo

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
    val isCompleted: Boolean // 必须加上这个字段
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
    fun insertUser(username: String, password: String): Boolean {
        val db = writableDatabase
        // 直接把账号密码拼进 SQL 语句里
        val sql = "INSERT INTO users (username, password) VALUES ('$username', '$password')"
        try {
            db.execSQL(sql) // 执行插入
            return true     // 没报错就说明成功了
        } catch (e: Exception) {
            return false    // 报错了（比如账号重复了）就说明失败
        }
    }
    fun checkLogin(username: String, password: String): Boolean {
        val db = readableDatabase
        // 直接拼字符串查询
        val sql = "SELECT * FROM users WHERE username = '$username' AND password = '$password'"
        val cursor = db.rawQuery(sql, null) // 第二个参数传 null

        val isMatch = cursor.count > 0 // 查到了数量就大于0，就说明账号密码对
        cursor.close()                // 别忘了关掉
        return isMatch
    }



}

