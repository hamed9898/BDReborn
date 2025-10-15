package com.aylino.calculator

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.Button
import com.aylino.calculator.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    // Represents the ongoing number entry
    private val currentInput = StringBuilder()
    // Stores the first operand of a binary operation
    private var operand1: Double? = null
    // Stores the pending operation
    private var pendingOperation: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initial state
        resetCalculator()

        // Setup listeners
        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.buttonMeasure.setOnClickListener {
            val intent = android.content.Intent(this, MeasureActivity::class.java)
            startActivity(intent)
        }

        val numberListener = View.OnClickListener { v ->
            onNumberClicked((v as Button).text.toString())
        }

        binding.button0.setOnClickListener(numberListener)
        binding.button1.setOnClickListener(numberListener)
        binding.button2.setOnClickListener(numberListener)
        binding.button3.setOnClickListener(numberListener)
        binding.button4.setOnClickListener(numberListener)
        binding.button5.setOnClickListener(numberListener)
        binding.button6.setOnClickListener(numberListener)
        binding.button7.setOnClickListener(numberListener)
        binding.button8.setOnClickListener(numberListener)
        binding.button9.setOnClickListener(numberListener)

        binding.buttonDot.setOnClickListener { onDotClicked() }

        val operatorListener = View.OnClickListener { v ->
            onOperatorClicked((v as Button).text.toString())
        }

        binding.buttonAdd.setOnClickListener(operatorListener)
        binding.buttonSubtract.setOnClickListener(operatorListener)
        binding.buttonMultiply.setOnClickListener(operatorListener)
        binding.buttonDivide.setOnClickListener(operatorListener)

        binding.buttonEquals.setOnClickListener { onEqualsClicked() }
        binding.buttonClear.setOnClickListener { onClearClicked() }
    }

    private fun onNumberClicked(number: String) {
        if (pendingOperation != null && operand1 != null && currentInput.isEmpty()) {
            // After an operator is clicked, a new number starts
            binding.resultTextView.text = ""
        }
        currentInput.append(number)
        updateDisplay()
    }

    private fun onDotClicked() {
        if (!currentInput.contains(".")) {
            if (currentInput.isEmpty()) {
                currentInput.append("0")
            }
            currentInput.append(".")
            updateDisplay()
        }
    }

    private fun onOperatorClicked(operator: String) {
        if (currentInput.isNotEmpty()) {
            // If there's a number in the input, perform the previous operation if any
            if (operand1 != null && pendingOperation != null) {
                onEqualsClicked()
            }
            operand1 = currentInput.toString().toDoubleOrNull()
            currentInput.clear()
        }
        // Set the new operation
        pendingOperation = operator
    }

    private fun onEqualsClicked() {
        if (operand1 == null || pendingOperation == null || currentInput.isEmpty()) {
            return
        }

        val operand2 = currentInput.toString().toDoubleOrNull() ?: return
        val result = performCalculation(operand1!!, operand2, pendingOperation!!)

        val resultString = if (result.isNaN()) "Error" else result.toString()
        binding.resultTextView.text = resultString

        // Prepare for the next calculation
        currentInput.clear()
        if (!result.isNaN()) {
            currentInput.append(resultString)
        }
        operand1 = null
        pendingOperation = null
    }

    private fun onClearClicked() {
        resetCalculator()
    }

    private fun resetCalculator() {
        currentInput.clear()
        operand1 = null
        pendingOperation = null
        binding.resultTextView.text = "0"
    }

    private fun updateDisplay() {
        if (currentInput.isEmpty()) {
            binding.resultTextView.text = "0"
        } else {
            binding.resultTextView.text = currentInput.toString()
        }
    }

    private fun performCalculation(op1: Double, op2: Double, operation: String): Double {
        return when (operation) {
            "+" -> op1 + op2
            "-" -> op1 - op2
            "*" -> op1 * op2
            "/" -> if (op2 != 0.0) op1 / op2 else Double.NaN // Avoid division by zero
            else -> 0.0
        }
    }
}