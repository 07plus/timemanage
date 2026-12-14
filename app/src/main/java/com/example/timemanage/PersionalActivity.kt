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

        val intent = getIntent()
        val username = intent.getStringExtra("USER_NAME")
        if (username != null && username.isEmpty() == false) {
            tvUsernameDisplay.setText("账户：$username")
        } else {
            tvUsernameDisplay.setText("未登录")
        }

        loadAvatarFromPrefs()

        ivAvatar.setOnClickListener(object : View.OnClickListener {
            override fun onClick(v: View?) {
                // OpenDocument 需要传入 MIME 类型数组
                pickImageLauncher.launch(arrayOf("image/*"))
            }
        })

        val btnLogout = findViewById<TextView>(R.id.btnLogout)

        btnLogout.setOnClickListener(object : View.OnClickListener {
            override fun onClick(v: View?) {
                val sp = getSharedPreferences("登录情况", Context.MODE_PRIVATE)
                val editor = sp.edit()
                editor.putBoolean("isLogin", false)
                editor.apply()

                val loginIntent = Intent(this@PersionalActivity, LoginActivity::class.java)
                loginIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(loginIntent)
                finish()
            }
        })
    }

    private fun handlePickedImage(uri: Uri) {
        ivAvatar.setImageURI(uri)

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