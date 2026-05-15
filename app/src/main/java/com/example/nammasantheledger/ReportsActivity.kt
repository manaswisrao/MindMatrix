package com.example.nammasantheledger

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

class ReportsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_reports)

        val tvReport =
            findViewById<TextView>(R.id.tvReport)

        val bottomNavigation =
            findViewById<BottomNavigationView>(
                R.id.bottomNavigation
            )

        bottomNavigation.selectedItemId =
            R.id.nav_reports

        val sharedPreferences =
            getSharedPreferences(
                "LedgerData",
                Context.MODE_PRIVATE
            )

        val data =
            sharedPreferences.getString(
                "transactions",
                ""
            ) ?: ""

        val total =
            sharedPreferences.getInt(
                "totalAmount",
                0
            )

        val creditCount =
            data.lines().count {
                it.contains("CREDIT")
            }

        val paymentCount =
            data.lines().count {
                it.contains("PAID")
            }

        tvReport.text =
            "Total Outstanding: ₹$total\n\n" +
                    "Credits Entries: $creditCount\n\n" +
                    "Payment Entries: $paymentCount"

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

                R.id.nav_reports -> true

                R.id.nav_user -> {

                    startActivity(
                        Intent(
                            this,
                            UserActivity::class.java
                        )
                    )

                    true
                }

                else -> false
            }
        }
    }
}