package ca.gbc.comp3074.assignment1

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.addTextChangedListener
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.google.android.material.textfield.TextInputEditText

class MainActivity : AppCompatActivity() {
    // Data reflecting user inputs
    private val inputHoursWorked = MutableLiveData(0.0)
    private val inputHourlyRate = MutableLiveData(0.0)
    private val inputTaxRate = MutableLiveData(0.0)

    // Data derived from user inputs
    private val baseHours = MediatorLiveData(0.0).apply {
        addSource(inputHoursWorked) { calcHours() }
    }
    private val overtimeHours = MediatorLiveData(0.0).apply {
        addSource(inputHoursWorked) { calcHours() }
    }
    private val pay = MediatorLiveData(0.0).apply {
        addSource(baseHours) { calcPay() }
        addSource(inputHourlyRate) { calcPay() }
    }
    private val overtimePay = MediatorLiveData(0.0).apply {
        addSource(overtimeHours) { calcOvertimePay() }
        addSource(inputHourlyRate) { calcOvertimePay() }
    }
    private val totalPay = MediatorLiveData(0.0).apply {
        addSource(pay) { calcTotalPay() }
        addSource(overtimePay) { calcTotalPay() }
    }
    private val tax = MediatorLiveData(0.0).apply {
        addSource(pay) { calcTax() }
        addSource(inputTaxRate) { calcTax() }
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val toolbar = findViewById<MaterialToolbar>(R.id.main_toolbar)
        setSupportActionBar(toolbar)

        val fab = findViewById<ExtendedFloatingActionButton>(R.id.fab)
        fab.setOnClickListener {
            val intent = Intent(this, AboutActivity::class.java)
            startActivity(intent)
        }

        initInputs()
        initOutputs()

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun initInputs() {
        val etHoursWorked = findViewById<TextInputEditText>(R.id.et_hours_worked)
        etHoursWorked.addTextChangedListener {
            inputHoursWorked.value = it?.toString()?.toDoubleOrNull() ?: 0.0
        }

        val etHourlyRate = findViewById<TextInputEditText>(R.id.et_hourly_rate)
        etHourlyRate.addTextChangedListener {
            inputHourlyRate.value = it?.toString()?.toDoubleOrNull() ?: 0.0
        }

        val etTaxRate = findViewById<TextInputEditText>(R.id.et_tax_rate)
        etTaxRate.addTextChangedListener {
            inputTaxRate.value = (it?.toString()?.toDoubleOrNull() ?: 0.0) / 100
        }
    }

    private fun initOutputs() {
        val tvPayLabel = findViewById<TextView>(R.id.tv_pay_label)
        val tvPayValue = findViewById<TextView>(R.id.tv_pay_value)

        pay.observe(this) {
            tvPayLabel.text =
                getString(R.string.pay_label_template, baseHours.value, inputHourlyRate.value)
            tvPayValue.text = getString(R.string.pay_value_template, it)
        }


        val tvOvertimePayLabel = findViewById<TextView>(R.id.tv_overtime_pay_label)
        val tvOvertimePayValue = findViewById<TextView>(R.id.tv_overtime_pay_value)

        overtimePay.observe(this) {
            tvOvertimePayLabel.text =
                getString(
                    R.string.overtime_pay_label_template,
                    overtimeHours.value,
                    inputHourlyRate.value
                )
            tvOvertimePayValue.text = getString(R.string.overtime_pay_value_template, it)
        }

        val tvTotalPayLabel = findViewById<TextView>(R.id.tv_total_pay_label)
        val tvTotalPayValue = findViewById<TextView>(R.id.tv_total_pay_value)

        totalPay.observe(this) {
            tvTotalPayLabel.text =
                getString(R.string.total_pay_label_template, pay.value, overtimePay.value)
            tvTotalPayValue.text = getString(R.string.total_pay_value_template, it)
        }

        val tvTaxLabel = findViewById<TextView>(R.id.tv_tax_label)
        val tvTaxValue = findViewById<TextView>(R.id.tv_tax_value)

        tax.observe(this) {
            tvTaxLabel.text =
                getString(R.string.tax_label_template, pay.value, inputTaxRate.value)
            tvTaxValue.text = getString(R.string.tax_value_template, it)
        }
    }

    // Calculation formulas
    private fun calcHours() {
        val hours = inputHoursWorked.value ?: 0.0
        if (hours > 40) {
            baseHours.value = 40.0
            overtimeHours.value = hours - 40.0
        } else {
            baseHours.value = hours
            overtimeHours.value = 0.0
        }
    }

    private fun calcPay() {
        val hours = baseHours.value ?: 0.0
        val rate = inputHourlyRate.value ?: 0.0
        pay.value = hours * rate;
    }

    private fun calcOvertimePay() {
        val hours = overtimeHours.value ?: 0.0
        val rate = inputHourlyRate.value ?: 0.0
        overtimePay.value = hours * rate * 1.5
    }

    private fun calcTotalPay() {
        val pay = pay.value ?: 0.0
        val overtimePay = overtimePay.value ?: 0.0
        totalPay.value = pay + overtimePay
    }

    private fun calcTax() {
        val pay = pay.value ?: 0.0
        val taxRate = inputTaxRate.value ?: 0.0
        tax.value = pay * taxRate
    }

}