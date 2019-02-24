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

public class CreatePasswordActivity extends AppCompatActivity {
    private EditText enterPassword, confirmPassword;
    private Button buttonSave;

    private final int PASSWORD_MIN_LENGTH = 6;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_password);

        enterPassword = (EditText) findViewById(R.id.enterPassword);
        confirmPassword = (EditText) findViewById(R.id.confirmPassword);
        buttonSave = (Button) findViewById(R.id.buttonSave);

        // Compare the password field on button click
        buttonSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String passwd = enterPassword.getText().toString();
                String confirmPasswd = confirmPassword.getText().toString();

                if (passwd.equals("") || confirmPasswd.equals("")) {
                    passwordError("Empty password field!");
                } else if (passwd.equals(confirmPasswd)) {
                    if (passwd.length() < PASSWORD_MIN_LENGTH) {
                        // if passwords do match, but too short, just notify but don't reset
                        passwordError("Password is too short! (min. length 6)");
                    } else {
                        // Everything is OK, hash the password and store it in PREFS
                        MessageDigest md = null;
                        try {
                            // Generate sha-256 hash from raw text
                            md = MessageDigest.getInstance("SHA-256");
                            md.update(passwd.getBytes(StandardCharsets.UTF_8));
                            byte[] digest = md.digest();
                            String hash = String.format("%064x", new BigInteger(1, digest));

                            // Save password hash
                            SharedPreferences prefs = getSharedPreferences("PREFS",0);
                            SharedPreferences.Editor edit = prefs.edit();
                            edit.putString("J3ls20", hash);
                            edit.apply();

                            // Change to UnlockActivity
                            Intent intent = new Intent(getApplicationContext(),
                                                       UnlockActivity.class);
                            startActivity(intent);
                            finish();
                        } catch (NoSuchAlgorithmException e) {
                            // Should never happen with SHA-256
                            e.printStackTrace();
                            passwordError("Error during hashing!");
                            System.exit(-1);
                        }
                    }
                } else {
                    passwordError("Passwords doesn't match!");
                }
            }
        });
    }

    private void passwordError(String errorMsg) {
        Toast.makeText(CreatePasswordActivity.this, errorMsg, Toast.LENGTH_SHORT).show();
        confirmPassword.setText("");
    }
}
