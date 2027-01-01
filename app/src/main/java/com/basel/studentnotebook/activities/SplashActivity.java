package com.basel.studentnotebook.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.basel.studentnotebook.R;

public class SplashActivity extends AppCompatActivity {

    Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                openNextScreen();
            }
        }, 2000);
    }

    private void openNextScreen() {
        SharedPreferences sharedPreferences = getSharedPreferences("user", MODE_PRIVATE);
        Intent intent;
        if (sharedPreferences.getBoolean("logged", false)) {
            intent = new Intent(SplashActivity.this, MainActivity.class);
        } else if (!sharedPreferences.getString("username", "").equals("")) {
            intent = new Intent(SplashActivity.this, LoginActivity.class);
        } else {
            intent = new Intent(SplashActivity.this, RegisterActivity.class);
        }
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
    }
}
