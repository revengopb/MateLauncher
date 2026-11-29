
package com.mate.launcher;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ModsManagerActivity extends Activity {

    private EditText searchInput;
    private Button searchButton;
    private ProgressBar loading;
    private TextView status;
    private LinearLayout results;

    private final ExecutorService executor =
        Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mods_manager);

        searchInput = findViewById(R.id.modSearchInput);
        searchButton = findViewById(R.id.modSearchButton);
        loading = findViewById(R.id.modLoading);
        status = findViewById(R.id.modStatus);
        results = findViewById(R.id.modResults);

        searchButton.setOnClickListener(v -> searchMods());
    }

    private void searchMods() {

        String query = searchInput.getText().toString().trim();

        results.removeAllViews();
        loading.setVisibility(View.VISIBLE);
        searchButton.setEnabled(false);
        status.setText("Searching Modrinth...");

        executor.execute(() -> {
            try {
                JSONArray mods = ModrinthApi.searchProjects(
                    query,
                    "mod",
                    20
                );

                runOnUiThread(() -> {
                    loading.setVisibility(View.GONE);
                    searchButton.setEnabled(true);

                    status.setText(
                        mods.length() + " mods found on Modrinth"
                    );

                    for (int i = 0; i < mods.length(); i++) {
                        addModCard(mods.optJSONObject(i));
                    }
                });

            } catch (Exception e) {
                runOnUiThread(() -> {
                    loading.setVisibility(View.GONE);
                    searchButton.setEnabled(true);
                    status.setText(
                        "Search failed: " + e.getMessage()
                    );
                });
            }
        });
    }

    private void addModCard(JSONObject mod) {

        if (mod == null) return;

        String title = mod.optString("title", "Unknown Mod");
        String description = mod.optString(
            "description", "No description available."
        );
        String projectId = mod.optString("project_id", "");
        long downloads = mod.optLong("downloads", 0);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(18, 16, 18, 16);
        card.setBackgroundColor(0xFF30263D);

        LinearLayout.LayoutParams cardParams =
            new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            );

        cardParams.setMargins(0, 8, 0, 8);
        card.setLayoutParams(cardParams);

        TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextColor(0xFFFFFFFF);
        titleView.setTextSize(18);
        titleView.setGravity(Gravity.CENTER_VERTICAL);

        TextView descriptionView = new TextView(this);
        descriptionView.setText(description);
        descriptionView.setTextColor(0xFFBDB5C9);
        descriptionView.setTextSize(13);
        descriptionView.setPadding(0, 8, 0, 8);

        TextView downloadsView = new TextView(this);
        downloadsView.setText(
            "Downloads: " + downloads + "   ID: " + projectId
        );
        downloadsView.setTextColor(0xFF55C94B);
        downloadsView.setTextSize(12);

        card.addView(titleView);
        card.addView(descriptionView);
        card.addView(downloadsView);

        results.addView(card);
    }

    @Override
    protected void onDestroy() {
        executor.shutdownNow();
        super.onDestroy();
    }
}
