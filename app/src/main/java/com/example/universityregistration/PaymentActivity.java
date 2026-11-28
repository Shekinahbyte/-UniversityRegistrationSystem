package com.example.universityregistration;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PaymentActivity extends AppCompatActivity {

    EditText etMpesaPhone, etAmount;
    TextView tvPaymentStatus;
    Button btnPay, btnCheckPayment;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private static final String BACKEND_URL =
            "https://squid-dawdler-lung.ngrok-free.dev/stkpush";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        Button btnBackDashboard = findViewById(R.id.btnBackDashboard);
        etMpesaPhone = findViewById(R.id.etMpesaPhone);
        etAmount = findViewById(R.id.etAmount);
        tvPaymentStatus = findViewById(R.id.tvPaymentStatus);
        btnPay = findViewById(R.id.btnPay);
        btnCheckPayment = findViewById(R.id.btnCheckPayment);

        btnBackDashboard.setOnClickListener(v -> finish());

        btnPay.setOnClickListener(v -> {
            String phone = etMpesaPhone.getText().toString().trim();
            String amountText = etAmount.getText().toString().trim();
            if (amountText.isEmpty()) {
                etAmount.setError("Enter payment amount");
                return;
            }

            int amount = Integer.parseInt(amountText);

            if (amount < 1) {
                etAmount.setError("Amount must be at least KES 1");
                return;
            }

            if (!phone.matches("^(07|01)[0-9]{8}$")) {
                etMpesaPhone.setError("Enter a valid Kenyan phone number");
                return;
            }

            // Convert 07XXXXXXXX or 01XXXXXXXX to 254XXXXXXXXX
            String formattedPhone = "254" + phone.substring(1);

            btnPay.setEnabled(false);
            tvPaymentStatus.setText("Sending payment request...");

            executor.execute(() -> sendPaymentRequest(formattedPhone, amount));
        });

        btnCheckPayment.setOnClickListener(v -> {
            Toast.makeText(
                    PaymentActivity.this,
                    "Check the backend terminal for payment confirmation.",
                    Toast.LENGTH_LONG
            ).show();
        });
    }

    private void sendPaymentRequest(String phone, int amount) {

        HttpURLConnection connection = null;

        try {
            URL url = new URL(BACKEND_URL);
            connection = (HttpURLConnection) url.openConnection();

            connection.setRequestMethod("POST");
            connection.setRequestProperty(
                    "Content-Type", "application/json"
            );
            connection.setRequestProperty(
                    "ngrok-skip-browser-warning", "true"
            );
            connection.setDoOutput(true);
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(30000);

            JSONObject request = new JSONObject();
            request.put("phoneNumber", phone);
            request.put("amount", amount);

            try (OutputStream output = connection.getOutputStream()) {
                output.write(request.toString().getBytes("UTF-8"));
            }

            int responseCode = connection.getResponseCode();

            InputStream input = responseCode >= 200 && responseCode < 300
                    ? connection.getInputStream()
                    : connection.getErrorStream();

            StringBuilder response = new StringBuilder();

            if (input != null) {
                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(input)
                );

                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();
            }

            JSONObject result = new JSONObject(response.toString());

            String message = result.optString(
                    "CustomerMessage",
                    result.optString("message", "Payment request failed.")
            );

            boolean accepted = responseCode >= 200
                    && responseCode < 300
                    && "0".equals(result.optString("ResponseCode"));

            runOnUiThread(() -> {
                btnPay.setEnabled(true);

                if (accepted) {
                    tvPaymentStatus.setText(
                            "Payment request accepted. Awaiting confirmation."
                    );
                    Toast.makeText(
                            PaymentActivity.this,
                            message,
                            Toast.LENGTH_LONG
                    ).show();
                } else {
                    tvPaymentStatus.setText("Payment request failed.");
                    Toast.makeText(
                            PaymentActivity.this,
                            message,
                            Toast.LENGTH_LONG
                    ).show();
                }
            });

        } catch (Exception e) {
            runOnUiThread(() -> {
                btnPay.setEnabled(true);
                tvPaymentStatus.setText(
                        "Could not connect to payment server."
                );
                Toast.makeText(
                        PaymentActivity.this,
                        e.getMessage(),
                        Toast.LENGTH_LONG
                ).show();
            });

        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
