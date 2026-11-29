package com.mate.launcher;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {

    private Spinner versionSpinner;
    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();
    private final Handler mainHandler =
            new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        versionSpinner = findViewById(R.id.versionSpinner);

        Button playButton = findViewById(R.id.playButton);
        Button accountButton = findViewById(R.id.accountButton);
        Button modsButton = findViewById(R.id.modsButton);
        Button settingsButton = findViewById(R.id.settingsButton);

        loadVersions();

        playButton.setOnClickListener(v ->
                Toast.makeText(this,
                        "Minecraft launch integration is coming next!",
                        Toast.LENGTH_SHORT).show()
        );

        accountButton.setOnClickListener(v ->
                Toast.makeText(this,
                        "Account manager is coming soon!",
                        Toast.LENGTH_SHORT).show()
        );

        modsButton.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    ModsManagerActivity.class
            );
            startActivity(intent);
        });

        settingsButton.setOnClickListener(v ->
                Toast.makeText(this,
                        "Settings are coming soon!",
                        Toast.LENGTH_SHORT).show()
        );
    }

    private void loadVersions() {
        executor.execute(() -> {
            try {
                List<String> versions =
                        VersionManager.getSupportedVersions();

                mainHandler.post(() -> {
                    if (isFinishing() || isDestroyed()) return;

                    ArrayAdapter<String> adapter =
                            new ArrayAdapter<>(
                                    this,
                                    android.R.layout.simple_spinner_item,
                                    versions
                            );

                    adapter.setDropDownViewResource(
                            android.R.layout.simple_spinner_dropdown_item
                    );

                    versionSpinner.setAdapter(adapter);
                });

            } catch (Exception e) {
                mainHandler.post(() -> {
                    if (isFinishing() || isDestroyed()) return;

                    Toast.makeText(
                            this,
                            "Could not load Minecraft versions. Check internet.",
                            Toast.LENGTH_LONG
                    ).show();
                });
            }
        });
    }

    @Override
    protected void onDestroy() {
        executor.shutdownNow();
        super.onDestroy();
    }
}
