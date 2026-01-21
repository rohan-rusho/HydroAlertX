package com.ekatexapp.periodcycleandro;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;

public class MainActivity extends AppCompatActivity {

    private EditText editTextTemperature, editTextActivity;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextTemperature = findViewById(R.id.editTextTemperature);
        editTextActivity = findViewById(R.id.editTextActivity);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnCopy = findViewById(R.id.btnCopy);
        btnShare = findViewById(R.id.btnShare);
        btnReset = findViewById(R.id.btnReset);
        resultCard = findViewById(R.id.resultCard);
        textResult = findViewById(R.id.textResult);

        resultCard.setVisibility(View.VISIBLE);
        textResult.setText("Result will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateFrequency();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateFrequency() {
        String tempStr = editTextTemperature.getText().toString().trim();
        String activityStr = editTextActivity.getText().toString().trim().toLowerCase();

        if (tempStr.isEmpty() || activityStr.isEmpty()) {
            Toast.makeText(this, "Enter both temperature and activity level.", Toast.LENGTH_SHORT).show();
            return;
        }

        double temp;
        try {
            temp = Double.parseDouble(tempStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Enter a valid temperature.", Toast.LENGTH_SHORT).show();
            return;
        }

        int baseMin;
        String label;
        if (activityStr.equals("high")) {
            baseMin = 20;
            label = "High activity";
        } else if (activityStr.equals("moderate")) {
            baseMin = 35;
            label = "Moderate activity";
        } else if (activityStr.equals("low")) {
            baseMin = 50;
            label = "Low activity";
        } else {
            resultText = "Activity must be Low, Moderate, or High.";
            textResult.setText(resultText);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
            return;
        }

        // Modify base interval by temperature:
        // Below 20°C: +10min, 20-28: no change, 28-32: -8min, Above 32: -15min
        int adjMin = baseMin;
        if (temp < 20) adjMin += 10;
        else if (temp < 28) adjMin += 0;
        else if (temp < 32) adjMin -= 8;
        else adjMin -= 15;

        if (adjMin < 10) adjMin = 10;

        resultText = "Drink reminder: Every " + adjMin + " min\n(" + label + ", " + temp + "°C)";
        textResult.setText(resultText);

        btnCopy.setVisibility(View.VISIBLE);
        btnShare.setVisibility(View.VISIBLE);
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("HydroAlertX Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextTemperature.setText("");
        editTextActivity.setText("");
        resultText = "";
        textResult.setText("Result will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}