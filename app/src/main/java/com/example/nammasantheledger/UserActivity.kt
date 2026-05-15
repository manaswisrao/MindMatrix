package com.example.nammasantheledger

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

class UserActivity : AppCompatActivity() {

    private lateinit var imgProfile: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_user)

        val btnLogout =
            findViewById<Button>(R.id.btnLogout)

        val btnChooseImage =
            findViewById<Button>(R.id.btnChooseImage)

        val tvUserEmail =
            findViewById<TextView>(R.id.tvUserEmail)

        imgProfile =
            findViewById(R.id.imgProfile)

        val bottomNavigation =
            findViewById<BottomNavigationView>(
                R.id.bottomNavigation
            )

        bottomNavigation.selectedItemId =
            R.id.nav_user

        val sharedPreferences =
            getSharedPreferences(
                "UserData",
                MODE_PRIVATE
            )

        val email =
            sharedPreferences.getString(
                "email",
                "No Email"
            )

        tvUserEmail.text =
            "Logged in as:\n$email"

        val profilePreferences =
            getSharedPreferences(
                "ProfileData",
                MODE_PRIVATE
            )

        val savedImage =
            profilePreferences.getString(
                "imageUri",
                null
            )

        if (savedImage != null) {

            try {

                val uri =
                    Uri.parse(savedImage)

                contentResolver.openInputStream(uri)

                imgProfile.setImageURI(uri)

            } catch (e: Exception) {

                profilePreferences.edit()
                    .remove("imageUri")
                    .apply()

                imgProfile.setImageResource(
                    android.R.drawable.sym_def_app_icon
                )
            }
        }

        btnChooseImage.setOnClickListener {

            val intent =
                Intent(Intent.ACTION_OPEN_DOCUMENT)

            intent.addCategory(
                Intent.CATEGORY_OPENABLE
            )

            intent.type = "image/*"

            startActivityForResult(
                intent,
                100
            )
        }

        btnLogout.setOnClickListener {

            val loginPreferences =
                getSharedPreferences(
                    "LoginSession",
                    MODE_PRIVATE
                )

            loginPreferences.edit()
                .putBoolean(
                    "isLoggedIn",
                    false
                )
                .apply()

            startActivity(
                Intent(
                    this,
                    LoginActivity::class.java
                )
            )

            finish()
        }

        bottomNavigation.setOnItemSelectedListener {

            when(it.itemId) {

                R.id.nav_home -> {

                    startActivity(
                        Intent(
                            this,
                            MainActivity::class.java
                        )
                    )

                    true
                }

                R.id.nav_reports -> {

                    startActivity(
                        Intent(
                            this,
                            ReportsActivity::class.java
                        )
                    )

                    true
                }

                R.id.nav_user -> true

                else -> false
            }
        }
    }

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {

        super.onActivityResult(
            requestCode,
            resultCode,
            data
        )

        if (requestCode == 100 &&
            resultCode == RESULT_OK &&
            data != null
        ) {

            val imageUri =
                data.data

            try {

                contentResolver.takePersistableUriPermission(
                    imageUri!!,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )

            } catch (e: Exception) {

                e.printStackTrace()
            }

            imgProfile.setImageURI(imageUri)

            val sharedPreferences =
                getSharedPreferences(
                    "ProfileData",
                    MODE_PRIVATE
                )

            sharedPreferences.edit()
                .putString(
                    "imageUri",
                    imageUri.toString()
                )
                .apply()
        }
    }
}