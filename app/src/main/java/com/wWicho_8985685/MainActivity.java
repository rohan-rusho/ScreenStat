package com.wWicho_8985685;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.LinearLayout;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

public class MainActivity extends AppCompatActivity {

    private EditText inputSocial, inputWork, inputEntertainment, inputEducation, inputOther;
    private CardView resultCardScreenStat;
    private TextView textScreenStatResult;
    private LinearLayout pieChartLegend;
    private AppCompatButton btnCalculateScreenStat, btnCopyScreenStat, btnShareScreenStat, btnResetScreenStat;

    // Colors for pie chart segments (use color resources in production)
    private final int[] PIE_COLORS = {
            0xFF63B4F6, // social
            0xFFEFC52F, // work
            0xFFEA5A7E, // entertainment
            0xFF8BE37B, // education
            0xFFB5B5B5  // other
    };

    private final String[] types = { "Social", "Work", "Entertainment", "Education", "Other" };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputSocial = findViewById(R.id.inputSocial);
        inputWork = findViewById(R.id.inputWork);
        inputEntertainment = findViewById(R.id.inputEntertainment);
        inputEducation = findViewById(R.id.inputEducation);
        inputOther = findViewById(R.id.inputOther);

        resultCardScreenStat = findViewById(R.id.resultCardScreenStat);
        textScreenStatResult = findViewById(R.id.textScreenStatResult);
        pieChartLegend = findViewById(R.id.pieChartLegend);

        btnCalculateScreenStat = findViewById(R.id.btnCalculateScreenStat);
        btnCopyScreenStat = findViewById(R.id.btnCopyScreenStat);
        btnShareScreenStat = findViewById(R.id.btnShareScreenStat);
        btnResetScreenStat = findViewById(R.id.btnResetScreenStat);

        btnCalculateScreenStat.setOnClickListener(v -> calculateScreenUsage());
        btnCopyScreenStat.setOnClickListener(v -> copyResultToClipboard());
        btnShareScreenStat.setOnClickListener(v -> shareResult());
        btnResetScreenStat.setOnClickListener(v -> resetForm());
    }

    private void calculateScreenUsage() {
        double[] hours = new double[5];
        EditText[] inputs = { inputSocial, inputWork, inputEntertainment, inputEducation, inputOther };

        double totalDaily = 0.0;
        for (int i = 0; i < 5; i++) {
            String val = inputs[i].getText().toString().trim();
            double h = 0.0;
            if (!TextUtils.isEmpty(val)) {
                try {
                    h = Double.parseDouble(val);
                    if (h < 0) throw new NumberFormatException();
                } catch (Exception e) {
                    inputs[i].setError("Enter valid hours (≥ 0)");
                    return;
                }
            }
            hours[i] = h;
            totalDaily += h;
        }

        if (totalDaily <= 0) {
            for (EditText input : inputs) {
                input.setError("At least one app type must have daily usage.");
            }
            return;
        }

        double weekly = totalDaily * 7;
        double monthly = totalDaily * 30.44; // average month

        StringBuilder sb = new StringBuilder();
        sb.append("Weekly: ").append(String.format("%.2f", weekly)).append(" hrs")
                .append("\nMonthly: ").append(String.format("%.2f", monthly)).append(" hrs");

        textScreenStatResult.setText(sb.toString());

        pieChartLegend.removeAllViews();
        for (int i = 0; i < 5; i++) {
            double percent = (hours[i] / totalDaily) * 100.0;
            View colorBlock = new View(this);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(32,32);
            params.setMargins(0,0,12,0);
            colorBlock.setLayoutParams(params);
            colorBlock.setBackgroundColor(PIE_COLORS[i]);

            TextView label = new TextView(this);
            label.setText(String.format("%s: %.1f hrs/day (%.1f%%)", types[i], hours[i], percent));
            label.setTextColor(0xFF324F65);
            label.setTextSize(15);
            label.setPadding(0,0,0,8);

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.addView(colorBlock);
            row.addView(label);

            pieChartLegend.addView(row);
        }

        resultCardScreenStat.setVisibility(View.VISIBLE);
        btnCopyScreenStat.setVisibility(View.VISIBLE);
        btnShareScreenStat.setVisibility(View.VISIBLE);
    }

    private void copyResultToClipboard() {
        StringBuilder result = new StringBuilder(textScreenStatResult.getText().toString());
        for (int i = 0; i < pieChartLegend.getChildCount(); i++) {
            LinearLayout row = (LinearLayout) pieChartLegend.getChildAt(i);
            TextView tv = (TextView) row.getChildAt(1);
            result.append("\n").append(tv.getText());
        }
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("ScreenStat Result", result.toString());
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Result copied to clipboard!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        StringBuilder result = new StringBuilder("ScreenStat result:\n").append(textScreenStatResult.getText().toString());
        for (int i = 0; i < pieChartLegend.getChildCount(); i++) {
            LinearLayout row = (LinearLayout) pieChartLegend.getChildAt(i);
            TextView tv = (TextView) row.getChildAt(1);
            result.append("\n").append(tv.getText());
        }
        Intent sendIntent = new Intent(Intent.ACTION_SEND);
        sendIntent.putExtra(Intent.EXTRA_TEXT, result.toString());
        sendIntent.setType("text/plain");
        Intent shareIntent = Intent.createChooser(sendIntent, "Share via");
        startActivity(shareIntent);
    }

    private void resetForm() {
        inputSocial.setText("");
        inputWork.setText("");
        inputEntertainment.setText("");
        inputEducation.setText("");
        inputOther.setText("");
        resultCardScreenStat.setVisibility(View.GONE);
        btnCopyScreenStat.setVisibility(View.GONE);
        btnShareScreenStat.setVisibility(View.GONE);
    }
}