
package com.vira.usbbridge;

import android.app.Activity;
import android.os.Bundle;
import android.content.Context;
import android.content.Intent;
import android.hardware.usb.UsbManager;
import android.net.Uri;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.graphics.Color;
import android.graphics.Typeface;

public class MainActivity extends Activity {

    private LinearLayout root;
    private TextView status;
    private static final int PICK_FILE = 101;

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        buildUi();
        refreshUsbStatus();
    }

    private int dp(float v) {
        return (int) (v * getResources()
                .getDisplayMetrics().density + 0.5f);
    }

    private TextView text(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setPadding(dp(14), dp(10), dp(14), dp(10));
        return t;
    }

    private void buildUi() {

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(24), dp(18), dp(18));
        root.setBackgroundColor(Color.rgb(9, 10, 16));

        TextView title = text(
                "VIRA USB Bridge", 25, Color.WHITE);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        root.addView(title);

        root.addView(text(
                "USB diagnostics • File access",
                13, Color.LTGRAY));

        status = text(
                "در حال بررسی USB...", 16, Color.WHITE);

        status.setBackgroundColor(Color.rgb(28, 31, 43));
        status.setPadding(dp(16), dp(18), dp(16), dp(18));

        LinearLayout.LayoutParams sp =
                new LinearLayout.LayoutParams(-1, -2);
        sp.topMargin = dp(22);
        root.addView(status, sp);

        Button refresh = button("بررسی دوباره اتصال USB");
        refresh.setOnClickListener(v -> refreshUsbStatus());

        Button browse = button("انتخاب فایل از حافظه گوشی");
        browse.setOnClickListener(v -> openPicker());

        Button info = button("راهنمای اتصال به تلویزیون");
        info.setOnClickListener(v -> showInfo());

        TextView note = text(
                "نسخه آزمایشی ۱٫۰\n\n" +
                "این برنامه می‌تواند فایل‌های گوشی را برای " +
                "انتخاب و بررسی در اختیار شما بگذارد؛ اما " +
                "به‌تنهایی گوشی را به USB Mass Storage " +
                "واقعی تبدیل نمی‌کند.\n\n" +
                "این قابلیت به پشتیبانی USB Gadget در " +
                "رام و کرنل دستگاه نیاز دارد.",
                13, Color.rgb(190, 195, 210));

        LinearLayout.LayoutParams np =
                new LinearLayout.LayoutParams(-1, -2);
        np.topMargin = dp(18);
        root.addView(note, np);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(root);
        setContentView(scroll);
    }

    private Button button(String label) {

        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(Color.WHITE);
        b.setAllCaps(false);

        b.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                        Color.rgb(65, 72, 110)));

        LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = dp(12);

        root.addView(b, p);
        return b;
    }

    private void refreshUsbStatus() {

        UsbManager manager =
                (UsbManager) getSystemService(Context.USB_SERVICE);

        boolean host = getPackageManager()
                .hasSystemFeature("android.hardware.usb.host");

        int count = manager.getDeviceList().size();

        status.setText(
                "USB Host: " +
                (host ? "پشتیبانی می‌شود" : "شناسایی نشد") +
                "\nدستگاه USB متصل به گوشی: " + count +
                "\n\nتوجه: این بررسی، قابلیت USB Gadget " +
                "یا Mass Storage را تأیید نمی‌کند."
        );
    }

    private void openPicker() {

        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("*/*");

        startActivityForResult(i, PICK_FILE);
    }

    @Override
    protected void onActivityResult(
            int requestCode, int resultCode, Intent data) {

        super.onActivityResult(
                requestCode, resultCode, data);

        if (requestCode == PICK_FILE &&
                resultCode == RESULT_OK &&
                data != null) {

            Uri uri = data.getData();

            if (uri != null) {
                status.setText(
                        "فایل انتخاب شد:\n" +
                        uri.getLastPathSegment() +
                        "\n\nاین نسخه هنوز فایل را از طریق " +
                        "USB به تلویزیون ارائه نمی‌کند."
                );
            }
        }
    }

    private void showInfo() {

        status.setText(
                "تلویزیون Samsung UA32EH4003W " +
                "از USB برای پخش رسانه استفاده می‌کند.\n\n" +
                "اتصال گوشی با حالت MTP معمولاً به‌عنوان " +
                "فلش شناسایی نمی‌شود.\n\n" +
                "برای شبیه‌سازی MSC واقعی، باید پشتیبانی " +
                "سطح پایین USB Gadget در گوشی بررسی شود."
        );
    }
}
