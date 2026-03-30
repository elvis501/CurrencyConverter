package ba.lemna.currencyconverter

import android.os.Bundle
import android.view.View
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
import java.text.DecimalFormat

class MainActivity : AppCompatActivity() {

    // Exchange rates relative to USD (1 USD = X currency)
    private val ratesFromUsd = mapOf(
        "USD" to 1.0,
        "EUR" to 0.9210,
        "BAM" to 1.8010,
        "GBP" to 0.7870,
        "RSD" to 107.85
    )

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

        amountInput = findViewById(R.id.amountInput)
        fromSpinner = findViewById(R.id.fromCurrencySpinner)
        toSpinner = findViewById(R.id.toCurrencySpinner)
        convertButton = findViewById(R.id.convertButton)
        swapButton = findViewById(R.id.swapButton)
        resultCard = findViewById(R.id.resultCard)
        resultText = findViewById(R.id.resultText)
        rateText = findViewById(R.id.rateText)

        // Default: USD → EUR
        fromSpinner.setSelection(0)
        toSpinner.setSelection(1)

        convertButton.setOnClickListener { performConversion() }

        swapButton.setOnClickListener {
            val fromPos = fromSpinner.selectedItemPosition
            val toPos = toSpinner.selectedItemPosition
            fromSpinner.setSelection(toPos)
            toSpinner.setSelection(fromPos)
            if (resultCard.visibility == View.VISIBLE) performConversion()
        }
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

        val fromRate = ratesFromUsd[fromCurrency] ?: 1.0
        val toRate = ratesFromUsd[toCurrency] ?: 1.0

        // Convert: amount → USD → target currency
        val amountInUsd = amount / fromRate
        val convertedAmount = amountInUsd * toRate
        val exchangeRate = toRate / fromRate

        val df = DecimalFormat("#,##0.##")
        val dfRate = DecimalFormat("0.####")

        resultText.text = "${df.format(convertedAmount)} $toCurrency"
        rateText.text = "1 $fromCurrency = ${dfRate.format(exchangeRate)} $toCurrency"

        resultCard.visibility = View.VISIBLE
    }
}
