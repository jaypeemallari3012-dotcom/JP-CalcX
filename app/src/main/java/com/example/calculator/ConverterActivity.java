package com.example.calculator;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class ConverterActivity extends AppCompatActivity {

    private Spinner  spBaseConv;
    private TextInputEditText etValue;
    private TextInputLayout   tilValue;
    private TextView tvDecimal, tvBinary, tvOctal, tvHex;

    private final String[] bases = {"Binary", "Octal", "Decimal", "Hex"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_converter);

        spBaseConv = findViewById(R.id.spBaseConv);
        etValue    = findViewById(R.id.etValue);
        tilValue   = findViewById(R.id.tilValue);
        tvDecimal  = findViewById(R.id.tvDecimal);
        tvBinary   = findViewById(R.id.tvBinary);
        tvOctal    = findViewById(R.id.tvOctal);
        tvHex      = findViewById(R.id.tvHex);

        ImageView btnBack = findViewById(R.id.btnBackConv);
        btnBack.setOnClickListener(v -> finish());

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, bases);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spBaseConv.setAdapter(adapter);

        findViewById(R.id.btnConvert).setOnClickListener(v -> doConversion());

        // Real-time validation
        etValue.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int s2, int c, int a) {}
            @Override public void afterTextChanged(Editable s) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                validateInput();
            }
        });

        // Tap result cards to copy
        setupCopyOnTap(tvDecimal, "Decimal");
        setupCopyOnTap(tvBinary,  "Binary");
        setupCopyOnTap(tvOctal,   "Octal");
        setupCopyOnTap(tvHex,     "Hex");
    }

    private void setupCopyOnTap(TextView tv, String label) {
        tv.setOnClickListener(v -> {
            String txt = tv.getText().toString();
            if (!txt.equals("—")) {
                ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                cm.setPrimaryClip(ClipData.newPlainText(label, txt));
                Toast.makeText(this, label + " copied", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void validateInput() {
        String input = etValue.getText().toString().trim();
        if (input.isEmpty() || input.equals("-")) {
            tilValue.setError(null);
            return;
        }
        int radix = getRadix(spBaseConv.getSelectedItemPosition());
        boolean valid = isValidForRadix(input, radix);
        tilValue.setError(valid ? null : "Invalid for " + bases[spBaseConv.getSelectedItemPosition()]);
    }

    private boolean isValidForRadix(String s, int radix) {
        s = s.trim().toUpperCase();
        if (s.startsWith("-")) s = s.substring(1);
        if (s.isEmpty()) return false;
        String[] parts = s.split("\\.", 2);
        for (String part : parts) {
            if (part.isEmpty()) return false;
            for (char c : part.toCharArray()) {
                if (Character.digit(c, radix) < 0) return false;
            }
        }
        return true;
    }

    private void doConversion() {
        String input = etValue.getText().toString().trim();
        if (TextUtils.isEmpty(input)) {
            Toast.makeText(this, "Enter a value", Toast.LENGTH_SHORT).show();
            return;
        }

        int fromRadix = getRadix(spBaseConv.getSelectedItemPosition());
        try {
            double decimalValue = parseNumber(input, fromRadix);

            String decStr = toBaseString(decimalValue, 10, 5);
            String binStr = toBaseString(decimalValue, 2,  5);
            String octStr = toBaseString(decimalValue, 8,  5);
            String hexStr = toBaseString(decimalValue, 16, 5).toUpperCase();

            tvDecimal.setText(decStr);
            tvBinary .setText(binStr);
            tvOctal  .setText(octStr);
            tvHex    .setText(hexStr);

            tilValue.setError(null);

        } catch (NumberFormatException ex) {
            Toast.makeText(this, "Invalid number for base " + fromRadix, Toast.LENGTH_SHORT).show();
        }
    }

    private double parseNumber(String s, int radix) throws NumberFormatException {
        s = s.trim().toUpperCase();
        boolean negative = s.startsWith("-");
        if (negative) s = s.substring(1);

        String[] parts = s.split("\\.", 2);
        long intPart = Long.parseLong(parts[0], radix);
        double value = intPart;

        if (parts.length == 2) {
            String frac = parts[1];
            double place = 1.0;
            for (char c : frac.toCharArray()) {
                int digit = Character.digit(c, radix);
                if (digit < 0)
                    throw new NumberFormatException("Invalid digit: " + c);
                place /= radix;
                value += digit * place;
            }
        }
        return negative ? -value : value;
    }

    private String toBaseString(double value, int radix, int precision) {
        boolean negative = value < 0;
        value = Math.abs(value);
        long intPart = (long) value;
        String intStr = Long.toString(intPart, radix).toUpperCase();

        double frac = value - intPart;
        if (precision == 0 || frac == 0.0)
            return negative ? "-" + intStr : intStr;

        StringBuilder fracStr = new StringBuilder();
        for (int i = 0; i < precision; i++) {
            frac *= radix;
            int digit = (int) frac;
            fracStr.append(Character.forDigit(digit, radix));
            frac -= digit;
            if (frac == 0.0) break;
        }
        String result = intStr + "." + fracStr;
        return negative ? "-" + result : result;
    }

    private int getRadix(int position) {
        switch (position) {
            case 0:  return 2;
            case 1:  return 8;
            case 3:  return 16;
            default: return 10;
        }
    }
}
