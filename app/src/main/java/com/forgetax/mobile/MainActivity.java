package com.forgetax.mobile;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private WebView web;
    private TextView status;
    private String currentUrl = "https://www.receivesms.co/available-countries/";

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(12, 20, 35));
        getWindow().setNavigationBarColor(Color.rgb(12, 20, 35));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.rgb(12, 20, 35));

        TextView title = new TextView(this);
        title.setText("SMS PROVIDER FREE");
        title.setTextColor(Color.rgb(115, 220, 205));
        title.setTextSize(21);
        title.setGravity(Gravity.CENTER_VERTICAL);
        title.setPadding(18, 16, 18, 4);
        title.setTypeface(null, 1);
        root.addView(title, new LinearLayout.LayoutParams(-1, -2));

        TextView subtitle = new TextView(this);
        subtitle.setText("Hộp thư SMS công khai • Nhiều quốc gia • 0 đồng");
        subtitle.setTextColor(Color.rgb(190, 204, 220));
        subtitle.setTextSize(12);
        subtitle.setPadding(18, 0, 18, 12);
        root.addView(subtitle);

        LinearLayout buttons = new LinearLayout(this);
        buttons.setPadding(10, 4, 10, 6);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        addButton(buttons, "ReceiveSMS", v -> load("https://www.receivesms.co/available-countries/"));
        addButton(buttons, "SMSS.net", v -> load("https://smss.net/"));
        addButton(buttons, "SMS24", v -> load("https://sms24.me/en"));
        root.addView(buttons, new LinearLayout.LayoutParams(-1, -2));

        status = new TextView(this);
        status.setText("Đang mở danh sách số miễn phí...");
        status.setTextColor(Color.rgb(255, 210, 125));
        status.setTextSize(11);
        status.setPadding(14, 5, 14, 5);
        root.addView(status);

        web = new WebView(this);
        web.setBackgroundColor(Color.WHITE);
        WebSettings settings = web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setJavaScriptCanOpenWindowsAutomatically(false);
        web.setWebViewClient(new WebViewClient() {
            @Override public void onPageStarted(WebView view, String url, android.graphics.Bitmap icon) {
                currentUrl = url;
                status.setText("Đang tải hộp thư SMS...");
            }
            @Override public void onPageFinished(WebView view, String url) {
                currentUrl = url;
                status.setText("Đã tải • Chọn quốc gia và số trên trang bên dưới");
            }
            @Override public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return false;
            }
        });
        web.setWebChromeClient(new WebChromeClient());
        root.addView(web, new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout footer = new LinearLayout(this);
        footer.setPadding(8, 4, 8, 8);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        addButton(footer, "Quay lại", v -> { if (web.canGoBack()) web.goBack(); });
        addButton(footer, "Làm mới", v -> web.reload());
        addButton(footer, "Cảnh báo", v -> showWarning());
        root.addView(footer, new LinearLayout.LayoutParams(-1, -2));

        setContentView(root);
        if (state != null) web.restoreState(state); else load(currentUrl);
    }

    private void addButton(LinearLayout row, String label, View.OnClickListener action) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(10);
        b.setAllCaps(false);
        b.setTextColor(Color.WHITE);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(37, 67, 91)));
        b.setOnClickListener(action);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(44), 1);
        lp.setMargins(dp(3), 0, dp(3), 0);
        row.addView(b, lp);
    }

    private int dp(int value) {
        return (int)(value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private void load(String url) {
        currentUrl = url;
        web.loadUrl(url);
    }

    private void showWarning() {
        new android.app.AlertDialog.Builder(this)
            .setTitle("Lưu ý bảo mật")
            .setMessage("Đây là số điện thoại công khai, nhiều người có thể xem cùng một tin nhắn và mã OTP. Không dùng cho ngân hàng, ví tiền, email chính, khôi phục tài khoản hoặc thông tin riêng tư. Một số dịch vụ chặn số công khai; không đảm bảo OTP sẽ đến. Chỉ dùng cho thử nghiệm hợp pháp.")
            .setPositiveButton("Đã hiểu", null)
            .show();
    }

    @Override public void onBackPressed() {
        if (web != null && web.canGoBack()) web.goBack();
        else super.onBackPressed();
    }

    @Override protected void onSaveInstanceState(Bundle out) {
        if (web != null) web.saveState(out);
        super.onSaveInstanceState(out);
    }

    @Override protected void onDestroy() {
        if (web != null) web.destroy();
        super.onDestroy();
    }
}
