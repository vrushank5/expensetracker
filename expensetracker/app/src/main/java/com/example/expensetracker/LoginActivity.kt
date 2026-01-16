package com.example.expensetracker

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.preference.PreferenceManager
import android.widget.CheckBox
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.expensetracker.database.DatabaseUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LoginActivity : AppCompatActivity() {

    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main2)

        sharedPreferences = PreferenceManager.getDefaultSharedPreferences(this)

        var isRemembered =  sharedPreferences.getBoolean("rememberMe", false)

        val btnLogin = findViewById<TextView>(R.id.button)
        val btnSignUp = findViewById<TextView>(R.id.go_signup_screen)
        val edtEmail = findViewById<EditText>(R.id.edt_email)
        val edtPassword = findViewById<EditText>(R.id.edtPassword)
        val rememberMe = findViewById<CheckBox>(R.id.chk_remember)

        rememberMe.setChecked(isRemembered)

        if(isRemembered)
        {
            var email =  sharedPreferences.getString("rememberedEmail", "")
            var password =  sharedPreferences.getString("rememberedPassword", "")
            edtEmail.setText(email)
            edtPassword.setText(password)
        }

        btnSignUp.setOnClickListener {
            val intent = Intent(this, Register::class.java)
            startActivity(intent)
        }


        btnLogin.setOnClickListener {

            val username = edtEmail.text.toString()
            val password = edtPassword.text.toString()

            if (username.isNotEmpty() && password.isNotEmpty()) {
                CoroutineScope(Dispatchers.IO).launch {
                    val databaseUtils = DatabaseUtils()
                    var user = databaseUtils.getUserByUsernameAndPassword(this@LoginActivity,username, password)
                    //val user = database.userDao().loginUser(username, password)
                    withContext(Dispatchers.Main) {
                        if (user!=null) {
                            Toast.makeText(
                                this@LoginActivity,
                                "Login Successful",
                                Toast.LENGTH_SHORT
                            ).show()

                            val editor = sharedPreferences.edit()
                            editor.putBoolean("isLoggedIn", true)
                            editor.putString("email", username)
                            editor.putInt("userId", user.id)
                            editor.putBoolean("rememberMe", rememberMe.isChecked)
                            if (rememberMe.isChecked) {
                                editor.putString("rememberedEmail", username)
                                editor.putString("rememberedPassword", password)
                            }
                            else
                            {
                                editor.putString("rememberedEmail", "")
                                editor.putString("rememberedPassword", "")
                            }
                            editor.apply()

                            val intent = Intent(this@LoginActivity, MainActivity::class.java)
                            startActivity(intent)
                            finish()

                        } else {
                            Toast.makeText(
                                this@LoginActivity,
                                "Invalid Credentials",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            } else {
                Toast.makeText(this, "Please fill out all fields", Toast.LENGTH_SHORT).show()
            }
        }

    }
}

