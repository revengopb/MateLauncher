package com.mate.launcher;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {

    private final int PURPLE = Color.rgb(145, 75, 255);
    private final int BACKGROUND = Color.rgb(18, 12, 30);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(28, 28, 28, 28);
        layout.setBackgroundColor(BACKGROUND);

        TextView title = new TextView(this);
        title.setText("MateLauncher");
        title.setTextColor(Color.WHITE);
        title.setTextSize(30);
        title.setGravity(Gravity.CENTER);

        TextView subtitle = new TextView(this);
        subtitle.setText("Welcome to MateClient");
        subtitle.setTextColor(Color.LTGRAY);
        subtitle.setTextSize(16);
        subtitle.setGravity(Gravity.CENTER);

        Button play = new Button(this);
        play.setText("PLAY");
        play.setTextColor(Color.WHITE);
        play.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(PURPLE)
        );

        Button accounts = new Button(this);
        accounts.setText("Add Account");

        Button settings = new Button(this);
        settings.setText("Settings");

        layout.addView(title);
        layout.addView(subtitle);
        layout.addView(play);
        layout.addView(accounts);
        layout.addView(settings);

        setContentView(layout);
    }
}
