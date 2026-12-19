package com.craftlauncher;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final int PICK_ADDON = 101;
    private static final int PICK_SKIN = 102;
    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(28, 36, 28, 28);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setBackgroundColor(0xFF101820);

        TextView title = new TextView(this);
        title.setText("Craft Launcher");
        title.setTextSize(28);
        title.setTextColor(0xFFFFFFFF);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 12, 0, 10);
        root.addView(title, matchWrap());

        TextView subtitle = new TextView(this);
        subtitle.setText("Your Minecraft companion");
        subtitle.setTextSize(16);
        subtitle.setTextColor(0xFFB9C7D5);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 0, 0, 26);
        root.addView(subtitle, matchWrap());

        Button launch = makeButton("Open Minecraft");
        launch.setOnClickListener(v -> openMinecraft());
        root.addView(launch, buttonParams());

        Button addon = makeButton("Choose .mcpack / .mcaddon");
        addon.setOnClickListener(v -> chooseFile(PICK_ADDON,
                new String[]{"application/octet-stream", "*/*"}));
        root.addView(addon, buttonParams());

        Button skin = makeButton("Choose PNG skin");
        skin.setOnClickListener(v -> chooseFile(PICK_SKIN, new String[]{"image/png"}));
        root.addView(skin, buttonParams());

        Button settings = makeButton("Settings");
        settings.setOnClickListener(v -> showInfo(
                "Settings",
                "This starter version uses Android's file picker and does not change Minecraft settings."));
        root.addView(settings, buttonParams());

        Button help = makeButton("Help");
        help.setOnClickListener(v -> showInfo(
                "How to use",
                "1. Install the official Minecraft app.\n\n" +
                "2. Choose a .mcpack or .mcaddon file, or a PNG skin.\n\n" +
                "3. If Android offers Minecraft as an app to open the file, select it. " +
                "Import support depends on your Minecraft and Android versions."));
        root.addView(help, buttonParams());

        status = new TextView(this);
        status.setText("Ready");
        status.setTextSize(14);
        status.setTextColor(0xFFB9C7D5);
        status.setGravity(Gravity.CENTER);
        status.setPadding(0, 22, 0, 0);
        root.addView(status, matchWrap());

        setContentView(root);
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
    }

    private LinearLayout.LayoutParams buttonParams() {
        LinearLayout.LayoutParams params = matchWrap();
        params.topMargin = 12;
        params.height = dp(52);
        return params;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private Button makeButton(String label) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextSize(15);
        button.setAllCaps(false);
        return button;
    }

    private void openMinecraft() {
        Intent launchIntent = getPackageManager()
                .getLaunchIntentForPackage("com.mojang.minecraftpe");
        if (launchIntent == null) {
            Toast.makeText(this,
                    "Minecraft was not found. Install the official Minecraft app first.",
                    Toast.LENGTH_LONG).show();
            return;
        }
        startActivity(launchIntent);
    }

    private void chooseFile(int requestCode, String[] mimeTypes) {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        intent.putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivityForResult(intent, requestCode);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode != RESULT_OK || data == null || data.getData() == null) {
            return;
        }

        Uri uri = data.getData();
        // The temporary read permission is passed to the app selected below.
        String label = requestCode == PICK_SKIN ? "PNG skin" : "Minecraft add-on";
        status.setText("Selected " + label + ": " + uri.getLastPathSegment());

        Intent open = new Intent(Intent.ACTION_VIEW);
        open.setDataAndType(uri, requestCode == PICK_SKIN ? "image/png" : "*/*");
        open.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

        try {
            startActivity(Intent.createChooser(open, "Open with"));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this,
                    "No app is available to open this file. Try opening it from Minecraft.",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void showInfo(String title, String message) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }
}
