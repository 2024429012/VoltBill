package com.myra.voltbill;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {

    private Button btnHomeNav;
    private Button btnHistoryNav;
    private Button btnAboutNav;

    private TextView tvGithubLink;

    // Add your actual GitHub repository URL here later
    private static final String GITHUB_URL = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        // Connect XML components
        btnHomeNav = findViewById(R.id.btnHomeNav);
        btnHistoryNav = findViewById(R.id.btnHistoryNav);
        btnAboutNav = findViewById(R.id.btnAboutNav);

        tvGithubLink = findViewById(R.id.tvGithubLink);

        // Home navigation
        btnHomeNav.setOnClickListener(v -> {
            Intent intent = new Intent(
                    AboutActivity.this,
                    MainActivity.class
            );

            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                    | Intent.FLAG_ACTIVITY_SINGLE_TOP);

            startActivity(intent);
            finish();
        });

        // History navigation
        btnHistoryNav.setOnClickListener(v -> {
            Intent intent = new Intent(
                    AboutActivity.this,
                    HistoryActivity.class
            );

            startActivity(intent);
            finish();
        });

        // About navigation
        btnAboutNav.setOnClickListener(v -> {
            // Already on About page
        });

        // GitHub repository link
        if (!GITHUB_URL.isEmpty()) {

            tvGithubLink.setText(GITHUB_URL);

            tvGithubLink.setOnClickListener(v -> {
                Intent intent = new Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse(GITHUB_URL)
                );

                startActivity(intent);
            });
        }
    }
}
