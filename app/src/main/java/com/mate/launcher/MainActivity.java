package com.mate.launcher;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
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

    private static final int REQUEST_JAR = 101;
    private static final int REQUEST_GAME_DIRECTORY = 102;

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
        Button wikiButton = findViewById(R.id.accountButton);
        Button discordButton = findViewById(R.id.modsButton);
        Button controlsButton = findViewById(R.id.settingsButton);
        Button instancesButton = findViewById(R.id.instancesButton);

        Button executeJarButton = findViewById(R.id.executeJarButton);
        Button shareLogButton = findViewById(R.id.shareLogButton);
        Button gameDirectoryButton =
                findViewById(R.id.gameDirectoryButton);

        loadVersions();

        // Minecraft Play
        playButton.setOnClickListener(v ->
                Toast.makeText(this,
                        "Minecraft launch integration is coming next!",
                        Toast.LENGTH_SHORT).show()
        );

        // Wiki
        wikiButton.setOnClickListener(v -> openWiki());

        // Discord
        discordButton.setOnClickListener(v ->
                Toast.makeText(this,
                        "Discord invite link will be added soon!",
                        Toast.LENGTH_SHORT).show()
        );

        // Custom Controls
        controlsButton.setOnClickListener(v ->
                Toast.makeText(this,
                        "Custom Controls are coming soon!",
                        Toast.LENGTH_SHORT).show()
        );

        // Instances Manager
        instancesButton.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    InstancesManagerActivity.class
            );
            startActivity(intent);
        });

        // Execute JAR
        executeJarButton.setOnClickListener(v -> chooseJar());

        // Share Log
        shareLogButton.setOnClickListener(v ->
                Toast.makeText(this,
                        "Log sharing integration is coming next!",
                        Toast.LENGTH_SHORT).show()
        );

        // Game Directory
        gameDirectoryButton.setOnClickListener(v ->
                openGameDirectoryPicker()
        );
    }

    private void openWiki() {
        try {
            Intent intent = new Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://minecraft.wiki/")
            );
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this,
                    "Could not open Minecraft Wiki.",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void chooseJar() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("application/java-archive");
        intent.addCategory(Intent.CATEGORY_OPENABLE);

        try {
            startActivityForResult(intent, REQUEST_JAR);
        } catch (Exception e) {
            Toast.makeText(this,
                    "Could not open file picker.",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void openGameDirectoryPicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);

        try {
            startActivityForResult(
                    intent,
                    REQUEST_GAME_DIRECTORY
            );
        } catch (Exception e) {
            Toast.makeText(this,
                    "Could not open folder picker.",
                    Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(
            int requestCode,
            int resultCode,
            Intent data
    ) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode != RESULT_OK || data == null) {
            return;
        }

        Uri selectedUri = data.getData();

        if (selectedUri == null) {
            return;
        }

        if (requestCode == REQUEST_JAR) {
            Toast.makeText(this,
                    "JAR selected. Runtime integration is required to execute it.",
                    Toast.LENGTH_LONG).show();
        }

        if (requestCode == REQUEST_GAME_DIRECTORY) {
            Toast.makeText(this,
                    "Game folder selected.",
                    Toast.LENGTH_SHORT).show();
        }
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
