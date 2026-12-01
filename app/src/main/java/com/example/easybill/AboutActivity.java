package com.example.easybill;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_about);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        TextView website = findViewById(R.id.websiteLink);
        String url = getString(R.string.github_url);
        website.setText(url);
        website.setOnClickListener(v -> {
            if (url.contains("YOUR_USERNAME")) {
                Toast.makeText(this, "Replace github_url in strings.xml with your repository URL first.", Toast.LENGTH_LONG).show();
                return;
            }
            try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); }
            catch (ActivityNotFoundException e) {
                Toast.makeText(this, "No browser is available.", Toast.LENGTH_SHORT).show();
            }
        });
    }
    @Override public boolean onSupportNavigateUp() { finish(); return true; }
}