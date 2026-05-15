package com.example.nammasantheledger

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale

class AddTransactionActivity : AppCompatActivity() {

    private lateinit var etCustomer: EditText
    private lateinit var etAmount: EditText

    private lateinit var btnSave: Button

    private lateinit var btnVoice: ImageButton

    private lateinit var tvTitle: TextView

    private var type = "CREDIT"

    private val speechLauncher =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->

            if (result.resultCode == RESULT_OK &&
                result.data != null
            ) {

                val spokenText =
                    result.data?.getStringArrayListExtra(
                        RecognizerIntent.EXTRA_RESULTS
                    )

                etCustomer.setText(
                    spokenText?.get(0) ?: ""
                )
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_add_transaction)

        etCustomer =
            findViewById(R.id.etCustomer)

        etAmount =
            findViewById(R.id.etAmount)

        btnSave =
            findViewById(R.id.btnSave)

        btnVoice =
            findViewById(R.id.btnVoice)

        tvTitle =
            findViewById(R.id.tvTitle)

        type =
            intent.getStringExtra("TYPE")
                ?: "CREDIT"

        tvTitle.text =
            "Add $type"

        btnVoice.setOnClickListener {

            startVoiceInput()
        }

        btnSave.setOnClickListener {

            saveTransaction()
        }
    }

    private fun startVoiceInput() {

        val intent =
            Intent(
                RecognizerIntent.ACTION_RECOGNIZE_SPEECH
            )

        intent.putExtra(
            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
        )

        intent.putExtra(
            RecognizerIntent.EXTRA_LANGUAGE,
            Locale.getDefault()
        )

        intent.putExtra(
            RecognizerIntent.EXTRA_PROMPT,
            "Speak customer name..."
        )

        speechLauncher.launch(intent)
    }

    private fun saveTransaction() {

        val customer =
            etCustomer.text.toString()

        val amountText =
            etAmount.text.toString()

        if (customer.isEmpty() ||
            amountText.isEmpty()
        ) {

            Toast.makeText(
                this,
                "Enter all details",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        val amount =
            amountText.toInt()

        val sharedPreferences =
            getSharedPreferences(
                "LedgerData",
                Context.MODE_PRIVATE
            )

        val oldData =
            sharedPreferences.getString(
                "transactions",
                ""
            )

        val oldTotal =
            sharedPreferences.getInt(
                "totalAmount",
                0
            )

        val newTotal =
            if (type == "CREDIT") {

                oldTotal + amount

            } else {

                oldTotal - amount
            }

        val newEntry =
            "$customer - ₹$amount - $type"

        val updatedData =
            "$newEntry\n$oldData"

        sharedPreferences.edit()
            .putString(
                "transactions",
                updatedData
            )
            .putInt(
                "totalAmount",
                newTotal
            )
            .apply()

        Toast.makeText(
            this,
            "$type Added",
            Toast.LENGTH_SHORT
        ).show()

        finish()
    }
}