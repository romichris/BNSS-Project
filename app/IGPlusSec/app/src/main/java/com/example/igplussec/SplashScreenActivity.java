package com.example.igplussec;

import android.content.SharedPreferences;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.os.Handler;
import android.content.Intent;
import android.view.Window;
import android.view.WindowManager;

/**
 * A simple Splach screen class that is used to drop the user
 * to either the password setting screen or to the unlock screen.
 *
 * On first time use the user is asked to set up a password (CreatePasswordActivity),
 * on any other use the user is asked to unlock the device by entering the password
 * (UnlockActivity).
 */
public class SplashScreenActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Hide title bar, make app full-screen
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                             WindowManager.LayoutParams.FLAG_FULLSCREEN);

        // Load layout
        setContentView(R.layout.activity_splash_screen);

        // Check if password is set
        SharedPreferences prefs = getSharedPreferences("PREFS", 0);
        final String passwd = prefs.getString("J3ls20", "");

        // Select next screen after a bit of delay...
        Handler h = new Handler();
        h.postDelayed(new Runnable() {
            @Override
            public void run() {
                Intent intent;

                if (passwd.equals("")) {
                    intent = new Intent(getApplicationContext(), CreatePasswordActivity.class);
                } else {
                    intent = new Intent(getApplicationContext(), UnlockActivity.class);
                }

                startActivity(intent);
                finish();
            }
        }, 2000);
    }
}
