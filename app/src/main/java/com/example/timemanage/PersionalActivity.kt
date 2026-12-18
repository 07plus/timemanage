package com.example.timemanage

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.ActivityResultCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

class PersionalActivity : AppCompatActivity() {

    private val PREFS_NAME = "UserPrefs"
    private val KEY_AVATAR_URI = "USER_AVATAR_URI"

    private lateinit var ivAvatar: ImageView
    private lateinit var tvUsernameDisplay: TextView

    // 选头像启动器
    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument(),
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
        // 显示用户名
        val intent = getIntent()
        val username = intent.getStringExtra("USER_NAME")
        if (username != null && username.isEmpty() == false) {
            tvUsernameDisplay.setText("账户：$username")
        } else {
            tvUsernameDisplay.setText("未登录")
        }

        // 加载上次保存的头像
        loadAvatarFromPrefs()

        ivAvatar.setOnClickListener(object : View.OnClickListener {
            override fun onClick(v: View?) {
                // OpenDocument 需要传入 MIME 类型数组
                pickImageLauncher.launch(arrayOf("image/*"))
            }
        })

        val btnLogout = findViewById<TextView>(R.id.btnLogout)
        //退出登录
        btnLogout.setOnClickListener(object : View.OnClickListener {
            override fun onClick(v: View?) {
                // 把登录标记改回 false
                val sp = getSharedPreferences("登录情况", Context.MODE_PRIVATE)
                val editor = sp.edit()
                editor.putBoolean("isLogin", false)
                editor.apply()

                // 清空页面栈，回到登录页
                val loginIntent = Intent(this@PersionalActivity, LoginActivity::class.java)
                loginIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(loginIntent)
                finish()
            }
        })
    }

    private fun handlePickedImage(uri: Uri) {
        ivAvatar.setImageURI(uri) // 显示图片
        // 申请长期读取权限
        try {
            getContentResolver().takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (e: SecurityException) {
            e.printStackTrace()
        }

        val sharedPref = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val editor = sharedPref.edit()
        editor.putString(KEY_AVATAR_URI, uri.toString())
        editor.apply()

        Toast.makeText(this, "头像修改成功", Toast.LENGTH_SHORT).show()
    }

    // 进入个人中心时读取上次保存的头像并显示
    private fun loadAvatarFromPrefs() {
        val sharedPref = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedUriString = sharedPref.getString(KEY_AVATAR_URI, null)

        if (savedUriString != null && savedUriString.isEmpty() == false) {
            try {
                val uri = Uri.parse(savedUriString)
                ivAvatar.setImageURI(uri)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}