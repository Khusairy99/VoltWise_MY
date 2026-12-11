package com.example.voltwisemy;

import android.os.Bundle;
import android.text.util.Linkify;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        ImageButton btnBack = findViewById(R.id.btnBackFromAbout);
        btnBack.setOnClickListener(v -> finish());

        TextView tvGithubUrl = findViewById(R.id.tvGithubUrl);
        Linkify.addLinks(tvGithubUrl, Linkify.WEB_URLS);
    }
}