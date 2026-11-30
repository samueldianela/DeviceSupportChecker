package com.example.devicechecker;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.os.Bundle;
import android.text.method.ScrollingMovementMethod;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class MainActivity extends Activity {

    private static final String REPO = "BuSung-dev/Root-My-Galaxy";
    private static final String MGR_DETECT =
            "MGR=unknown; "
                    + "if [ -d /data/adb/magisk ] || [ -x /data/adb/magisk/magisk ]; then MGR=Magisk; fi; "
                    + "KS=; "
                    + "if [ -x /data/adb/ksud ]; then KS=/data/adb/ksud; "
                    + "elif [ -x /data/adb/ksu/bin/ksud ]; then KS=/data/adb/ksu/bin/ksud; fi; "
                    + "if [ -n \"$KS\" ]; then V=$($KS --version 2>/dev/null); "
                    + "case \"$V\" in *Next*|*next*) MGR=KernelSU_Next;; *) MGR=KernelSU;; esac; fi; "
                    + "if [ -x /data/adb/apd ] || [ -d /data/adb/ap ]; then MGR=APatch; fi; ";
    private static final String[][] KNOWN = {
            {"S918B", "Galaxy S23 Ultra", "86"},
            {"S911B", "Galaxy S23", "63"},
            {"S25 FE", "Galaxy S25 FE", "465"},
            {"S921B", "Galaxy S24", "796"},
            {"S928B", "Galaxy S24 Ultra", "800"},
            {"A55", "Galaxy A55", "580"},
            {"A066B", "Galaxy A06 5G", "712"},
            {"S21+", "Galaxy S21 Plus", "354"},
            {"G970U1", "Galaxy S10e", "348"},
            {"A556E", "Galaxy A556E", "679"},
            {"TAB S10 FE", "Galaxy Tab S10 FE", "627"},
            {"A25 5G", "Galaxy A25 5G", "566"},
            {"A366B", "Galaxy A36 5G", "377"},
            {"FOLD 7", "Galaxy Fold 7", "346"},
            {"TAB A9+", "Galaxy Tab A9+", "709"}
    };

    private TextView statusText;
    private TextView matchesText;
    private TextView logText;
    private boolean busy;
    private String report = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        statusText = findViewById(R.id.statusText);
        matchesText = findViewById(R.id.matchesText);
        logText = findViewById(R.id.logText);
        logText.setMovementMethod(new ScrollingMovementMethod());

        findViewById(R.id.checkButton).setOnClickListener(view -> refresh());
        findViewById(R.id.clearButton).setOnClickListener(view -> logText.setText(""));
        findViewById(R.id.copyButton).setOnClickListener(view -> {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
            if (clipboard != null && !report.isEmpty()) {
                clipboard.setPrimaryClip(ClipData.newPlainText("device report", report));
                log("Report copied");
            }
        });

        refresh();
    }

    private void log(String message) {
        String time = new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date());
        logText.append("[" + time + "] " + message + "\n");
    }

    private void refresh() {
        if (busy) {
            return;
        }
        busy = true;
        findViewById(R.id.checkButton).setEnabled(false);

        new Thread(() -> {
            RootShell.Result rootCheck = RootShell.run("id -u", true);
            boolean hasRoot = rootCheck.ok() && "0".equals(rootCheck.out.trim());

            String script = MGR_DETECT
                    + "echo MGR:$MGR; "
                    + "echo UID:$(id -u); "
                    + "echo MODEL:$(getprop ro.product.model); "
                    + "echo PRODUCT:$(getprop ro.product.name); "
                    + "echo BRAND:$(getprop ro.product.brand); "
                    + "echo FIRMWARE:$(getprop ro.build.display.id); "
                    + "echo RELEASE:$(getprop ro.build.version.release); "
                    + "echo SDK:$(getprop ro.build.version.sdk); "
                    + "echo ONEUI:$(getprop ro.build.version.oneui); "
                    + "echo PATCH:$(getprop ro.build.version.security_patch); "
                    + "echo BL:$(getprop ro.boot.bootloader); "
                    + "echo BLR:$(getprop ro.bootloader); "
                    + "echo KERNEL:$(uname -r); "
                    + "echo REGION:$(getprop ro.product.country.region); "
                    + "echo RESETPROP:$(command -v resetprop || echo missing)";
            RootShell.Result props = RootShell.run(script, hasRoot);
            if (!props.ok() && !hasRoot) {
                props = RootShell.run(script, false);
            }
            Map<String, String> values = parse(props.out);

            String bootloader = value(values, "BL", "");
            if (bootloader.equals("?")) {
                bootloader = value(values, "BLR", "?");
            }
            String status = "Root: " + (hasRoot ? "yes" : "NO - grant root for full details") + "\n"
                    + "Root manager: " + value(values, "MGR", "unknown").replace('_', ' ') + "\n"
                    + "Model: " + value(values, "MODEL", "?") + "\n"
                    + "Product: " + value(values, "PRODUCT", "?") + "\n"
                    + "Brand: " + value(values, "BRAND", "?") + "\n"
                    + "Firmware: " + value(values, "FIRMWARE", "?") + "\n"
                    + "One UI: " + value(values, "ONEUI", "?") + "\n"
                    + "Android: " + value(values, "RELEASE", "?") + " (SDK " + value(values, "SDK", "?") + ")\n"
                    + "Security patch: " + value(values, "PATCH", "?") + "\n"
                    + "Bootloader binary: " + bootloader + "\n"
                    + "Kernel: " + value(values, "KERNEL", "?") + "\n"
                    + "Region: " + value(values, "REGION", "?") + "\n"
                    + "resetprop: " + value(values, "RESETPROP", "missing");

            StringBuilder matches = new StringBuilder();
            StringBuilder matchesWithUrls = new StringBuilder();
            String device = (value(values, "MODEL", "") + " "
                    + value(values, "PRODUCT", "") + " "
                    + value(values, "FIRMWARE", "")).toUpperCase(Locale.US);
            for (String[] entry : KNOWN) {
                if (device.contains(entry[0].toUpperCase(Locale.US))) {
                    matches.append(entry[1]).append(" - issue #").append(entry[2]).append('\n');
                    matchesWithUrls.append(entry[1]).append(" - ")
                            .append(issueUrl(entry[2])).append('\n');
                }
            }
            if (matches.length() == 0) {
                matches.append("No matching community request found.\n");
                matchesWithUrls.append("No matching community request found.\n");
            }
            final String finalStatus = status;
            final String finalMatches = matches.toString();
            final String finalReport = status + "\nCommunity matches:\n" + matchesWithUrls;

            runOnUiThread(() -> {
                statusText.setText(finalStatus);
                matchesText.setText(finalMatches);
                report = finalReport;
                busy = false;
                findViewById(R.id.checkButton).setEnabled(true);
                log("Device checked (root=" + hasRoot + ")");
            });
        }, "check").start();
    }

    private static String issueUrl(String number) {
        return "https://github.com/" + REPO + "/issues/" + number;
    }

    private static Map<String, String> parse(String output) {
        Map<String, String> values = new HashMap<>();
        for (String line : output.split("\\R")) {
            int colon = line.indexOf(':');
            if (colon > 0) {
                values.put(line.substring(0, colon).trim(), line.substring(colon + 1).trim());
            }
        }
        return values;
    }

    private static String value(Map<String, String> values, String key, String fallback) {
        String found = values.get(key);
        return found == null || found.isEmpty() ? fallback : found;
    }
}
