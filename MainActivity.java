package com.salvahermida.agamapersonal;

import android.Manifest;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity implements LocationListener {
    private static final int REQ_LOCATION = 41;
    private final int BG = Color.rgb(13, 15, 18);
    private final int PANEL = Color.rgb(27, 30, 35);
    private final int ORANGE = Color.rgb(255, 125, 25);
    private TextView clock, date, speed;
    private LocationManager locationManager;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        buildScreen();
        updateClock();
        clock.post(new Runnable() {
            @Override public void run() {
                updateClock();
                clock.postDelayed(this, 1000);
            }
        });
        requestGps();
    }

    private void buildScreen() {
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(18), dp(12), dp(18), dp(12));
        page.setBackgroundColor(BG);

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView logo = text("AGAMA", 25, ORANGE, true);
        header.addView(logo, new LinearLayout.LayoutParams(0, -2, 1));
        clock = text("--:--",  thirty(), Color.WHITE, true);
        clock.setGravity(Gravity.END);
        header.addView(clock);
        page.addView(header);

        date = text("", 13, 0xFFADB4BD, false);
        page.addView(date);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, 0, 1);
        cp.topMargin = dp(14);
        page.addView(content, cp);

        LinearLayout left = panelColumn();
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -1, 1.05f);
        lp.rightMargin = dp(10);
        content.addView(left, lp);

        TextView speedLabel = text("VELOCIDAD GPS", 13, 0xFFADB4BD, true);
        speedLabel.setGravity(Gravity.CENTER);
        left.addView(speedLabel);
        speed = text("--", 66, Color.WHITE, true);
        speed.setGravity(Gravity.CENTER);
        left.addView(speed, new LinearLayout.LayoutParams(-1, 0, 1));
        TextView kmh = text("km/h", 17, ORANGE, true);
        kmh.setGravity(Gravity.CENTER);
        left.addView(kmh);
        Button gps = button("ACTIVAR GPS");
        gps.setOnClickListener(v -> requestGps());
        left.addView(gps);

        LinearLayout right = panelColumn();
        content.addView(right, new LinearLayout.LayoutParams(0, -1, 1.65f));

        LinearLayout row1 = new LinearLayout(this);
        row1.setOrientation(LinearLayout.HORIZONTAL);
        right.addView(row1, new LinearLayout.LayoutParams(-1, 0, 1));
        addTile(row1, "NAVEGACIÓN", "Abrir mapas", v -> openMaps());
        addTile(row1, "MÚSICA", "Reproductor", v -> openMusic());

        LinearLayout row2 = new LinearLayout(this);
        row2.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams r2p = new LinearLayout.LayoutParams(-1, 0, 1);
        r2p.topMargin = dp(8);
        right.addView(row2, r2p);
        addTile(row2, "RADIO FM", "Radio instalada", v -> openRadio());
        addTile(row2, "CHATGPT", "Asistente IA", v -> openChatGPT());

        LinearLayout row3 = new LinearLayout(this);
        row3.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams r3p = new LinearLayout.LayoutParams(-1, 0, 0.8f);
        r3p.topMargin = dp(8);
        right.addView(row3, r3p);
        addTile(row3, "APLICACIONES", "Todas las apps", v -> openApps());
        addTile(row3, "AJUSTES", "Sistema Android", v -> startActivity(new Intent(Settings.ACTION_SETTINGS)));

        TextView footer = text("AGAMA PERSONAL 1.0   •   CONDUCE CON SEGURIDAD", 10, 0xFF747C86, true);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams fp = new LinearLayout.LayoutParams(-1, dp(24));
        fp.topMargin = dp(7);
        page.addView(footer, fp);
        setContentView(page);
    }

    private int thirty() { return 30; }

    private LinearLayout panelColumn() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(12), dp(12), dp(12), dp(12));
        box.setBackgroundColor(PANEL);
        return box;
    }

    private void addTile(LinearLayout parent, String title, String subtitle, View.OnClickListener action) {
        LinearLayout tile = new LinearLayout(this);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setGravity(Gravity.CENTER);
        tile.setBackgroundColor(0xFF20252B);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -1, 1);
        if (parent.getChildCount() > 0) p.leftMargin = dp(8);
        parent.addView(tile, p);
        TextView t = text(title, 17, ORANGE, true);
        t.setGravity(Gravity.CENTER);
        tile.addView(t);
        TextView s = text(subtitle, 11, 0xFFB8BEC6, false);
        s.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2);
        sp.topMargin = dp(6);
        tile.addView(s, sp);
        tile.setOnClickListener(action);
    }

    private Button button(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(Color.WHITE);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(ORANGE));
        return b;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private int dp(int value) { return (int)(value * getResources().getDisplayMetrics().density + 0.5f); }

    private void updateClock() {
        Date now = new Date();
        if (clock != null) clock.setText(new SimpleDateFormat("HH:mm", Locale.getDefault()).format(now));
        if (date != null) date.setText(new SimpleDateFormat("EEEE, d MMMM yyyy", new Locale("es", "ES")).format(now).toUpperCase(new Locale("es", "ES")));
    }

    private void requestGps() {
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION}, REQ_LOCATION);
            return;
        }
        try {
            locationManager = (LocationManager)getSystemService(LOCATION_SERVICE);
            if (locationManager != null && locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000, 1, this);
                Location last = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
                if (last != null) onLocationChanged(last);
            } else {
                Toast.makeText(this, "Activa la ubicación/GPS del dispositivo", Toast.LENGTH_LONG).show();
                startActivity(new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS));
            }
        } catch (SecurityException e) {
            Toast.makeText(this, "Permiso GPS no concedido", Toast.LENGTH_SHORT).show();
        }
    }

    @Override public void onLocationChanged(Location loc) {
        if (speed != null && loc.hasSpeed()) speed.setText(String.format(Locale.getDefault(), "%.0f", loc.getSpeed() * 3.6f));
    }
    @Override public void onProviderEnabled(String provider) {}
    @Override public void onProviderDisabled(String provider) { if (speed != null) speed.setText("--"); }
    @Override public void onStatusChanged(String provider, int status, Bundle extras) {}

    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        if (requestCode == REQ_LOCATION && results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED) requestGps();
        else Toast.makeText(this, "Sin permiso GPS: el velocímetro no estará disponible", Toast.LENGTH_LONG).show();
    }

    private void launch(Intent intent, String fallbackUrl) {
        try { startActivity(intent); }
        catch (ActivityNotFoundException e) {
            if (fallbackUrl != null) startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(fallbackUrl)));
            else Toast.makeText(this, "No se encuentra una aplicación compatible", Toast.LENGTH_SHORT).show();
        }
    }
    private void openMaps() { launch(new Intent(Intent.ACTION_VIEW, Uri.parse("google.navigation:q=")), "https://maps.google.com"); }
    private void openMusic() { launch(new Intent("android.intent.action.MUSIC_PLAYER"), null); }
    private void openRadio() {
        // Busca una aplicación instalada cuyo nombre incluya Radio o FM.
        Intent query = new Intent(Intent.ACTION_MAIN);
        query.addCategory(Intent.CATEGORY_LAUNCHER);
        for (android.content.pm.ResolveInfo item : getPackageManager().queryIntentActivities(query, 0)) {
            CharSequence label = item.loadLabel(getPackageManager());
            String name = label == null ? "" : label.toString().toLowerCase(Locale.ROOT);
            if (name.contains("radio") || name.equals("fm") || name.contains(" fm")) {
                Intent open = new Intent(Intent.ACTION_MAIN);
                open.setClassName(item.activityInfo.packageName, item.activityInfo.name);
                startActivity(open);
                return;
            }
        }
        Toast.makeText(this, "No se ha encontrado una aplicación FM del fabricante. Busca Radio FM en Aplicaciones.", Toast.LENGTH_LONG).show();
        openApps();
    }
    private void openChatGPT() {
        Intent i = getPackageManager().getLaunchIntentForPackage("com.openai.chatgpt");
        if (i != null) startActivity(i);
        else launch(new Intent(Intent.ACTION_VIEW, Uri.parse("https://chatgpt.com")), null);
    }
    private void openApps() { launch(new Intent(Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS), null); }

    @Override protected void onPause() {
        super.onPause();
        if (locationManager != null) locationManager.removeUpdates(this);
    }
    @Override protected void onResume() {
        super.onResume();
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) requestGps();
    }
}
