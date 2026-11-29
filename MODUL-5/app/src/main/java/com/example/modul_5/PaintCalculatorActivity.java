package com.example.modul_5;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.textfield.TextInputLayout;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

public class PaintCalculatorActivity extends AppCompatActivity {

    EditText inputLength, inputWidth, inputHeight, inputOpenings;
    EditText inputLayers, inputCoverage, inputCanSize;
    Button btnCalculate, btnReset;
    TextView textResult, textDetail;
    private boolean hasResult;
    private final NumberFormat numberFormat = NumberFormat.getNumberInstance(new Locale("id", "ID"));

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_paint_calculator);
        MainActivity.applyInsets(findViewById(R.id.main));

        setSupportActionBar((Toolbar) findViewById(R.id.toolbar));
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setHomeActionContentDescription(R.string.back);
        }

        inputLength = findViewById(R.id.inputLength);
        inputWidth = findViewById(R.id.inputWidth);
        inputHeight = findViewById(R.id.inputHeight);
        inputOpenings = findViewById(R.id.inputOpenings);
        inputLayers = findViewById(R.id.inputLayers);
        inputCoverage = findViewById(R.id.inputCoverage);
        inputCanSize = findViewById(R.id.inputCanSize);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnReset = findViewById(R.id.btnReset);
        textResult = findViewById(R.id.textResult);
        textDetail = findViewById(R.id.textDetail);
        numberFormat.setMaximumFractionDigits(4);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                calculatePaint();
            }
        });
        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                inputLength.setText("");
                inputWidth.setText("");
                inputHeight.setText("");
                inputOpenings.setText("");
                inputLayers.setText(R.string.default_layers);
                inputCoverage.setText(R.string.default_coverage);
                inputCanSize.setText(R.string.default_can_size);
                clearErrors();
                clearResult();
                inputLength.requestFocus();
            }
        });

        // Hapus hasil lama ketika input diubah agar tidak menyesatkan.
        TextWatcher watcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                clearResult();
                clearErrors();
            }
            @Override public void afterTextChanged(Editable s) { }
        };
        for (EditText input : new EditText[]{inputLength, inputWidth, inputHeight,
                inputOpenings, inputLayers, inputCoverage, inputCanSize}) {
            input.addTextChangedListener(watcher);
        }
    }

    private void calculatePaint() {
        clearErrors();
        clearResult();
        try {
            BigDecimal length = readNumber(inputLength, R.id.layoutLength, false);
            BigDecimal width = readNumber(inputWidth, R.id.layoutWidth, false);
            BigDecimal height = readNumber(inputHeight, R.id.layoutHeight, false);
            BigDecimal openings = readNumber(inputOpenings, R.id.layoutOpenings, true);
            BigDecimal layers = readNumber(inputLayers, R.id.layoutLayers, false);
            BigDecimal coverage = readNumber(inputCoverage, R.id.layoutCoverage, false);
            BigDecimal canSize = readNumber(inputCanSize, R.id.layoutCanSize, false);
            if (layers.stripTrailingZeros().scale() > 0) {
                showError(inputLayers, R.id.layoutLayers, R.string.error_layers);
                return;
            }
            BigDecimal wallArea = PaintCalculator.wallArea(length, width, height);
            if (openings.compareTo(wallArea) >= 0) {
                showError(inputOpenings, R.id.layoutOpenings, R.string.error_openings);
                return;
            }
            BigDecimal netArea = wallArea.subtract(openings);
            BigDecimal liters = PaintCalculator.liters(netArea, layers, coverage);
            // Hitung langsung dari nilai asli agar pembulatan liter tidak mengubah jumlah kaleng.
            BigDecimal cans = PaintCalculator.cans(netArea, layers, coverage, canSize);
            textResult.setText(getString(R.string.result_format,
                    format(liters), format(cans), format(canSize)));
            textDetail.setText(getString(R.string.detail_format,
                    format(wallArea), format(netArea), format(layers), format(coverage), format(liters)));
            textDetail.setVisibility(View.VISIBLE);
            hasResult = true;
        } catch (IllegalArgumentException exception) {
            // Pesan validasi sudah dipasang pada kolom yang bermasalah.
        }
    }

    private BigDecimal readNumber(EditText input, int layoutId, boolean optional) {
        String value = input.getText().toString().trim().replace(',', '.');
        if (optional && value.isEmpty()) return BigDecimal.ZERO;
        if (value.isEmpty()) {
            showError(input, layoutId, R.string.error_required);
            throw new IllegalArgumentException();
        }
        if (!value.matches("[0-9]+(\\.[0-9]+)?")) {
            showError(input, layoutId, R.string.error_number);
            throw new IllegalArgumentException();
        }
        BigDecimal number = new BigDecimal(value);
        if (number.signum() < 0 || (!optional && number.signum() == 0)) {
            showError(input, layoutId, optional ? R.string.error_nonnegative : R.string.error_positive);
            throw new IllegalArgumentException();
        }
        return number;
    }

    private String format(BigDecimal value) {
        if (value.signum() > 0 && value.compareTo(new BigDecimal("0.0001")) < 0) {
            return "< 0,0001";
        }
        return numberFormat.format(value);
    }

    private void showError(EditText input, int layoutId, int messageId) {
        ((TextInputLayout) findViewById(layoutId)).setError(getString(messageId));
        input.requestFocus();
    }

    private void clearErrors() {
        for (int id : new int[]{R.id.layoutLength, R.id.layoutWidth, R.id.layoutHeight,
                R.id.layoutOpenings, R.id.layoutLayers, R.id.layoutCoverage, R.id.layoutCanSize}) {
            ((TextInputLayout) findViewById(id)).setError(null);
        }
    }

    private void clearResult() {
        hasResult = false;
        textResult.setText(R.string.result_empty);
        textDetail.setText("");
        textDetail.setVisibility(View.GONE);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putBoolean("has_result", hasResult);
        super.onSaveInstanceState(outState);
    }

    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        if (savedInstanceState.getBoolean("has_result")) calculatePaint();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
