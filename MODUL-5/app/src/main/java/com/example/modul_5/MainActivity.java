package com.example.modul_5;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    Button btnPaintCalculator, btnOpenBrowser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        applyInsets(findViewById(R.id.main));

        btnPaintCalculator = findViewById(R.id.btnPaintCalculator);
        btnOpenBrowser = findViewById(R.id.btnOpenBrowser);

        btnPaintCalculator.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Explicit intent untuk berpindah ke activity kalkulator.
                Intent intent = new Intent(MainActivity.this, PaintCalculatorActivity.class);
                startActivity(intent);
            }
        });

        btnOpenBrowser.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Implicit intent: sistem memilih aplikasi pembuka tautan.
                Intent intent = new Intent(Intent.ACTION_VIEW,
                        Uri.parse("https://www.wikihow.com/Paint-a-Room"));
                try {
                    startActivity(intent);
                } catch (ActivityNotFoundException exception) {
                    Toast.makeText(MainActivity.this, R.string.no_browser, Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    // Ruang aman untuk status bar, navigasi, dan keyboard.
    static void applyInsets(View root) {
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, windowInsets) -> {
            Insets bars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout());
            Insets keyboard = windowInsets.getInsets(WindowInsetsCompat.Type.ime());
            view.setPadding(bars.left, bars.top, bars.right, Math.max(bars.bottom, keyboard.bottom));
            return windowInsets;
        });
    }
}
