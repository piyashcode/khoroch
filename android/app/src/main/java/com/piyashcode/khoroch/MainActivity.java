package com.piyashcode.khoroch;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.Toast;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final String TAG = "Khoroch";
    private static final int SAVE_CSV_REQUEST = 1;
    private WebView webView;
    private byte[] pendingCsv;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        webView = new WebView(this);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setAllowFileAccessFromFileURLs(false);
        settings.setAllowUniversalAccessFromFileURLs(false);
        webView.addJavascriptInterface(new CsvBridge(), "Android");
        webView.loadUrl("file:///android_asset/index.html");
        setContentView(webView);
    }

    private final class CsvBridge {
        @JavascriptInterface
        public void saveCsv(String filename, String contents) {
            runOnUiThread(() -> createCsvDocument(filename, contents));
        }
    }

    private void createCsvDocument(String filename, String contents) {
        if (filename == null || contents == null) {
            Toast.makeText(this, "CSV export failed.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (pendingCsv != null) {
            Toast.makeText(this, "Finish the current export first.", Toast.LENGTH_SHORT).show();
            return;
        }

        pendingCsv = contents.getBytes(StandardCharsets.UTF_8);
        String safeName = filename.replaceAll("[^A-Za-z0-9._-]", "_");
        if (!safeName.toLowerCase(Locale.ROOT).endsWith(".csv")) {
            safeName += ".csv";
        }

        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("text/csv");
        intent.putExtra(Intent.EXTRA_TITLE, safeName);
        try {
            startActivityForResult(intent, SAVE_CSV_REQUEST);
        } catch (ActivityNotFoundException error) {
            pendingCsv = null;
            Log.e(TAG, "No document provider available for CSV export.", error);
            Toast.makeText(this, "No app is available to save the CSV.", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != SAVE_CSV_REQUEST) {
            return;
        }

        byte[] csv = pendingCsv;
        pendingCsv = null;
        if (resultCode != RESULT_OK || data == null || data.getData() == null || csv == null) {
            return;
        }

        Uri destination = data.getData();
        try (OutputStream output = getContentResolver().openOutputStream(destination)) {
            if (output == null) {
                Toast.makeText(this, "Could not open the selected file.", Toast.LENGTH_LONG).show();
                return;
            }
            output.write(csv);
            Toast.makeText(this, "CSV saved.", Toast.LENGTH_SHORT).show();
        } catch (IOException | SecurityException error) {
            Log.e(TAG, "Could not write CSV file.", error);
            Toast.makeText(this, "Could not save the CSV file.", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {
        pendingCsv = null;
        if (webView != null) {
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }
}
