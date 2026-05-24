package com.example.calculator;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        MaterialButton btnCalc = findViewById(R.id.btnGoCalculator);
        MaterialButton btnConv = findViewById(R.id.btnGoConverter);

        btnCalc.setOnClickListener(v ->
            startActivity(new Intent(this, CalculatorActivity.class)));

        btnConv.setOnClickListener(v ->
            startActivity(new Intent(this, ConverterActivity.class)));
    }
}
