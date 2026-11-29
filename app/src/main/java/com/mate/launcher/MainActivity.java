
package com.mate.launcher;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

        Button playButton = findViewById(R.id.playButton);
        Button accountButton = findViewById(R.id.accountButton);
        Button modsButton = findViewById(R.id.modsButton);
        Button settingsButton = findViewById(R.id.settingsButton);

        playButton.setOnClickListener(v ->
            Toast.makeText(this,
                "MateClient is coming soon!",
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
}
