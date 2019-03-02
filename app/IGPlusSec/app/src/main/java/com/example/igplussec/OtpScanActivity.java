package com.example.igplussec;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.support.v4.app.ActivityCompat;
import android.support.v4.content.ContextCompat;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;

import com.google.zxing.Result;


import me.dm7.barcodescanner.zxing.ZXingScannerView;

import static android.Manifest.permission.CAMERA;

public class OtpScanActivity extends AppCompatActivity implements ZXingScannerView.ResultHandler {
    private static final int REQUEST_CAMERA = 1;
    private ZXingScannerView scannerView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        scannerView = new ZXingScannerView(this);
        setContentView(scannerView);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (!checkPermission()) {
                requestPermission();
            }
        }

        //scannerView.startCamera();
    }

    private boolean checkPermission() {
        return (ContextCompat.checkSelfPermission(this, CAMERA)
                == PackageManager.PERMISSION_GRANTED);
    }

    private void requestPermission() {
        ActivityCompat.requestPermissions(this, new String[]{CAMERA}, REQUEST_CAMERA);

    }

    @Override
    public void onResume() {
        super.onResume();
        if (scannerView == null) {
            scannerView = new ZXingScannerView(this);
            setContentView(scannerView);
        }
        scannerView.setResultHandler(this);
        scannerView.startCamera();
    }

    @Override
    public void onPause() {
        super.onPause();
        scannerView.stopCamera();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        scannerView.stopCamera();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        scannerView.stopCamera();

        Intent intent = new Intent(getApplicationContext(), MainActivity.class);
        startActivity(intent);
        finish();
    }

    @Override
    public void handleResult(Result rawResult) {
        String scanResult = rawResult.getText();
        String secret = extractSecret(scanResult);

        SharedPreferences prefs = getSharedPreferences("PREFS", 0);
        SharedPreferences.Editor edit = prefs.edit();

        edit.putString("t1T0|<", secret);
        edit.apply();

        Intent intent = new Intent(getApplicationContext(), OtpGenerateActivity.class);
        startActivity(intent);
        finish();
    }

    private String extractSecret(String result) {
        // +7 to offset from the start of the pattern to after '='
        int secretStart = result.indexOf("secret=") + 7;
        int secretEnd = result.indexOf('&', secretStart);

        return result.substring(secretStart, secretEnd);
    }
}
