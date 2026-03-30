package ba.lemna.currencyconverter

import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.DecimalFormat

class MainActivity : AppCompatActivity() {

    private val apiUrl = "https://open.er-api.com/v6/latest/USD"
    private val currencies = listOf("USD", "EUR", "BAM", "GBP", "RSD")

    // Populated from API; fallback hardcoded rates used only if needed
    private var rates = mapOf(
        "USD" to 1.0,
        "EUR" to 0.9210,
        "BAM" to 1.8010,
        "GBP" to 0.7870,
        "RSD" to 107.85
    )

    private lateinit var loadingView: LinearLayout
    private lateinit var errorCard: MaterialCardView
    private lateinit var contentView: LinearLayout
    private lateinit var retryButton: MaterialButton
    private lateinit var amountInput: TextInputEditText
    private lateinit var fromSpinner: Spinner
    private lateinit var toSpinner: Spinner
    private lateinit var convertButton: MaterialButton
    private lateinit var swapButton: FloatingActionButton
    private lateinit var resultCard: MaterialCardView
    private lateinit var resultText: TextView
    private lateinit var rateText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        loadingView = findViewById(R.id.loadingView)
        errorCard = findViewById(R.id.errorCard)
        contentView = findViewById(R.id.contentView)
        retryButton = findViewById(R.id.retryButton)
        amountInput = findViewById(R.id.amountInput)
        fromSpinner = findViewById(R.id.fromCurrencySpinner)
        toSpinner = findViewById(R.id.toCurrencySpinner)
        convertButton = findViewById(R.id.convertButton)
        swapButton = findViewById(R.id.swapButton)
        resultCard = findViewById(R.id.resultCard)
        resultText = findViewById(R.id.resultText)
        rateText = findViewById(R.id.rateText)

        fromSpinner.setSelection(0) // USD
        toSpinner.setSelection(1)   // EUR

        convertButton.setOnClickListener { performConversion() }
        swapButton.setOnClickListener {
            val fromPos = fromSpinner.selectedItemPosition
            val toPos = toSpinner.selectedItemPosition
            fromSpinner.setSelection(toPos)
            toSpinner.setSelection(fromPos)
            if (resultCard.visibility == View.VISIBLE) performConversion()
        }
        retryButton.setOnClickListener { fetchRates() }

        fetchRates()
    }

    private fun fetchRates() {
        showLoading()

        Thread {
            try {
                val connection = URL(apiUrl).openConnection() as HttpURLConnection
                connection.connectTimeout = 10_000
                connection.readTimeout = 10_000
                connection.requestMethod = "GET"

                val responseCode = connection.responseCode
                if (responseCode != HttpURLConnection.HTTP_OK) {
                    throw Exception("HTTP $responseCode")
                }

                val body = connection.inputStream.bufferedReader().readText()
                connection.disconnect()

                val json = JSONObject(body)
                if (json.getString("result") != "success") {
                    throw Exception("API returned non-success result")
                }

                val ratesJson = json.getJSONObject("rates")
                val parsed = mutableMapOf<String, Double>()
                for (currency in currencies) {
                    if (ratesJson.has(currency)) {
                        parsed[currency] = ratesJson.getDouble(currency)
                    }
                }

                runOnUiThread {
                    rates = parsed
                    showContent()
                }
            } catch (e: Exception) {
                runOnUiThread { showError() }
            }
        }.start()
    }

    private fun performConversion() {
        val amountStr = amountInput.text?.toString()?.trim()

        if (amountStr.isNullOrEmpty()) {
            Snackbar.make(convertButton, getString(R.string.error_invalid_amount), Snackbar.LENGTH_SHORT).show()
            return
        }

        val amount = amountStr.toDoubleOrNull()
        if (amount == null || amount < 0) {
            Snackbar.make(convertButton, getString(R.string.error_invalid_amount), Snackbar.LENGTH_SHORT).show()
            return
        }

        val fromCurrency = fromSpinner.selectedItem.toString()
        val toCurrency = toSpinner.selectedItem.toString()

        val fromRate = rates[fromCurrency] ?: 1.0
        val toRate = rates[toCurrency] ?: 1.0

        val amountInUsd = amount / fromRate
        val convertedAmount = amountInUsd * toRate
        val exchangeRate = toRate / fromRate

        val df = DecimalFormat("#,##0.##")
        val dfRate = DecimalFormat("0.####")

        resultText.text = "${df.format(convertedAmount)} $toCurrency"
        rateText.text = "1 $fromCurrency = ${dfRate.format(exchangeRate)} $toCurrency"

        resultCard.visibility = View.VISIBLE
    }

    private fun showLoading() {
        loadingView.visibility = View.VISIBLE
        errorCard.visibility = View.GONE
        contentView.visibility = View.GONE
    }

    private fun showError() {
        loadingView.visibility = View.GONE
        errorCard.visibility = View.VISIBLE
        contentView.visibility = View.GONE
    }

    private fun showContent() {
        loadingView.visibility = View.GONE
        errorCard.visibility = View.GONE
        contentView.visibility = View.VISIBLE
    }
}
