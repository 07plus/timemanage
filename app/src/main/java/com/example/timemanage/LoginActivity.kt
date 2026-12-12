package com.example.timemanage

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.ActivityResult
import androidx.activity.result.ActivityResultCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText

class LoginActivity : AppCompatActivity() {

    private val registerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
        object : ActivityResultCallback<ActivityResult> {
            override fun onActivityResult(result: ActivityResult) {
                if (result.resultCode != RESULT_OK) {
                    return
                }
                val data: Intent? = result.data
                if (data == null) {
                    return
                }
                val returnedUsername: String? = data.getStringExtra("registered_username")
                if (returnedUsername == null || returnedUsername.isEmpty()) {
                    return
                }

                val editUsername = findViewById<TextInputEditText>(R.id.etUsername)
                editUsername.setText(returnedUsername)

                val editPassword = findViewById<TextInputEditText>(R.id.Password)
                editPassword.requestFocus()

                Toast.makeText(this@LoginActivity, "注册成功，请登录", Toast.LENGTH_SHORT).show()
            }
        }
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val actionBar = getSupportActionBar()
        if (actionBar != null) {
            actionBar.hide()
        }

        val tvGoRegister = findViewById<TextView>(R.id.tvGoRegister)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val etUsername = findViewById<TextInputEditText>(R.id.etUsername)
        val etPassword = findViewById<TextInputEditText>(R.id.Password)
        val cbRemember = findViewById<CheckBox>(R.id.cbRemember)

        val sp = getSharedPreferences("登录情况", Context.MODE_PRIVATE)
        val isLogin = sp.getBoolean("isLogin", false)

        if (isLogin) {
            var savedUsername: String? = sp.getString("last_username", "同学")
            if (savedUsername == null || savedUsername.length == 0) {
                savedUsername = "同学"
            }
            val intent = Intent(this, MainActivity::class.java)
            intent.putExtra("USER_NAME", savedUsername)
            startActivity(intent)
            finish()
            return
        }

        tvGoRegister.setOnClickListener(object : View.OnClickListener {
            override fun onClick(v: View?) {
                val intent = Intent(this@LoginActivity, RegisterActivity::class.java)
                registerLauncher.launch(intent)
            }
        })

        val dbHelper = DatabaseHelper(this)

        btnLogin.setOnClickListener(object : View.OnClickListener {
            override fun onClick(v: View?) {
                val username = etUsername.getText().toString().trim()
                val password = etPassword.getText().toString().trim()

                if (username.length == 0 || password.length == 0) {
                    Toast.makeText(this@LoginActivity, "请输入账号和密码", Toast.LENGTH_SHORT).show()
                    return
                }

                val isMatch = dbHelper.checkLogin(username, password)
                if (!isMatch) {
                    Toast.makeText(this@LoginActivity, "账号或密码错误", Toast.LENGTH_SHORT).show()
                    return
                }

                Toast.makeText(this@LoginActivity, "登录成功", Toast.LENGTH_SHORT).show()

                val editor = sp.edit()
                editor.putBoolean("isLogin", true)
                editor.putString("last_username", username)
                editor.apply()

                saveAccountToSp(username, password, cbRemember.isChecked)

                val intent = Intent(this@LoginActivity, MainActivity::class.java)
                intent.putExtra("USER_NAME", username)
                startActivity(intent)
                finish()
            }
        })
    }

    private fun saveAccountToSp(username: String, password: String, isRemember: Boolean) {
        if (!isRemember) {
            return
        }

        val sp = getSharedPreferences("login_prefs", MODE_PRIVATE)
        val oldSet: MutableSet<String>? = sp.getStringSet("saved_accounts", null)
        val accountSet = HashSet<String>()
        if (oldSet != null) {
            accountSet.addAll(oldSet)
        }

        val builder = StringBuilder()
        builder.append(username)
        builder.append(":")
        builder.append(password)
        accountSet.add(builder.toString())

        val editor = sp.edit()
        editor.putStringSet("saved_accounts", accountSet)
        editor.apply()
    }
}
