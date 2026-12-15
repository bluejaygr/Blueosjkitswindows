package app.blueos.desktop;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * Blue OS: a small app that opens the Windows desktop link in a full-screen web view.
 * It asks GitHub for the newest link (written by the "Windows desktop" workflow),
 * or you can paste a link yourself.
 */
public class MainActivity extends Activity {

    private static final String LINK_API =
            "https://api.github.com/repos/bluejaygr/Blueosjkitswindows/contents/current-link.txt";

    private SharedPreferences prefs;
    private LinearLayout home;
    private WebView web;
    private EditText input;
    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("blueos", MODE_PRIVATE);

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(0xFF0A0F1F);

        home = new LinearLayout(this);
        home.setOrientation(LinearLayout.VERTICAL);
        home.setGravity(Gravity.CENTER_HORIZONTAL);
        int pad = dp(32);
        home.setPadding(pad, pad, pad, pad);

        TextView title = new TextView(this);
        title.setText("Blue OS");
        title.setTextColor(Color.WHITE);
        title.setTextSize(36);
        title.setGravity(Gravity.CENTER);
        home.addView(title);

        TextView sub = new TextView(this);
        sub.setText("Open your Windows desktop from GitHub");
        sub.setTextColor(0xFFA7B2D4);
        sub.setTextSize(18);
        sub.setGravity(Gravity.CENTER);
        sub.setPadding(0, dp(8), 0, dp(24));
        home.addView(sub);

        input = new EditText(this);
        input.setHint("Desktop link (https://...)");
        input.setHintTextColor(0xFF8892B0);
        input.setTextColor(Color.WHITE);
        input.setSingleLine(true);
        input.setText(prefs.getString("link", ""));
        home.addView(input, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        Button fetch = new Button(this);
        fetch.setText("Get the newest link from GitHub");
        fetch.setOnClickListener(v -> fetchLink());
        home.addView(fetch);

        Button go = new Button(this);
        go.setText("Connect");
        go.setOnClickListener(v -> openDesktop(input.getText().toString().trim()));
        home.addView(go);

        status = new TextView(this);
        status.setTextColor(0xFFA7B2D4);
        status.setTextSize(16);
        status.setGravity(Gravity.CENTER);
        status.setPadding(0, dp(16), 0, 0);
        home.addView(status);

        web = new WebView(this);
        web.setVisibility(View.GONE);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        web.setWebViewClient(new WebViewClient());

        root.addView(home, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        root.addView(web, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        setContentView(root);

        fetchLink();
    }

    private void fetchLink() {
        status.setText("Looking for a running desktop...");
        new Thread(() -> {
            String result = null;
            String error = null;
            try {
                HttpURLConnection c = (HttpURLConnection) new URL(LINK_API).openConnection();
                c.setRequestProperty("Accept", "application/vnd.github.raw");
                c.setRequestProperty("User-Agent", "BlueOS-App");
                c.setConnectTimeout(8000);
                c.setReadTimeout(8000);
                int code = c.getResponseCode();
                if (code != 200) {
                    throw new IOException("GitHub answered " + code);
                }
                BufferedReader r = new BufferedReader(new InputStreamReader(c.getInputStream()));
                result = r.readLine();
                r.close();
            } catch (Exception e) {
                error = e.getMessage();
            }
            final String found = result;
            final String problem = error;
            runOnUiThread(() -> {
                if (problem != null) {
                    status.setText("Could not reach GitHub: " + problem);
                } else if (found != null && found.trim().startsWith("https://")) {
                    input.setText(found.trim());
                    status.setText("Found a desktop. Tap Connect.");
                } else {
                    status.setText("No desktop is running right now. Start one from the Actions tab on GitHub.");
                }
            });
        }).start();
    }

    private void openDesktop(String link) {
        if (!link.startsWith("https://")) {
            status.setText("The link has to start with https://");
            return;
        }
        prefs.edit().putString("link", link).apply();
        home.setVisibility(View.GONE);
        web.setVisibility(View.VISIBLE);
        web.loadUrl(link);
    }

    @Override
    public void onBackPressed() {
        if (web.getVisibility() == View.VISIBLE) {
            web.stopLoading();
            web.setVisibility(View.GONE);
            home.setVisibility(View.VISIBLE);
        } else {
            super.onBackPressed();
        }
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
