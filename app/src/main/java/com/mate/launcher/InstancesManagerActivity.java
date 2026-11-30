
package com.mate.launcher;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.graphics.Color;

import java.util.ArrayList;
import java.util.List;

public class InstancesManagerActivity extends Activity {

    private LinearLayout instancesContainer;
    private LinearLayout emptyInstances;
    private TextView instanceCount;
    private EditText searchInput;
    private Spinner filterSpinner;

    private final List<Instance> instances = new ArrayList<>();

    private static class Instance {
        String name;
        String version;
        String loader;

        Instance(String name, String version, String loader) {
            this.name = name;
            this.version = version;
            this.loader = loader;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_instances_manager);

        instancesContainer = findViewById(R.id.instancesContainer);
        emptyInstances = findViewById(R.id.emptyInstances);
        instanceCount = findViewById(R.id.instanceCount);
        searchInput = findViewById(R.id.instanceSearch);
        filterSpinner = findViewById(R.id.instanceFilter);

        String[] filters = {
                "All Instances",
                "Vanilla",
                "Fabric",
                "Forge",
                "NeoForge",
                "Quilt",
                "OptiFine"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                filters
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        filterSpinner.setAdapter(adapter);

        Button createButton = findViewById(R.id.createInstanceButton);
        createButton.setOnClickListener(v -> showCreateDialog());

        Button modpacksButton = findViewById(R.id.modpacksButton);
        modpacksButton.setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle("Modpacks")
                        .setMessage("Modpack installation will be added in the next development step.")
                        .setPositiveButton("OK", null)
                        .show()
        );

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start,
                                          int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start,
                                      int before, int count) {
                renderInstances();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        filterSpinner.setOnItemSelectedListener(
                new android.widget.AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(
                            android.widget.AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {
                        renderInstances();
                    }

                    @Override
                    public void onNothingSelected(
                            android.widget.AdapterView<?> parent) {}
                }
        );

        renderInstances();
    }

    private void showCreateDialog() {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(24, 12, 24, 8);

        EditText nameInput = new EditText(this);
        nameInput.setHint("Instance name");
        nameInput.setSingleLine(true);
        form.addView(nameInput);

        EditText versionInput = new EditText(this);
        versionInput.setHint("Minecraft version (e.g. 1.21.4)");
        versionInput.setSingleLine(true);
        form.addView(versionInput);

        TextView loaderLabel = new TextView(this);
        loaderLabel.setText("Mod Loader");
        loaderLabel.setTextSize(14);
        loaderLabel.setPadding(0, 16, 0, 6);
        form.addView(loaderLabel);

        String[] loaders = {
                "Vanilla",
                "Fabric",
                "Forge",
                "NeoForge",
                "Quilt",
                "OptiFine"
        };

        Spinner loaderSpinner = new Spinner(this);
        ArrayAdapter<String> loaderAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                loaders
        );
        loaderAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );
        loaderSpinner.setAdapter(loaderAdapter);
        form.addView(loaderSpinner);

        new AlertDialog.Builder(this)
                .setTitle("Create New Instance")
                .setView(form)
                .setNegativeButton("CANCEL", null)
                .setPositiveButton("CREATE", (dialog, which) -> {
                    String name = nameInput.getText().toString().trim();
                    String version = versionInput.getText().toString().trim();
                    String loader = loaderSpinner.getSelectedItem().toString();

                    if (name.isEmpty() || version.isEmpty()) {
                        new AlertDialog.Builder(this)
                                .setMessage("Enter an instance name and Minecraft version.")
                                .setPositiveButton("OK", null)
                                .show();
                        return;
                    }

                    instances.add(new Instance(name, version, loader));
                    renderInstances();
                })
                .show();
    }

    private void renderInstances() {
        instancesContainer.removeAllViews();

        String query = searchInput.getText().toString()
                .trim().toLowerCase();

        String selectedFilter = filterSpinner.getSelectedItem() == null
                ? "All Instances"
                : filterSpinner.getSelectedItem().toString();

        int visibleCount = 0;

        for (Instance instance : instances) {
            boolean matchesSearch =
                    instance.name.toLowerCase().contains(query)
                    || instance.version.toLowerCase().contains(query)
                    || instance.loader.toLowerCase().contains(query);

            boolean matchesFilter =
                    selectedFilter.equals("All Instances")
                    || instance.loader.equals(selectedFilter);

            if (matchesSearch && matchesFilter) {
                addInstanceCard(instance);
                visibleCount++;
            }
        }

        instanceCount.setText(instances.size() + " INSTANCES");

        emptyInstances.setVisibility(
                visibleCount == 0 ? View.VISIBLE : View.GONE
        );

        if (visibleCount == 0 && !instances.isEmpty()) {
            TextView noResults = new TextView(this);
            noResults.setText("No matching instances found");
            noResults.setTextColor(Color.LTGRAY);
            noResults.setGravity(Gravity.CENTER);
            noResults.setPadding(12, 24, 12, 24);
            instancesContainer.addView(noResults);
        }
    }

    private void addInstanceCard(Instance instance) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(16, 14, 16, 14);
        card.setBackgroundColor(Color.rgb(38, 38, 38));

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.setMargins(0, 8, 0, 8);
        card.setLayoutParams(cardParams);

        TextView title = new TextView(this);
        title.setText(instance.name);
        title.setTextColor(Color.WHITE);
        title.setTextSize(16);
        title.setTypeface(null, 1);
        card.addView(title);

        TextView details = new TextView(this);
        details.setText(instance.version + " • " + instance.loader);
        details.setTextColor(Color.LTGRAY);
        details.setTextSize(12);
        details.setPadding(0, 6, 0, 10);
        card.addView(details);

        Button playButton = new Button(this);
        playButton.setText("PLAY");
        playButton.setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle("Minecraft Engine")
                        .setMessage("This instance is not installed yet. Minecraft engine integration is coming next.")
                        .setPositiveButton("OK", null)
                        .show()
        );
        card.addView(playButton);

        instancesContainer.addView(card);
    }
}
