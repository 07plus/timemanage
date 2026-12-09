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
    fun checkLogin(username: String, password: String): Boolean {
        val db = readableDatabase
        // 直接拼字符串查询
        val sql = "SELECT * FROM users WHERE username = '$username' AND password = '$password'"
        val cursor = db.rawQuery(sql, null)

        val isMatch = cursor.count > 0
        cursor.close()
        return isMatch
    }



}

