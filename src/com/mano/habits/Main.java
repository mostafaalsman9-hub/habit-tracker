package com.mano.habits;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class Main extends Activity {
    static final int BG = Color.parseColor("#07130F"), CARD = Color.parseColor("#12261F"), ACC = Color.parseColor("#2DD4BF"),
            TXT = Color.parseColor("#EAFBF6"), SUB = Color.parseColor("#8DB5AA"), GRN = Color.parseColor("#4ADE80"), RD = Color.parseColor("#374151"), DEEP = Color.parseColor("#0F4A3E");
    SharedPreferences sp; JSONArray hs; LinearLayout body;

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    GradientDrawable bg(int c, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(r)); return g; }
    TextView tv(String s, int size, int color, boolean bold) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    LinearLayout.LayoutParams lp(int top) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(top); return p; }
    String day(int back) { Calendar c = Calendar.getInstance(); c.add(Calendar.DAY_OF_YEAR, -back); return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(c.getTime()); }
    boolean done(JSONObject o, String d) { JSONArray a = o.optJSONArray("l"); if (a == null) return false; for (int i = 0; i < a.length(); i++) if (d.equals(a.optString(i))) return true; return false; }
    void toggle(JSONObject o, String d) { try { JSONArray a = o.optJSONArray("l"); if (a == null) { a = new JSONArray(); o.put("l", a); } if (done(o, d)) { JSONArray nw = new JSONArray(); for (int i = 0; i < a.length(); i++) if (!d.equals(a.optString(i))) nw.put(a.optString(i)); o.put("l", nw); } else a.put(d); } catch (Exception e) {} }
    void save() { sp.edit().putString("h", hs.toString()).apply(); render(); }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); sp = getSharedPreferences("d", 0);
        try { hs = new JSONArray(sp.getString("h", "[]")); } catch (Exception e) { hs = new JSONArray(); }
        ScrollView sv = new ScrollView(this); sv.setBackgroundColor(BG); sv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(16), dp(40), dp(16), dp(40)); sv.addView(c);
        c.addView(tv("🌱 عاداتي", 30, ACC, true));
        c.addView(tv("ابني عاداتك يوم بيوم وشوف آخر ٧ أيام", 14, SUB, false));
        body = new LinearLayout(this); body.setOrientation(LinearLayout.VERTICAL); c.addView(body, lp(14));
        setContentView(sv); render();
    }

    @Override protected void onResume() { super.onResume(); if (body != null) render(); }

    void render() {
        body.removeAllViews(); String today = day(0); int n = hs.length(), dn = 0; for (int i = 0; i < n; i++) if (done(hs.optJSONObject(i), today)) dn++;
        LinearLayout s = new LinearLayout(this); s.setOrientation(LinearLayout.VERTICAL); s.setPadding(dp(16), dp(16), dp(16), dp(16)); s.setBackground(bg(DEEP, 20));
        s.addView(tv(n == 0 ? "ابدأ بعادة واحدة صغيرة" : "النهارده: " + dn + " من " + n, 22, TXT, true));
        if (n > 0) { ProgressBar pb = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal); pb.setMax(n); pb.setProgress(dn); s.addView(pb, lp(6)); }
        body.addView(s);
        TextView add = tv("＋ عادة جديدة", 16, Color.BLACK, true); add.setGravity(Gravity.CENTER); add.setPadding(dp(14), dp(14), dp(14), dp(14)); add.setBackground(bg(ACC, 16)); add.setOnClickListener(v -> addH()); body.addView(add, lp(12));
        for (int i = 0; i < n; i++) { final int k = i; final JSONObject o = hs.optJSONObject(i); boolean t = done(o, today);
            int streak = 0; for (int d = t ? 0 : 1; d < 1000 && done(o, day(d)); d++) streak++;
            LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(14), dp(12), dp(14), dp(12)); c.setBackground(bg(CARD, 14));
            LinearLayout top = new LinearLayout(this); top.setGravity(Gravity.CENTER_VERTICAL);
            TextView nm = tv(o.optString("n"), 17, TXT, true); nm.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1)); top.addView(nm); top.addView(tv("🔥 " + streak, 15, streak > 0 ? Color.parseColor("#FBBF24") : SUB, true)); c.addView(top);
            LinearLayout row = new LinearLayout(this); row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            for (int d = 6; d >= 0; d--) { final String ds = day(d); boolean x = done(o, ds); Calendar cc = Calendar.getInstance(); cc.add(Calendar.DAY_OF_YEAR, -d); String[] L = {"ح", "ن", "ث", "ر", "خ", "ج", "س"}; String lb = L[cc.get(Calendar.DAY_OF_WEEK) - 1];
                TextView dot = tv(x ? "✔" : lb, 13, x ? Color.BLACK : SUB, true); dot.setGravity(Gravity.CENTER); dot.setBackground(bg(x ? GRN : RD, 20)); LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(dp(36), dp(36)); p.setMarginEnd(dp(6)); dot.setOnClickListener(v -> { toggle(o, ds); save(); }); row.addView(dot, p); }
            c.addView(row, lp(8));
            c.setOnLongClickListener(x -> { new AlertDialog.Builder(this).setMessage("حذف العادة وسجلها؟").setPositiveButton("حذف", (y, w) -> { hs.remove(k); save(); }).setNegativeButton("إلغاء", null).show(); return true; });
            body.addView(c, lp(8)); }
        body.addView(tv("دوس على أي يوم من آخر ٧ أيام لتعليمه أو إلغائه (الأخير هو النهارده). 🔥 عدد الأيام المتتالية. ضغطة طويلة تحذف عادة.", 12, SUB, false), lp(14));
    }

    void addH() {
        final EditText n = new EditText(this); n.setHint("العادة (مثال: مشي ٣٠ دقيقة)"); n.setSingleLine(true);
        LinearLayout f = new LinearLayout(this); f.setPadding(dp(20), dp(10), dp(20), 0); f.addView(n, new LinearLayout.LayoutParams(-1, -2));
        new AlertDialog.Builder(this).setTitle("عادة جديدة").setView(f).setPositiveButton("حفظ", (x, w) -> { String s = n.getText().toString().trim(); if (s.isEmpty()) return; try { JSONObject o = new JSONObject(); o.put("n", s); o.put("l", new JSONArray()); hs.put(o); save(); } catch (Exception e) {} }).setNegativeButton("إلغاء", null).show();
    }
}
