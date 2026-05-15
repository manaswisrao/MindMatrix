package com.example.nammasantheledger

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val sharedPreferences =
            getSharedPreferences(
                "LoginSession",
                MODE_PRIVATE
            )

        val isLoggedIn =
            sharedPreferences.getBoolean(
                "isLoggedIn",
                false
            )

        if (isLoggedIn) {

            startActivity(
                Intent(
                    this,
                    MainActivity::class.java
                )
            )

            finish()
        }

        setContentView(R.layout.activity_login)

        val etEmail =
            findViewById<EditText>(R.id.etEmail)

        val etPassword =
            findViewById<EditText>(R.id.etPassword)

        val btnLogin =
            findViewById<Button>(R.id.btnLogin)

        val txtRegister =
            findViewById<TextView>(R.id.txtRegister)

        txtRegister.setOnClickListener {

            startActivity(
                Intent(
                    this,
                    RegisterActivity::class.java
                )
            )
        }

        btnLogin.setOnClickListener {

            val email =
                etEmail.text.toString()

            val password =
                etPassword.text.toString()

            val userPreferences =
                getSharedPreferences(
                    "UserData",
                    MODE_PRIVATE
                )

            val savedEmail =
                userPreferences.getString(
                    "email",
                    ""
                )

            val savedPassword =
                userPreferences.getString(
                    "password",
                    ""
                )

            if (email == savedEmail &&
                password == savedPassword
            ) {

                sharedPreferences.edit()
                    .putBoolean(
                        "isLoggedIn",
                        true
                    )
                    .apply()

                Toast.makeText(
                    this,
                    "Login Successful",
                    Toast.LENGTH_SHORT
                ).show()

                startActivity(
                    Intent(
                        this,
                        MainActivity::class.java
                    )
                )

                finish()

            } else {

                Toast.makeText(
                    this,
                    "Invalid Credentials",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}