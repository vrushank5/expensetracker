package com.example.expensetracker

import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.expensetracker.data.User
import com.example.expensetracker.database.DatabaseUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class Register : AppCompatActivity() {


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_register)


        val btnSignUp = findViewById<TextView>(R.id.btn_signup)
        val edtEmail = findViewById<EditText>(R.id.edt_email)
        val edtPassword = findViewById<EditText>(R.id.edt_password)
        val edtMobile = findViewById<EditText>(R.id.edt_mobile)

        val go_login_screen= findViewById<TextView>(R.id.go_login_screen)
        go_login_screen.setOnClickListener{
            val intent= Intent(this,LoginActivity::class.java)
            startActivity(intent)
            finish()
        }


        btnSignUp.setOnClickListener {

            val username = edtEmail.text.toString()
            val password = edtPassword.text.toString()
            val mobile = edtMobile.text.toString()

            if(username.isEmpty() || password.isEmpty() || mobile.isEmpty())
            {
                Toast.makeText(this, "Please fill out all fields", Toast.LENGTH_SHORT).show()
            }
            else if(mobile.length!=10)
            {
                Toast.makeText(this, "Please enter a valid mobile number", Toast.LENGTH_SHORT).show()
            }
            else
            {
                CoroutineScope(Dispatchers.IO).launch {
                    var user = User(username = username, password = password, mobile = mobile)
                    val databaseUtils = DatabaseUtils()
                    var response = databaseUtils.insertUserAsync(this@Register, user)
                    //val response = database.userDao().registerUser(user)
                    withContext(Dispatchers.Main) {

                        Toast.makeText(
                            this@Register,
                            "User  Register Successful",
                            Toast.LENGTH_SHORT
                        ).show()

                        finish()

                    }
                }
            }
        }

    }
    }
