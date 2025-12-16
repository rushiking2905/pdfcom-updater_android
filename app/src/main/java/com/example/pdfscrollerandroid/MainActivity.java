package com.example.pdfscrollerandroid;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AdapterView;
import android.widget.Spinner;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.github.barteksc.pdfviewer.PDFView;

public class MainActivity extends AppCompatActivity {
    private PDFView pdfView;
    private Spinner speedSpinner;
    private float scrollSpeed = 1.0f;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        pdfView = findViewById(R.id.pdfView);
        speedSpinner = findViewById(R.id.speedSpinner);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item,
                new String[]{"0.5x", "0.7x", "1x", "1.5x", "2x","3x","4x","5"});
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        speedSpinner.setAdapter(adapter);

        speedSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                scrollSpeed = Float.parseFloat(parent.getItemAtPosition(position).toString().replace("x", ""));
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });

        findViewById(R.id.btnUpload).setOnClickListener(v -> pickPDF());

        // Check for updates (your AutoUpdateManager must be implemented)
        AutoUpdateManager.checkUpdate(this, "rushiking2905/pdfcom-updater_android");
    }

    private void pickPDF() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("application/pdf");
        startActivityForResult(intent, 100);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 100 && resultCode == RESULT_OK && data != null) {
            Uri pdfUri = data.getData();
            pdfView.fromUri(pdfUri)
                    .enableSwipe(false)
                    .enableDoubletap(true)
                    .enableAnnotationRendering(true)
                    .spacing(10)
                    .load();
            startAutoScroll();
        }
    }

    private void startAutoScroll() {
        Handler handler = new Handler();
        Runnable runnable = new Runnable() {
            @Override
            public void run() {
                pdfView.scrollBy(0, (int)(scrollSpeed * 5));
                pdfView.postDelayed(this, 50);
            }
        };
        handler.postDelayed(runnable, 50);
    }
}
