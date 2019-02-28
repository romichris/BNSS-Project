package com.example.igplussec;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import me.dm7.barcodescanner.core.ViewFinderView;

public class MainActivity extends AppCompatActivity {
    private Button buttonOTP, buttonSFTP;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        buttonOTP = (Button) findViewById(R.id.buttonOTP);
        buttonSFTP = (Button) findViewById(R.id.buttonSFTP);

        buttonOTP.setOnClickListener(new ViewFinderView.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Check if there's an OTP secret set, to decide where to redirect
                SharedPreferences prefs = getSharedPreferences("PREFS", 0);
                final String otps = prefs.getString("t1T0|<", "");

                if (otps.equals("")) {
                    AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
                    builder.setTitle("Setup Soft-Token");
                    builder.setPositiveButton("OK", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            Intent intent = new Intent(getApplicationContext(), OtpScanActivity.class);
                            startActivity(intent);
                            finish();
                        }
                    });
                    builder.setNeutralButton("Cancel", null);
                    builder.setMessage("Please scan the QRCode in order to set up your Soft-Token!");
                    AlertDialog alert = builder.create();
                    alert.show();
                } else {
                    Intent intent = new Intent(getApplicationContext(), OtpGenerateActivity.class);
                    startActivity(intent);
                    finish();
                }
            }
        });
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        // If the main activity was put on PAUSE reset view to splash and
        // enforce password authentication again!
        Intent intent = new Intent(getApplicationContext(), SplashScreenActivity.class);
        startActivity(intent);
        finish();
    }
}
