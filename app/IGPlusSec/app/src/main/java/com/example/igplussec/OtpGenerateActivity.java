package com.example.igplussec;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.CountDownTimer;
import android.support.annotation.RequiresApi;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.eatthepath.otp.TimeBasedOneTimePasswordGenerator;

import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Date;
import java.util.concurrent.TimeUnit;

import javax.crypto.SecretKey;

public class OtpGenerateActivity extends AppCompatActivity {
    private CountDownTimer otpValidityInterval;
    private TextView textOTP;
    private ProgressBar countdownBar;

    private TimeBasedOneTimePasswordGenerator totpGen;

    private static final int REFRESH_INTERVAL = 60; // sec
    private static final int COUNTDOWN_INTERVAL = 1; // sec

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_otp_generate);

        try {
            totpGen = new TimeBasedOneTimePasswordGenerator(REFRESH_INTERVAL, TimeUnit.SECONDS);
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        }

        SharedPreferences prefs = getSharedPreferences("PREFS", 0);
        final String secret = prefs.getString("t1T0|<", "");
        final SecretKey secretKey = new SecretKey() {
            @Override
            public String getAlgorithm() {
                return null;
            }

            @Override
            public String getFormat() {
                return secret;
            }

            @Override
            public byte[] getEncoded() {
                return new byte[0];
            }
        };

        if (secret.equals("")) {
            Toast.makeText(OtpGenerateActivity.this, "DEAD", Toast.LENGTH_SHORT).show();
            System.exit(-1);
        }

        textOTP = (TextView) findViewById(R.id.textOTP);
        countdownBar = (ProgressBar) findViewById(R.id.countdownBar);
        countdownBar.setMax(REFRESH_INTERVAL - 1);

        updateSoftToken(secretKey);

        otpValidityInterval = new CountDownTimer(REFRESH_INTERVAL * 1000, COUNTDOWN_INTERVAL * 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                countdownBar.setProgress(countdownBar.getProgress()+COUNTDOWN_INTERVAL);
            }

            @Override
            public void onFinish() {
                updateSoftToken(secretKey);
                countdownBar.setProgress(0);
                otpValidityInterval.cancel();
                otpValidityInterval.start();
            }
        }.start();
    }

    private void updateSoftToken(SecretKey secretKey) {
        Date now = new Date();
        try {
            textOTP.setText(String.format("%06d", totpGen.generateOneTimePassword(secretKey, now)));
        } catch (InvalidKeyException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();

        if (otpValidityInterval != null) {
            otpValidityInterval.cancel();
        }

        Intent intent = new Intent(getApplicationContext(), MainActivity.class);
        startActivity(intent);
        finish();
    }
}
