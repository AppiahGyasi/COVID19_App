package com.example.covid19app;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    private EditText etName, etPrevReading, etCurrReading;
    private TextView tvResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);


        etName = findViewById(R.id.etName);
        etPrevReading = findViewById(R.id.etPrevReading);
        etCurrReading = findViewById(R.id.etCurrReading);
        tvResult = findViewById(R.id.tvResult);

        // Set up calculate button
        Button btnCalculate = findViewById(R.id.btnCalculate);
        btnCalculate.setOnClickListener(v -> calculateBill());
    }

    private void calculateBill() {
        try {
            String name = etName.getText().toString();
            double prevReading = Double.parseDouble(etPrevReading.getText().toString());
            double currReading = Double.parseDouble(etCurrReading.getText().toString());

            if (prevReading > currReading) {
                showError("Current reading must be greater than previous reading");
                return;
            }

            double consumption = currReading - prevReading;
            String category = categorizeCustomer(consumption);
            BillCalculator calculator = new BillCalculator(category, consumption);

            // Format result string
            String result = String.format(
                    "Customer Name: %s\n" +
                            "Consumption: %.2f kWh\n" +
                            "Category: %s\n" +
                            "Base Amount: GHC %.2f\n" +
                            "Surcharge (2%%): GHC %.2f\n" +
                            "Total Amount: GHC %.2f",
                    name,
                    consumption,
                    category,
                    calculator.getBaseAmount(),
                    calculator.getSurcharge(),
                    calculator.getTotalAmount()
            );

            tvResult.setText(result);
        } catch (NumberFormatException e) {
            showError("Please enter valid numbers for readings");
        }
    }

    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    private String categorizeCustomer(double consumption) {
        if (consumption <= 100) return "Domestic";
        else if (consumption <= 200) return "Industrial";
        else return "Commercial";
    }
}

// BillCalculator.java
class BillCalculator {
    private double consumption;
    private String category;

    public BillCalculator(String category, double consumption) {
        this.category = category;
        this.consumption = consumption;
    }

    public double getBaseAmount() {
        switch (category.toLowerCase()) {
            case "domestic":
                return calculateDomesticBill();
            case "industrial":
                return calculateIndustrialBill();
            case "commercial":
                return calculateCommercialBill();
            default:
                return 0;
        }
    }

    private double calculateDomesticBill() {
        return consumption <= 60 ?
                consumption * 0.3 :
                (60 * 0.3) + ((consumption - 60) * 0.5);
    }

    private double calculateIndustrialBill() {
        return consumption <= 120 ?
                consumption * 0.5 :
                (120 * 0.5) + ((consumption - 120) * 0.75);
    }

    private double calculateCommercialBill() {
        return consumption <= 201 ?
                consumption * 0.9 :
                (201 * 0.9) + ((consumption - 201) * 1.5);
    }

    public double getSurcharge() {
        return getBaseAmount() * 0.02;
    }

    public double getTotalAmount() {
        // Apply COVID-19 relief (50% discount)
        return (getBaseAmount() + getSurcharge()) / 2;
    }
}