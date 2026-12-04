package com.example.petremote;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/** Offline Carbot controller for the Desk Pets audio dongle. */
public final class MainActivity extends Activity {
    private static final int NAVY = Color.rgb(23, 34, 59);
    private static final int BLUE = Color.rgb(49, 91, 204);
    private static final int LIGHT = Color.rgb(244, 247, 252);
    private static final int MUTED = Color.rgb(112, 126, 149);
    private final List<Model> models = new ArrayList<>();
    private Spinner modelSpinner, channelSpinner;
    private LinearLayout selectionFields;
    private TextView route, modelTitle, modelCount;
    private ImageView modelArt;
    private SharedPreferences prefs;
    private Model selected;
    private String channel = "normal";
    private boolean updating;

    private static final class Model {
        final String family, name;
        final JSONObject channels;
        Model(String family, String name, JSONObject channels) {
            this.family = family;
            this.name = name;
            this.channels = channels;
        }
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(NAVY);
        getWindow().setNavigationBarColor(NAVY);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        setVolumeControlStream(AudioManager.STREAM_MUSIC);
        prefs = getSharedPreferences("remote", MODE_PRIVATE);
        try { loadCatalogue(); }
        catch (Exception error) {
            TextView message = new TextView(this);
            message.setText("เปิดรายการเสียงไม่ได้: " + error.getMessage());
            setContentView(message);
            return;
        }
        buildScreen();
        refreshModels();
    }

