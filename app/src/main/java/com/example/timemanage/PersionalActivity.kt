package com.example.timemanage

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.ActivityResult
import androidx.activity.result.ActivityResultCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

class PersionalActivity : AppCompatActivity() {

    // 定义常量，避免拼写错误
    private val PREFS_NAME = "UserPrefs"
    private val KEY_AVATAR_URI = "USER_AVATAR_URI"

    private lateinit var ivAvatar: ImageView
    private lateinit var tvUsernameDisplay: TextView



    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent(),
        object : ActivityResultCallback<Uri?> {
            override fun onActivityResult(uri: Uri?) {

                if (uri != null) {
                    handlePickedImage(uri)
                }
            }
        }
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_persional)


        ivAvatar = findViewById(R.id.ivAvatar)
        tvUsernameDisplay = findViewById(R.id.tvUsernameDisplay)



        val intent = getIntent()
        val username = intent.getStringExtra("USER_NAME")
        if (username != null && username.isNotEmpty()) {
            tvUsernameDisplay.setText("账户：$username")
        } else {
            tvUsernameDisplay.setText("未登录")
        }

        loadAvatarFromPrefs()

        ivAvatar.setOnClickListener(object : View.OnClickListener {
            override fun onClick(v: View?) {

                pickImageLauncher.launch("image/*")
            }
        })

        val btnLogout = findViewById<TextView>(R.id.btnLogout) // 假设你的按钮 id 叫 btn_logout

        btnLogout.setOnClickListener {
            // 【核心修复】清除自动登录状态！
            val sp = getSharedPreferences("登录情况", Context.MODE_PRIVATE)
            sp.edit().putBoolean("isLogin", false).apply()

            // 跳回登录页，并清空任务栈
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }


    private fun handlePickedImage(uri: Uri) {

        ivAvatar.setImageURI(uri)

        try {

            val takeFlags = Intent.FLAG_GRANT_READ_URI_PERMISSION
            getContentResolver().takePersistableUriPermission(uri, takeFlags)
        } catch (e: SecurityException) {

            e.printStackTrace()
        }

        val sharedPref = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val editor = sharedPref.edit()
        editor.putString(KEY_AVATAR_URI, uri.toString())
        editor.commit()

        Toast.makeText(this, "头像修改成功", Toast.LENGTH_SHORT).show()
    }


    private fun loadAvatarFromPrefs() {
        val sharedPref = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedUriString = sharedPref.getString(KEY_AVATAR_URI, null)

        if (savedUriString != null && savedUriString.isNotEmpty()) {
            val uri = Uri.parse(savedUriString)
            ivAvatar.setImageURI(uri)
        }
    }
}