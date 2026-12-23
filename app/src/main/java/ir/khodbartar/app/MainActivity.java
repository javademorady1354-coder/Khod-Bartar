package ir.khodbartar.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class MainActivity extends Activity {
    private final int ink = Color.rgb(28, 48, 44);
    private final int green = Color.rgb(28, 91, 73);
    private final int gold = Color.rgb(221, 177, 91);
    private final int paper = Color.rgb(247, 247, 241);
    private LinearLayout root;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(green);
        getWindow().setNavigationBarColor(ink);
        showHome();
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        return d;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.RIGHT);
        t.setTextDirection(View.TEXT_DIRECTION_RTL);
        t.setTypeface(Typeface.create("sans-serif", bold ? Typeface.BOLD : Typeface.NORMAL));
        t.setLineSpacing(5, 1f);
        return t;
    }

    private void base(String title) {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(22, 24, 22, 28);
        root.setBackgroundColor(paper);
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        scroll.addView(root);
        setContentView(scroll);
        TextView heading = text(title, 25, ink, true);
        heading.setGravity(Gravity.CENTER);
        root.addView(heading, new LinearLayout.LayoutParams(-1, -2));
    }

    private void gap(int h) {
        View v = new View(this);
        root.addView(v, new LinearLayout.LayoutParams(1, h));
    }

    private void paragraph(String value, int size) {
        TextView t = text(value, size, ink, false);
        root.addView(t, new LinearLayout.LayoutParams(-1, -2));
        gap(10);
    }

    private void card(String title, String subtitle, int color, Runnable action) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(18, 18, 18, 18);
        box.setBackground(shape(Color.WHITE, 24));
        box.setElevation(3);
        box.setClickable(true);
        box.setFocusable(true);
        TextView a = text(title, 19, color, true);
        TextView b = text(subtitle, 14, Color.DKGRAY, false);
        box.addView(a);
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-1, -2);
        bp.topMargin = 8;
        box.addView(b, bp);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.bottomMargin = 14;
        root.addView(box, p);
        box.setOnClickListener(v -> action.run());
    }

    private void button(String label, Runnable action) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(Color.WHITE);
        b.setTextSize(15);
        b.setAllCaps(false);
        b.setBackground(shape(green, 18));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = 8;
        root.addView(b, p);
        b.setOnClickListener(v -> action.run());
    }

    private void showHome() {
        base("خودِ برتر");
        gap(12);
        TextView slogan = text("از شناخت خویش تا ساختن خویش", 17, green, true);
        slogan.setGravity(Gravity.CENTER);
        root.addView(slogan);
        gap(8);
        paragraph("همراهی برای شناخت بهتر خود، انتخاب آگاهانه و رشد قدم‌به‌قدم.", 15);
        card("۱. محاسبه نفس و خودسازی", "آینه روزانه، شناخت عادت‌ها، اخلاق و تصمیم‌های بهتر", green, this::showSelfReview);
        card("۲. خودشناسی و شکوفایی استعدادها", "شناخت علاقه‌ها، توانایی‌ها، تفکر، یادگیری و خلاقیت", Color.rgb(151, 105, 38), this::showDiscovery);
        card("مرکز رشد من", "هدف‌ها، دفتر تجربه‌ها و پیگیری پیشرفت شخصی", ink, this::showGrowth);
        gap(8);
        TextView footer = text("رشد واقعی با گام‌های کوچک و پیوسته ساخته می‌شود.", 13, Color.GRAY, false);
        footer.setGravity(Gravity.CENTER);
        root.addView(footer);
    }

    private void page(String title, String intro, String[] items) {
        base(title);
        gap(18);
        paragraph(intro, 16);
        for (String item : items) card(item, "این بخش در نسخه‌های بعدی با آموزش و تمرین تعاملی تکمیل می‌شود.", green, () -> {});
        button("بازگشت به صفحه اصلی", this::showHome);
    }

    private void showSelfReview() {
        page("محاسبه نفس و خودسازی",
            "«مَنْ حاسَبَ نَفْسَهُ رَبِحَ»\nهر کس به حساب نفس خویش برسد، سود می‌برد.\n\nامروز را با مهربانی و صداقت مرور کن؛ هدف سرزنش خود نیست، بلکه یادگیری و انتخاب یک گام بهتر است.",
            new String[]{"آینه روزانه", "شناخت عادت‌ها", "مدیریت زمان و تصمیم‌گیری", "اخلاق و مسئولیت‌پذیری", "چالش هفت‌روزه"});
    }

    private void showDiscovery() {
        page("خودشناسی و شکوفایی استعدادها",
            "«قِيمَةُ كُلِّ امْرِئٍ مَا يُحْسِنُهُ»\nتوانایی‌ها و کارهای نیکوآموخته‌شده می‌توانند زمینه رشد انسان باشند؛ کرامت انسان اما وابسته به موفقیت یا استعداد نیست.",
            new String[]{"شناخت علاقه‌ها", "شناخت توانایی‌ها", "تفکر و حل مسئله", "مهارت‌های ارتباطی", "یادگیری و خلاقیت"});
    }

    private void showGrowth() {
        page("مرکز رشد من",
            "این فضا برای ثبت هدف‌ها و دیدن مسیر پیشرفت خودت است؛ نه مقایسه با دیگران.",
            new String[]{"هدف‌های من", "دفتر تجربه‌ها", "دستاوردهای من", "گزارش پیشرفت"});
    }
}
