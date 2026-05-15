package com.example.nammasantheledger

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.speech.RecognizerIntent
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.google.android.material.bottomnavigation.BottomNavigationView
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var btnAddCredit: Button
    private lateinit var btnAddPayment: Button
    private lateinit var btnWhatsapp: Button
    private lateinit var btnPdf: Button

    private lateinit var btnVoice: ImageButton

    private lateinit var tvTotal: TextView
    private lateinit var tvCreditCount: TextView
    private lateinit var tvPaymentCount: TextView

    private lateinit var etSearch: EditText

    private lateinit var recyclerTransactions: RecyclerView

    private lateinit var pieChart: PieChart

    private lateinit var bottomNavigation: BottomNavigationView

    private var allData = ""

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

                etSearch.setText(
                    spokenText?.get(0) ?: ""
                )
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_main)

        btnAddCredit =
            findViewById(R.id.btnAddCredit)

        btnAddPayment =
            findViewById(R.id.btnAddPayment)

        btnWhatsapp =
            findViewById(R.id.btnWhatsapp)

        btnPdf =
            findViewById(R.id.btnPdf)

        btnVoice =
            findViewById(R.id.btnVoice)

        tvTotal =
            findViewById(R.id.tvTotal)

        tvCreditCount =
            findViewById(R.id.tvCreditCount)

        tvPaymentCount =
            findViewById(R.id.tvPaymentCount)

        etSearch =
            findViewById(R.id.etSearch)

        recyclerTransactions =
            findViewById(R.id.recyclerTransactions)

        pieChart =
            findViewById(R.id.pieChart)

        bottomNavigation =
            findViewById(R.id.bottomNavigation)

        bottomNavigation.selectedItemId =
            R.id.nav_home

        loadData()

        btnVoice.setOnClickListener {

            startVoiceInput()
        }

        btnAddCredit.setOnClickListener {

            val intent =
                Intent(
                    this,
                    AddTransactionActivity::class.java
                )

            intent.putExtra(
                "TYPE",
                "CREDIT"
            )

            startActivity(intent)
        }

        btnAddPayment.setOnClickListener {

            val intent =
                Intent(
                    this,
                    AddTransactionActivity::class.java
                )

            intent.putExtra(
                "TYPE",
                "PAID"
            )

            startActivity(intent)
        }

        btnWhatsapp.setOnClickListener {

            val message =
                "Please pay your pending amount.\n- Namma Santhe Ledger"

            val intent =
                Intent(Intent.ACTION_VIEW)

            intent.data =
                Uri.parse(
                    "https://wa.me/?text=" +
                            Uri.encode(message)
                )

            startActivity(intent)
        }

        btnPdf.setOnClickListener {

            generatePdf()
        }

        bottomNavigation.setOnItemSelectedListener {

            when (it.itemId) {

                R.id.nav_home -> {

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

        etSearch.addTextChangedListener(
            object : TextWatcher {

                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {
                }

                override fun onTextChanged(
                    s: CharSequence?,
                    start: Int,
                    before: Int,
                    count: Int
                ) {

                    val searchText =
                        s.toString().lowercase()

                    val filtered =
                        allData.lines().filter {

                            it.lowercase()
                                .contains(searchText)
                        }

                    val transactionList =
                        ArrayList<TransactionModel>()

                    filtered.forEach {

                        if (it.isNotEmpty()) {

                            transactionList.add(
                                TransactionModel(it)
                            )
                        }
                    }

                    recyclerTransactions.layoutManager =
                        LinearLayoutManager(this@MainActivity)

                    recyclerTransactions.adapter =
                        TransactionAdapter(transactionList)
                }

                override fun afterTextChanged(
                    s: Editable?
                ) {
                }
            })
    }

    override fun onResume() {
        super.onResume()
        loadData()
    }

    private fun loadData() {

        val sharedPreferences =
            getSharedPreferences(
                "LedgerData",
                Context.MODE_PRIVATE
            )

        val data =
            sharedPreferences.getString(
                "transactions",
                "No Transactions"
            ) ?: ""

        allData = data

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

        tvTotal.text = "₹$total"

        tvCreditCount.text =
            "Credits: $creditCount"

        tvPaymentCount.text =
            "Payments: $paymentCount"

        val transactionList =
            ArrayList<TransactionModel>()

        data.lines().forEach {

            if (it.isNotEmpty()) {

                transactionList.add(
                    TransactionModel(it)
                )
            }
        }

        recyclerTransactions.layoutManager =
            LinearLayoutManager(this)

        recyclerTransactions.adapter =
            TransactionAdapter(transactionList)

        val entries =
            ArrayList<PieEntry>()

        entries.add(
            PieEntry(
                creditCount.toFloat(),
                "Credits"
            )
        )

        entries.add(
            PieEntry(
                paymentCount.toFloat(),
                "Payments"
            )
        )

        val dataSet =
            PieDataSet(
                entries,
                "Analytics"
            )

        dataSet.colors =
            arrayListOf(
                Color.parseColor("#2E7D32"),
                Color.parseColor("#1565C0")
            )

        dataSet.valueTextSize = 16f

        val pieData =
            PieData(dataSet)

        pieChart.data = pieData

        pieChart.centerText = "Ledger"

        pieChart.setCenterTextSize(18f)

        pieChart.description.isEnabled = false

        pieChart.animateY(1000)

        pieChart.invalidate()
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

    private fun generatePdf() {

        val pdfDocument =
            PdfDocument()

        val paint =
            Paint()

        val pageInfo =
            PdfDocument.PageInfo.Builder(
                1200,
                2010,
                1
            ).create()

        val page =
            pdfDocument.startPage(pageInfo)

        val canvas =
            page.canvas

        paint.textSize = 40f

        canvas.drawText(
            "Namma Santhe Ledger",
            300f,
            100f,
            paint
        )

        paint.textSize = 30f

        val sharedPreferences =
            getSharedPreferences(
                "LedgerData",
                Context.MODE_PRIVATE
            )

        val data =
            sharedPreferences.getString(
                "transactions",
                "No Transactions"
            )

        var y = 200f

        data?.lines()?.forEach {

            canvas.drawText(
                it,
                100f,
                y,
                paint
            )

            y += 50f
        }

        pdfDocument.finishPage(page)

        val file =
            File(
                getExternalFilesDir(
                    Environment.DIRECTORY_DOCUMENTS
                ),
                "LedgerReport.pdf"
            )

        try {

            pdfDocument.writeTo(
                FileOutputStream(file)
            )

            Toast.makeText(
                this,
                "PDF Generated Successfully",
                Toast.LENGTH_SHORT
            ).show()

            val intent =
                Intent(Intent.ACTION_VIEW)

            intent.setDataAndType(
                Uri.fromFile(file),
                "application/pdf"
            )

            intent.flags =
                Intent.FLAG_ACTIVITY_NO_HISTORY

            startActivity(intent)

        } catch (e: Exception) {

            e.printStackTrace()

            Toast.makeText(
                this,
                "Error generating PDF",
                Toast.LENGTH_SHORT
            ).show()
        }

        pdfDocument.close()
    }
}