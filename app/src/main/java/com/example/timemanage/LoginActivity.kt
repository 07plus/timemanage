package com.example.timemanage_demo

import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.example.timemanage.R
import android.widget.Button
import android.widget.CheckBox
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.timemanage.MainActivity
import com.google.android.material.textfield.TextInputEditText

class LoginActivity : AppCompatActivity() {

    // 接收注册页传回来的数据
    private val registerLauncher = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val returnedUsername = result.data?.getStringExtra("registered_username") ?: ""
            if (returnedUsername.isNotEmpty()) {
                findViewById<TextInputEditText>(R.id.etUsername).setText(returnedUsername)
                findViewById<TextInputEditText>(R.id.Password).requestFocus()
                Toast.makeText(this, "注册成功，请登录", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)
        supportActionBar?.hide()

        val tvGoRegister = findViewById<TextView>(R.id.tvGoRegister)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val etUsername = findViewById<TextInputEditText>(R.id.etUsername)
        val etPassword = findViewById<TextInputEditText>(R.id.Password)
        val cbRemember = findViewById<CheckBox>(R.id.cbRemember)

        // 检查自动登录状态
        val sp = getSharedPreferences("登录情况", Context.MODE_PRIVATE)
        val isLogin = sp.getBoolean("isLogin", false)

        if (isLogin) {
            // 如果已经登录过，直接进主页。
            // 注意：为了不让首页崩溃，这里必须传一个 USER_NAME 过去（如果获取不到就传默认值）
            val savedUsername = sp.getString("last_username", "同学") ?: "同学"
            val intent = Intent(this, MainActivity::class.java)
            intent.putExtra("USER_NAME", savedUsername)
            startActivity(intent)
            finish()
            return
        }

        // 跳转去注册页
        tvGoRegister.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            registerLauncher.launch(intent)
        }

        val dbHelper = DatabaseHelper(this)

        // 登录按钮点击事件
        btnLogin.setOnClickListener {
            val username = etUsername.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "请输入账号和密码", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val isMatch = dbHelper.checkLogin(username, password)

            if (isMatch) {
                Toast.makeText(this, "登录成功", Toast.LENGTH_SHORT).show()

                // 保存自动登录状态和上次登录的用户名
                sp.edit().putBoolean("isLogin", true).apply()
                sp.edit().putString("last_username", username).apply()

                // 如果勾选了记住账号，保存到 SharedPreferences
                saveAccountToSp(username, password, cbRemember.isChecked)

                // 跳转主页并传值
                val intent = Intent(this, MainActivity::class.java)
                intent.putExtra("USER_NAME", username)
                startActivity(intent)
                finish()
            } else {
                Toast.makeText(this, "账号或密码错误", Toast.LENGTH_SHORT).show()
            }
        }
    } // onCreate 结束

    // 保存账号密码的方法
    fun saveAccountToSp(username: String, password: String, isRemember: Boolean) {
        if (!isRemember) return
        val sp = getSharedPreferences("login_prefs", MODE_PRIVATE)
        val editor = sp.edit()
        val accountInfo = "$username:$password"
        val accountSet = sp.getStringSet("saved_accounts", mutableSetOf())?.toMutableSet() ?: mutableSetOf()
        accountSet.add(accountInfo)
        editor.putStringSet("saved_accounts", accountSet)
        editor.apply()
    }
}