    private void loadCatalogue() throws IOException, JSONException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (InputStream input = getAssets().open("catalog.json")) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = input.read(buffer)) != -1) bytes.write(buffer, 0, read);
        }
        JSONArray catalogue = new JSONArray(bytes.toString("UTF-8"));
        for (int i = 0; i < catalogue.length(); i++) {
            JSONObject item = catalogue.getJSONObject(i);
            Model model = new Model(item.getString("family"), item.getString("name"), item.getJSONObject("channels"));
            models.add(model);
        }
        if (models.isEmpty()) throw new JSONException("ไม่มีโมเดลใน catalog.json");
    }

    private void buildScreen() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(LIGHT);
        scroll.setClipToPadding(false);
        scroll.setOnApplyWindowInsetsListener((view, insets) -> {
            view.setPadding(0, insets.getSystemWindowInsetTop(), 0, insets.getSystemWindowInsetBottom());
            return insets;
        });
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(18), dp(12), dp(18), dp(30));
        scroll.addView(body);
        setContentView(scroll);

        LinearLayout hero = card(NAVY, 25);
        hero.setBackground(gradient(Color.rgb(24, 40, 75), Color.rgb(39, 73, 150), 25));
        hero.setPadding(dp(21), dp(18), dp(21), dp(20));
        body.addView(hero);
        TextView eyebrow = text("DESK PETS  /  REMOTE", 11, Color.rgb(180, 209, 255), true);
        eyebrow.setLetterSpacing(.15f);
        hero.addView(eyebrow);
        hero.addView(text("พร้อมออกคำสั่ง", 27, Color.WHITE, true));
        hero.addView(text("เลือกชุดสัญญาณ Carbot แล้วเริ่มควบคุมผ่านดองเกิลเสียง", 13, Color.rgb(223, 232, 250), false));
        addSpace(hero, 13);
        route = text("", 12, Color.WHITE, true);
        route.setPadding(dp(11), dp(6), dp(11), dp(6));
        route.setBackground(round(Color.argb(42, 255, 255, 255), 20));
        hero.addView(route);
        addSpace(body, 15);

        LinearLayout selection = card(Color.WHITE, 24);
        body.addView(selection);
        selection.addView(text("ตั้งค่า Carbot", 19, NAVY, true));
        selection.addView(text("3 ชุดคำสั่ง · เลือกแบบสัญญาณ A/B", 12, MUTED, false));
        LinearLayout preview = new LinearLayout(this);
        preview.setOrientation(LinearLayout.HORIZONTAL);
        preview.setGravity(android.view.Gravity.CENTER_VERTICAL);
        preview.setBackground(round(Color.rgb(246, 248, 253), 17));
        LinearLayout.LayoutParams previewParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(92));
        previewParams.setMargins(0, dp(11), 0, dp(13));
        selection.addView(preview, previewParams);
        modelArt = new ImageView(this);
        modelArt.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout.LayoutParams artParams = new LinearLayout.LayoutParams(dp(120), dp(82));
        artParams.setMargins(dp(6), 0, dp(8), 0);
        preview.addView(modelArt, artParams);
        LinearLayout modelInfo = new LinearLayout(this);
        modelInfo.setOrientation(LinearLayout.VERTICAL);
        preview.addView(modelInfo);
        modelCount = text("เลือกโมเดล", 11, BLUE, true);
        modelInfo.addView(modelCount);
        modelTitle = text("", 19, NAVY, true);
        modelInfo.addView(modelTitle);
        TextView change = text("เปลี่ยนชุดคำสั่งหรือสัญญาณ   ▾", 13, BLUE, true);
        change.setPadding(0, dp(8), 0, dp(2));
        selection.addView(change);
        selectionFields = new LinearLayout(this);
        selectionFields.setOrientation(LinearLayout.VERTICAL);
        selectionFields.setVisibility(View.GONE);
        selection.addView(selectionFields);
        View.OnClickListener toggle = view -> {
            boolean opening = selectionFields.getVisibility() != View.VISIBLE;
            selectionFields.setVisibility(opening ? View.VISIBLE : View.GONE);
            change.setText(opening ? "เสร็จแล้ว   ▴" : "เปลี่ยนชุดคำสั่งหรือสัญญาณ   ▾");
        };
        change.setOnClickListener(toggle);
        preview.setOnClickListener(toggle);

        selectionFields.addView(fieldLabel("ชุดคำสั่ง Carbot"));
        modelSpinner = spinner();
        selectionFields.addView(modelSpinner);
        selectionFields.addView(fieldLabel("รูปแบบสัญญาณ"));
        channelSpinner = spinner();
        selectionFields.addView(channelSpinner);
        addSpace(body, 15);

        TextView start = text("เริ่มบังคับ  ▶", 19, Color.WHITE, true);
        start.setGravity(android.view.Gravity.CENTER);
        start.setBackground(gradient(Color.rgb(49, 91, 204), Color.rgb(31, 65, 158), 20));
        start.setElevation(dp(4));
        body.addView(start, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(64)));
        start.setOnClickListener(v -> {
            if (selected == null) return;
            Intent intent = new Intent(this, ControlActivity.class);
            intent.putExtra("model", selected.name);
            intent.putExtra("channel", channel);
            startActivity(intent);
        });
        addSpace(body, 15);
        LinearLayout help = card(Color.rgb(232, 238, 251), 20);
        body.addView(help);
        help.addView(text("ก่อนเริ่มเล่น", 15, NAVY, true));
        help.addView(text("เสียบดองเกิลผ่านหัวแปลง USB-C ที่มี DAC · เพิ่มเสียง Media · ถ้าไม่ตอบสนองให้กลับมาเปลี่ยนสัญญาณ A/B", 12, Color.rgb(72, 87, 113), false));

        modelSpinner.setOnItemSelectedListener(listener(() -> refreshChannels()));
        channelSpinner.setOnItemSelectedListener(listener(() -> refreshControls()));
        updateRoute();
    }

    private AdapterView.OnItemSelectedListener listener(Runnable action) {
        return new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (!updating) action.run();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) { }
        };
    }

    private void refreshModels() {
        List<String> labels = new ArrayList<>();
        for (Model model : models) {
            labels.add(pretty(model.name));
        }
        updating = true;
        modelSpinner.setAdapter(adapter(labels));
        String saved = prefs.getString("model", "");
        for (int i = 0; i < models.size(); i++)
            if (models.get(i).name.equals(saved)) modelSpinner.setSelection(i);
        updating = false;
        refreshChannels();
    }

    private void refreshChannels() {
        int index = modelSpinner.getSelectedItemPosition();
        if (index < 0 || index >= models.size()) return;
        selected = models.get(index);
        modelTitle.setText(pretty(selected.name));
        modelCount.setText(selected.family.toUpperCase());
        showArt();
        List<String> labels = new ArrayList<>();
        if (selected.channels.has("normal")) labels.add("A · ปกติ");
        if (selected.channels.has("flip")) labels.add("B · กลับสัญญาณ");
        updating = true;
        channelSpinner.setAdapter(adapter(labels));
        if (prefs.getString("channel", "normal").equals("flip") && labels.size() == 2)
            channelSpinner.setSelection(1);
        updating = false;
        prefs.edit().putString("model", selected.name).apply();
        refreshControls();
    }

    private void refreshControls() {
        if (selected == null) return;
        channel = channelSpinner.getSelectedItemPosition() == 1 && selected.channels.has("normal")
                ? "flip" : selected.channels.has("normal") && channelSpinner.getSelectedItemPosition() == 0
                ? "normal" : "flip";
        modelCount.setText(selected.family.toUpperCase() + "  ·  เสียง " + (channel.equals("flip") ? "B" : "A"));
        prefs.edit().putString("channel", channel).apply();
    }

    private void updateRoute() {
        AudioManager audio = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        boolean wired = false;
        for (AudioDeviceInfo device : audio.getDevices(AudioManager.GET_DEVICES_OUTPUTS)) {
            int type = device.getType();
            if (type == AudioDeviceInfo.TYPE_WIRED_HEADPHONES ||
                type == AudioDeviceInfo.TYPE_WIRED_HEADSET ||
                type == AudioDeviceInfo.TYPE_USB_HEADSET ||
                type == AudioDeviceInfo.TYPE_USB_DEVICE) wired = true;
        }
        route.setText(wired ? "●  เชื่อมต่อเสียงแบบมีสายแล้ว" : "●  ยังไม่พบดองเกิลเสียง");
        route.setTextColor(wired ? Color.rgb(180, 255, 209) : Color.rgb(255, 218, 169));
    }

    private Spinner spinner() {
        Spinner value = new Spinner(this);
        value.setBackground(outlined());
        value.setPadding(dp(12), 0, dp(8), 0);
        value.setMinimumHeight(dp(43));
        return value;
    }
    private ArrayAdapter<String> adapter(List<String> items) {
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, items) {
            @Override public View getView(int position, View convertView, ViewGroup parent) {
                TextView view = (TextView) super.getView(position, convertView, parent);
                view.setText(items.get(position) + "   ▾");
                view.setTextColor(NAVY);
                view.setTextSize(15);
                return view;
            }
        };
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        return adapter;
    }
    private TextView text(String value, int size, int color, boolean bold) {
        TextView text = new TextView(this);
        text.setText(value);
        text.setTextSize(size);
        text.setTextColor(color);
        text.setPadding(0, dp(4), 0, dp(4));
        if (bold) text.setTypeface(null, Typeface.BOLD);
        return text;
    }
    private TextView fieldLabel(String value) {
        TextView label = text(value, 12, MUTED, true);
        label.setPadding(0, dp(9), 0, dp(4));
        return label;
    }
    private LinearLayout card(int color, int radius) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(round(color, radius));
        card.setPadding(dp(18), dp(15), dp(18), dp(17));
        card.setElevation(dp(2));
        return card;
    }
    private GradientDrawable round(int color, int radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(radius));
        return shape;
    }
    private GradientDrawable gradient(int start, int end, int radius) {
        GradientDrawable shape = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{start, end});
        shape.setCornerRadius(dp(radius));
        return shape;
    }
    private GradientDrawable outlined() {
        GradientDrawable shape = round(Color.rgb(247, 249, 253), 12);
        shape.setStroke(dp(1), Color.rgb(223, 230, 241));
        return shape;
    }
    private void showArt() {
        try (InputStream input = getAssets().open("art/car.png")) {
            modelArt.setImageBitmap(BitmapFactory.decodeStream(input));
        } catch (IOException error) { modelArt.setImageDrawable(null); }
    }
    private void addSpace(LinearLayout parent, int height) {
        View space = new View(this);
        parent.addView(space, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(height)));
    }
    private int dp(int value) { return (int) (value * getResources().getDisplayMetrics().density + 0.5f); }
    private String pretty(String name) {
        return name.replace("Carbot", "Carbot ").trim();
    }
}
