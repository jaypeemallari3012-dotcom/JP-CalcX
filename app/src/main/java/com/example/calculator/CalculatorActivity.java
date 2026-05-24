package com.example.calculator;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.List;

public class CalculatorActivity extends AppCompatActivity {

    private Spinner  spBaseCalc, spOperation;
    private LinearLayout operandsLayout;
    private TextView tvCalcResult, tvBaseIndicator, tvHistory;
    private MaterialButton btnRemoveOperand;
    private final List<TextInputEditText> operandViews = new ArrayList<>();
    private final List<TextInputLayout> operandLayouts = new ArrayList<>();
    private final List<String> history = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calculator);

        spBaseCalc     = findViewById(R.id.spBaseCalc);
        spOperation    = findViewById(R.id.spOperation);
        operandsLayout = findViewById(R.id.operandsLayout);
        tvCalcResult   = findViewById(R.id.tvCalcResult);
        tvBaseIndicator = findViewById(R.id.tvBaseIndicator);
        tvHistory      = findViewById(R.id.tvHistory);
        btnRemoveOperand = findViewById(R.id.btnRemoveOperand);

        ImageView btnBack = findViewById(R.id.btnBackCalc);
        btnBack.setOnClickListener(v -> finish());

        // Populate spinners
        String[] bases = {"Binary", "Octal", "Decimal", "Hex"};
        String[] ops   = {"+", "-", "×", "÷"};

        spBaseCalc.setAdapter(new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, bases));
        spOperation.setAdapter(new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, ops));

        // Base change → update indicator + operand hints
        spBaseCalc.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
                updateBaseIndicator(pos);
                updateOperandHints(pos);
            }
            @Override public void onNothingSelected(AdapterView<?> p) {}
        });

        // Bind existing operand fields
        operandViews.add(findViewById(R.id.etOperand_0));
        operandViews.add(findViewById(R.id.etOperand_1));
        operandLayouts.add(findViewById(R.id.tilOperand_0));
        operandLayouts.add(findViewById(R.id.tilOperand_1));
        for (TextInputEditText et : operandViews) {
            attachBaseValidator(et);
        }

        updateBaseIndicator(2);
        updateOperandHints(2);
        updateRemoveButton();

        findViewById(R.id.btnAddOperand).setOnClickListener(v -> addOperandField());
        btnRemoveOperand.setOnClickListener(v -> removeOperandField());
        findViewById(R.id.btnCalculate).setOnClickListener(v -> doCalculation());

        // Tap result to copy
        tvCalcResult.setOnClickListener(v -> {
            String txt = tvCalcResult.getText().toString();
            if (!txt.equals("Result:")) {
                ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                cm.setPrimaryClip(ClipData.newPlainText("result", txt));
                Toast.makeText(this, "Result copied", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateBaseIndicator(int pos) {
        String[] labels = {"BIN", "OCT", "DEC", "HEX"};
        int[]    colors = {Color.parseColor("#5EE0A0"), Color.parseColor("#4AE0E0"),
                           Color.parseColor("#E8EDF5"), Color.parseColor("#D4A574")};
        tvBaseIndicator.setText(labels[pos]);
        tvBaseIndicator.setTextColor(colors[pos]);
    }

    private void updateOperandHints(int pos) {
        String[] hints = {"binary (0-1)", "octal (0-7)", "decimal (0-9)", "hex (0-F)"};
        for (TextInputLayout til : operandLayouts) {
            til.setHint(hints[pos]);
        }
    }

    private void attachBaseValidator(TextInputEditText et) {
        et.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int s2, int c, int a) {}
            @Override public void afterTextChanged(Editable s) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                int radix = getRadix(spBaseCalc.getSelectedItemPosition());
                String txt = s.toString().trim();
                if (txt.isEmpty() || txt.equals("-")) {
                    et.setTextColor(ContextCompat.getColor(CalculatorActivity.this, android.R.color.white));
                    return;
                }
                boolean valid = isValidForRadix(txt, radix);
                et.setTextColor(valid ?
                        ContextCompat.getColor(CalculatorActivity.this, android.R.color.white) :
                        Color.parseColor("#EF4444"));
            }
        });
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

    private void addOperandField() {
        ViewGroup row = (ViewGroup) getLayoutInflater()
                .inflate(R.layout.operand_field, operandsLayout, false);
        TextInputLayout til = row.findViewById(R.id.tilOperand);
        TextInputEditText et = row.findViewById(R.id.etOperand);
        int idx = operandViews.size();
        if (idx > 1) {
            ViewGroup.MarginLayoutParams mp = (ViewGroup.MarginLayoutParams) til.getLayoutParams();
            mp.topMargin = 8;
        }
        operandsLayout.addView(row);
        operandLayouts.add(til);
        operandViews.add(et);
        attachBaseValidator(et);
        updateOperandHints(spBaseCalc.getSelectedItemPosition());
        updateRemoveButton();
    }

    private void removeOperandField() {
        if (operandViews.size() <= 2) return;
        int last = operandViews.size() - 1;
        operandViews.remove(last);
        operandLayouts.remove(last);
        operandsLayout.removeViewAt(last);
        updateRemoveButton();
    }

    private void updateRemoveButton() {
        btnRemoveOperand.setVisibility(operandViews.size() > 2 ? View.VISIBLE : View.GONE);
    }

    private double parseNumber(String s, int radix) throws NumberFormatException {
        s = s.trim().toUpperCase();
        boolean negative = s.startsWith("-");
        if (negative) s = s.substring(1);

        String[] parts = s.split("\\.", 2);
        // Use Long for integer part to support larger values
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

    private void doCalculation() {
        int radix = getRadix(spBaseCalc.getSelectedItemPosition());
        String op = spOperation.getSelectedItem().toString();

        try {
            List<Double> nums = new ArrayList<>();
            for (TextInputEditText et : operandViews) {
                String s = et.getText().toString().trim();
                if (TextUtils.isEmpty(s)) continue;
                nums.add(parseNumber(s, radix));
            }
            if (nums.isEmpty()) {
                Toast.makeText(this, "Enter at least one operand", Toast.LENGTH_SHORT).show();
                return;
            }

            double result;
            String expr;
            switch (op) {
                case "+":
                    result = 0.0;
                    for (double x : nums) result += x;
                    expr = TextUtils.join(" + ", formatNums(nums, radix));
                    break;
                case "-":
                    if (nums.size() < 2) {
                        Toast.makeText(this, "Need two operands for subtraction", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    result = nums.get(0) - nums.get(1);
                    expr = formatNum(nums.get(0), radix) + " - " + formatNum(nums.get(1), radix);
                    break;
                case "×":
                    if (nums.size() < 2) {
                        Toast.makeText(this, "Need two operands for multiplication", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    result = nums.get(0) * nums.get(1);
                    expr = formatNum(nums.get(0), radix) + " × " + formatNum(nums.get(1), radix);
                    break;
                case "÷":
                    if (nums.size() < 2) {
                        Toast.makeText(this, "Need two operands for division", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (nums.get(1) == 0.0) {
                        Toast.makeText(this, "Cannot divide by zero", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    result = nums.get(0) / nums.get(1);
                    expr = formatNum(nums.get(0), radix) + " ÷ " + formatNum(nums.get(1), radix);
                    break;
                default:
                    result = 0.0;
                    expr = "";
            }

            String resStr = toBaseString(result, radix, 5);
            tvCalcResult.setText(resStr);

            // Add to history
            String entry = "> " + expr + " = " + resStr;
            history.add(0, entry);
            if (history.size() > 10) history.remove(history.size() - 1);
            tvHistory.setText(TextUtils.join("\n", history));

        } catch (NumberFormatException ex) {
            Toast.makeText(this, "Invalid number for base " + radix, Toast.LENGTH_SHORT).show();
        }
    }

    private String formatNum(double val, int radix) {
        return toBaseString(val, radix, 3);
    }

    private List<String> formatNums(List<Double> nums, int radix) {
        List<String> out = new ArrayList<>();
        for (double n : nums) out.add(formatNum(n, radix));
        return out;
    }

    private int getRadix(int pos) {
        switch (pos) {
            case 0:  return 2;
            case 1:  return 8;
            case 3:  return 16;
            default: return 10;
        }
    }
}
