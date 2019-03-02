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

import static com.example.igplussec.Base32String.*;

public class OtpGenerateActivity extends AppCompatActivity {
    private CountDownTimer otpValidityInterval;
    private TextView textOTP;
    private ProgressBar countdownBar;

    private TimeBasedOneTimePasswordGenerator totpGen;
    private SecretKey secretKey;

    private static final String DEFAULT_ALGORITHM = "HmacSHA256";
    private static final int REFRESH_INTERVAL = 30; // sec
    private static final int COUNTDOWN_INTERVAL = 1; // sec

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_otp_generate);

        SharedPreferences prefs = getSharedPreferences("PREFS", 0);
        final String secret = prefs.getString("t1T0|<", "");

        if (secret.equals("")) {
            Toast.makeText(OtpGenerateActivity.this, "DEAD", Toast.LENGTH_SHORT).show();
            System.exit(-1);
        }

        try {
            secretKey = new SecretKey() {
                final byte[] decoded = decode(secret);

                @Override
                public String getAlgorithm() {
                    return DEFAULT_ALGORITHM;
                }

                @Override
                public String getFormat() {
                    return null;
                }

                @Override
                public byte[] getEncoded() {
                    return decoded;
                }
            };
        } catch (DecodingException e) {
            e.printStackTrace();
        }

        try {
            totpGen = new TimeBasedOneTimePasswordGenerator(REFRESH_INTERVAL,
                                                            TimeUnit.SECONDS, 6, DEFAULT_ALGORITHM);
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        }

        textOTP = (TextView) findViewById(R.id.textOTP);
        countdownBar = (ProgressBar) findViewById(R.id.countdownBar);
        countdownBar.setMax(REFRESH_INTERVAL - 1);

        updateSoftToken();

        otpValidityInterval = new CountDownTimer(REFRESH_INTERVAL * 1000, COUNTDOWN_INTERVAL * 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                countdownBar.setProgress(countdownBar.getProgress()+COUNTDOWN_INTERVAL);
            }

            @Override
            public void onFinish() {
                updateSoftToken();
                countdownBar.setProgress(0);
                otpValidityInterval.cancel();
                otpValidityInterval.start();
            }
        }.start();
    }

    private void updateSoftToken() {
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
