package com.example.timemanage

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.timemanage.R
import com.example.timemanage.DatabaseHelper
import com.google.android.material.textfield.TextInputEditText

class RegisterActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)
        supportActionBar?.hide()
        //找到控制件
        val tvBackToLogin = findViewById<TextView>(R.id.tvBackToLogin)
        val btnRegister = findViewById<Button>(R.id.btnRegister)
        val etRegUsername = findViewById<TextInputEditText>(R.id.etRegUsername)
        val etRegPassword = findViewById<TextInputEditText>(R.id.etRegPassword)
        val etRegPwd2 = findViewById<TextInputEditText>(R.id.etRegPwd2)

        //返回登录
        tvBackToLogin.setOnClickListener {
            finish()
        }


        btnRegister.setOnClickListener {

            val username = etRegUsername.text.toString().trim()
            val pwd = etRegPassword.text.toString().trim()
            val pwd2 = etRegPwd2.text.toString().trim()


            if (username.isEmpty()) {
                Toast.makeText(this, "请输入账户", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if(pwd.isEmpty()){
                Toast.makeText(this, "请输入密码", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if(pwd2.isEmpty()){
                Toast.makeText(this, "请再次输入密码", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (pwd != pwd2) {
                Toast.makeText(this, "两次密码不一致", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val dbHelper = DatabaseHelper(this)

            val isSuccess = dbHelper.insertUser(username,pwd)
            if (isSuccess) {
                Toast.makeText(this, "注册成功", Toast.LENGTH_SHORT).show()
            //返回值
                val intent = Intent().apply {
                    putExtra("registered_username", username)
                }
                setResult(RESULT_OK, intent)
                finish()
            } else {

                Toast.makeText(this, "用户名已存在，请换一个", Toast.LENGTH_SHORT).show()
            }
        }
    }
}