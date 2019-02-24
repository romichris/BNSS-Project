package com.example.igplussec;

import android.content.Intent;
import android.content.SharedPreferences;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class UnlockActivity extends AppCompatActivity {
    private EditText unlockPassword;
    private Button buttonUnlock;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_unlock);

        // Load saved password hash
        SharedPreferences prefs = getSharedPreferences("PREFS",0);
        final String savedHash = prefs.getString("J3ls20", "");
        // Just die horribly if password is unset but we still ended up on
        // this screen cuz that shouldn't happen...
        if (savedHash.equals("")) {
            passwordError("Something went horribly wrong...");
            System.exit(-2);
        }

        unlockPassword = (EditText) findViewById(R.id.unlockPassword);
        buttonUnlock = (Button) findViewById(R.id.buttonUnlock);

        buttonUnlock.setOnClickListener(new View.OnClickListener() {
            private int retries = 5;

            @Override
            public void onClick(View view) {
                MessageDigest md = null;
                try {
                    // Hash the entered password
                    md = MessageDigest.getInstance("SHA-256");
                    md.update(unlockPassword.getText()
                                            .toString()
                                            .getBytes(StandardCharsets.UTF_8));
                    byte[] digest = md.digest();
                    String hash = String.format("%064x", new BigInteger(1, digest));

                    // Select proper redirection if password matches, or
                    // we run out of tries.
                    Intent intent = null;
                    if (savedHash.equals(hash)) {
                        intent = new Intent(getApplicationContext(), MainActivity.class);
                    } else {
                        passwordError(String.format("Failed to unlock! (Retries: %d)", --retries));
                        if (retries == 0) {
                            // TODO: drop to locked screen
                            // intent = new Intent(getApplicationContext(), DeniedActivity.class);
                        }
                    }

                    if (intent != null) {
                        startActivity(intent);
                        finish();
                    }

                } catch (NoSuchAlgorithmException e) {
                    // Should never happen with SHA-256
                    e.printStackTrace();
                    passwordError("Error during hashing!");
                    System.exit(-1);
                }
            }
        });
    }

    private void passwordError(String errorMsg) {
        Toast.makeText(UnlockActivity.this, errorMsg, Toast.LENGTH_SHORT).show();
        unlockPassword.setText("");
    }
}
