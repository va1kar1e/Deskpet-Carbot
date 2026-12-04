package com.example.petremote;

import android.app.Activity;
import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.media.AudioAttributes;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

/** Landscape gamepad. MainActivity remains the portrait setup screen. */
public final class ControlActivity extends Activity {
    private static final int WHITE = Color.WHITE;
    private static final int MUTED = Color.rgb(166, 182, 216);
    private static final int CYAN = Color.rgb(91, 227, 228);
    private static final String[] EXTRA_KEYS = {
            "left_forward_right_stop", "left_stop_right_forward",
            "left_backward_right_stop", "left_stop_right_backward"
    };
    private JSONObject commands;
    private String model, channel;
    private TextView status, route;
    private MediaPlayer player;
    private int throttleState, steeringState;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN |
                View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        setVolumeControlStream(AudioManager.STREAM_MUSIC);
        model = getIntent().getStringExtra("model");
        channel = getIntent().getStringExtra("channel");
        try { loadCommands(); }
        catch (Exception error) {
            TextView message = new TextView(this);
            message.setText("เปิดรายการคำสั่งไม่ได้: " + error.getMessage());
            setContentView(message);
            return;
        }
        buildScreen();
    }

    private void loadCommands() throws Exception {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (InputStream input = getAssets().open("catalog.json")) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = input.read(buffer)) != -1) bytes.write(buffer, 0, read);
        }
        JSONArray all = new JSONArray(bytes.toString("UTF-8"));
        for (int i = 0; i < all.length(); i++) {
            JSONObject item = all.getJSONObject(i);
            if (!item.getString("name").equals(model)) continue;
            JSONObject channels = item.getJSONObject("channels");
            commands = channels.optJSONObject(channel);
            if (commands == null) {
                channel = channels.has("normal") ? "normal" : "flip";
                commands = channels.getJSONObject(channel);
            }
            return;
        }
        throw new IllegalArgumentException("ไม่พบรุ่น " + model);
    }

    private void buildScreen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(9), dp(18), dp(12));
        root.setBackground(gradient(Color.rgb(10, 18, 38), Color.rgb(20, 38, 77), 0));
        setContentView(root);

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        root.addView(header, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(57)));

        LinearLayout titleBlock = new LinearLayout(this);
        titleBlock.setOrientation(LinearLayout.VERTICAL);
        header.addView(titleBlock, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        TextView brand = text("PET REMOTE  /  GAMEPAD", 11, CYAN, true);
        brand.setLetterSpacing(.12f);
        titleBlock.addView(brand);
        titleBlock.addView(text(pretty(model) + "   ·   เสียง " + (channel.equals("flip") ? "B" : "A"), 21, WHITE, true));

        LinearLayout rightHeader = new LinearLayout(this);
        rightHeader.setOrientation(LinearLayout.HORIZONTAL);
        rightHeader.setGravity(Gravity.CENTER_VERTICAL);
        header.addView(rightHeader);
        route = text("", 12, MUTED, true);
        rightHeader.addView(route);
        TextView settings = text("⚙  ตั้งค่า", 14, WHITE, true);
        settings.setGravity(Gravity.CENTER);
        settings.setBackground(round(Color.rgb(44, 62, 105), 15));
        LinearLayout.LayoutParams settingsParams = new LinearLayout.LayoutParams(dp(96), dp(42));
        settingsParams.setMargins(dp(14), 0, 0, 0);
        rightHeader.addView(settings, settingsParams);
        settings.setOnClickListener(v -> finish());
        updateRoute();

        LinearLayout board = new LinearLayout(this);
        board.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams boardParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1);
        boardParams.setMargins(0, dp(6), 0, 0);
        root.addView(board, boardParams);

        LinearLayout movement = panel();
        LinearLayout.LayoutParams leftParams = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.MATCH_PARENT, 1.08f);
        leftParams.setMargins(0, 0, dp(8), 0);
        board.addView(movement, leftParams);
        movement.addView(text("THROTTLE  /  STEERING", 12, CYAN, true));
        addThrottle(movement);

        LinearLayout actions = panel();
        LinearLayout.LayoutParams rightParams = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.MATCH_PARENT, .92f);
        rightParams.setMargins(dp(8), 0, 0, 0);
        board.addView(actions, rightParams);
        addActions(actions);

        status = text("พร้อมเล่น  ·  แตะปุ่มเพื่อส่งคำสั่ง", 12, MUTED, false);
        status.setGravity(Gravity.CENTER);
        root.addView(status, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(28)));
    }

    private LinearLayout panel() {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(13), dp(9), dp(13), dp(10));
        GradientDrawable background = round(Color.rgb(28, 46, 86), 22);
        background.setStroke(dp(1), Color.rgb(55, 78, 128));
        panel.setBackground(background);
        return panel;
    }

    private void addThrottle(LinearLayout panel) {
        LinearLayout surface = new LinearLayout(this);
        surface.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams surfaceParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1);
        surfaceParams.setMargins(0, dp(7), 0, 0);
        panel.addView(surface, surfaceParams);

        LinearLayout lever = new LinearLayout(this);
        lever.setOrientation(LinearLayout.VERTICAL);
        lever.setGravity(Gravity.CENTER);
        surface.addView(lever, new LinearLayout.LayoutParams(dp(104), ViewGroup.LayoutParams.MATCH_PARENT));
        TextView forward = text("▲  หน้า", 11, CYAN, true);
        forward.setGravity(Gravity.CENTER);
        lever.addView(forward);
        ThrottleView throttle = new ThrottleView();
        LinearLayout.LayoutParams throttleParams = new LinearLayout.LayoutParams(dp(86), 0, 1);
        throttleParams.setMargins(0, dp(2), 0, dp(2));
        lever.addView(throttle, throttleParams);
        TextView reverse = text("▼  ถอย", 11, MUTED, true);
        reverse.setGravity(Gravity.CENTER);
        lever.addView(reverse);

        LinearLayout steering = new LinearLayout(this);
        steering.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams steeringParams = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.MATCH_PARENT, 1);
        steeringParams.setMargins(dp(12), 0, 0, 0);
        surface.addView(steering, steeringParams);
        TextView title = text("STEER", 11, CYAN, true);
        title.setGravity(Gravity.CENTER);
        steering.addView(title, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(25)));
        LinearLayout steeringButtons = new LinearLayout(this);
        steeringButtons.setOrientation(LinearLayout.HORIZONTAL);
        steeringButtons.setGravity(Gravity.CENTER);
        steering.addView(steeringButtons, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        steerButton(steeringButtons, -1, "◀", "เลี้ยวซ้าย");
        steerButton(steeringButtons, 1, "▶", "เลี้ยวขวา");
        TextView tip = text("ปล่อยคันเร่งเพื่อหยุด", 11, MUTED, false);
        tip.setGravity(Gravity.CENTER);
        steering.addView(tip, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(25)));
    }

    private void steerButton(LinearLayout row, int direction, String glyph, String description) {
        TextView button = text(glyph, 27, WHITE, true);
        button.setGravity(Gravity.CENTER);
        button.setContentDescription(description);
        button.setBackground(pressable(Color.rgb(57, 102, 218), Color.rgb(38, 66, 148), 18));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.MATCH_PARENT, 1);
        params.setMargins(dp(4), dp(3), dp(4), dp(3));
        row.addView(button, params);
        button.setOnTouchListener((view, event) -> {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                steeringState = direction;
                sendMotion(view);
                return true;
            }
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                steeringState = 0;
                sendMotion(view);
                return true;
            }
            return true;
        });
    }

    private void sendMotion(View source) {
        String key;
        if (throttleState > 0) {
            key = steeringState < 0 ? "left_stop_right_forward" :
                    steeringState > 0 ? "left_forward_right_stop" : "both_forward";
        } else if (throttleState < 0) {
            key = steeringState < 0 ? "left_backward_right_stop" :
                    steeringState > 0 ? "left_stop_right_backward" : "both_backward";
        } else {
            key = steeringState < 0 ? "left_backward_right_forward" :
                    steeringState > 0 ? "left_forward_right_backward" : "both_stop";
        }
        send(key, source);
    }

    private final class ThrottleView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        ThrottleView() {
            super(ControlActivity.this);
            setContentDescription("คันเร่ง เลื่อนขึ้นเพื่อเดินหน้า เลื่อนลงเพื่อถอยหลัง");
            setClickable(true);
        }
        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float cx = getWidth() / 2f;
            float top = dp(12), bottom = getHeight() - dp(12);
            paint.setColor(Color.rgb(11, 24, 52));
            canvas.drawRoundRect(new RectF(cx - dp(19), top, cx + dp(19), bottom),
                    dp(19), dp(19), paint);
            paint.setColor(Color.rgb(55, 86, 141));
            canvas.drawRoundRect(new RectF(cx - dp(5), top + dp(12), cx + dp(5), bottom - dp(12)),
                    dp(5), dp(5), paint);
            float knobY = throttleState > 0 ? top + dp(31) :
                    throttleState < 0 ? bottom - dp(31) : (top + bottom) / 2;
            paint.setColor(throttleState > 0 ? Color.rgb(85, 231, 223) :
                    throttleState < 0 ? Color.rgb(255, 164, 103) : WHITE);
            canvas.drawRoundRect(new RectF(cx - dp(36), knobY - dp(16),
                    cx + dp(36), knobY + dp(16)), dp(16), dp(16), paint);
            paint.setColor(Color.rgb(23, 37, 69));
            canvas.drawRoundRect(new RectF(cx - dp(17), knobY - dp(2),
                    cx + dp(17), knobY + dp(2)), dp(2), dp(2), paint);
        }
        @Override public boolean onTouchEvent(MotionEvent event) {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_MOVE) {
                float fraction = event.getY() / Math.max(1, getHeight());
                int next = fraction < .39f ? 1 : fraction > .61f ? -1 : 0;
                if (next != throttleState) {
                    throttleState = next;
                    invalidate();
                    sendMotion(this);
                }
                return true;
            }
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                if (throttleState != 0) {
                    throttleState = 0;
                    invalidate();
                    sendMotion(this);
                }
                return true;
            }
            return true;
        }
    }

    private void addActions(LinearLayout panel) {
        LinearLayout heading = new LinearLayout(this);
        heading.setOrientation(LinearLayout.HORIZONTAL);
        heading.setGravity(Gravity.CENTER_VERTICAL);
        panel.addView(heading, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(35)));
        LinearLayout headingText = new LinearLayout(this);
        headingText.setOrientation(LinearLayout.VERTICAL);
        heading.addView(headingText, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        headingText.addView(text("ACTIONS", 12, CYAN, true));
        headingText.addView(text("Carbot  ·  " + commands.length() + " คำสั่ง", 11, MUTED, false));
        ImageView art = new ImageView(this);
        art.setScaleType(ImageView.ScaleType.FIT_CENTER);
        heading.addView(art, new LinearLayout.LayoutParams(dp(95), dp(36)));
        showArt(art);

        if (commands.has("fire") || commands.has("fire2")) {
            LinearLayout featured = new LinearLayout(this);
            featured.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams featuredParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(65));
            featuredParams.setMargins(0, dp(7), 0, dp(5));
            panel.addView(featured, featuredParams);
            if (commands.has("fire")) featuredButton(featured, "fire", "FIRE",
                    Color.rgb(225, 69, 82), Color.rgb(168, 41, 59));
            if (commands.has("fire2")) featuredButton(featured, "fire2", "FIRE 2",
                    Color.rgb(225, 69, 82), Color.rgb(168, 41, 59));
        }

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setVerticalScrollBarEnabled(false);
        panel.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER_VERTICAL);
        scroll.addView(content);
        LinearLayout row = null;
        int count = 0;
        for (String key : EXTRA_KEYS) {
            if (!commands.has(key)) continue;
            if (count % 2 == 0) {
                row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                content.addView(row);
            }
            TextView button = text(label(key), 13, WHITE, true);
            button.setGravity(Gravity.CENTER);
            button.setBackground(pressable(Color.rgb(51, 71, 116), Color.rgb(37, 52, 89), 14));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, dp(43), 1);
            params.setMargins(dp(3), dp(3), dp(3), dp(3));
            row.addView(button, params);
            button.setOnClickListener(v -> send(key, button));
            count++;
        }
        if (count == 0) {
            TextView ready = text("READY TO PLAY\n\nใช้ปุ่มทิศทางด้านซ้าย\nเพื่อควบคุมของเล่น", 16, MUTED, true);
            ready.setGravity(Gravity.CENTER);
            content.addView(ready, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(96)));
        }

        if (commands.has("boost")) {
            TextView boost = text("BOOST", 19, WHITE, true);
            boost.setGravity(Gravity.CENTER);
            boost.setBackground(pressable(Color.rgb(32, 173, 153), Color.rgb(22, 118, 110), 17));
            boost.setElevation(dp(3));
            LinearLayout.LayoutParams boostParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(62));
            boostParams.setMargins(dp(4), dp(5), dp(4), dp(2));
            panel.addView(boost, boostParams);
            boost.setOnClickListener(v -> send("boost", boost));
        }
    }

    private void featuredButton(LinearLayout row, String key, String title, int color, int pressed) {
        TextView button = text(title, 18, WHITE, true);
        button.setGravity(Gravity.CENTER);
        button.setBackground(pressable(color, pressed, 17));
        button.setElevation(dp(3));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.MATCH_PARENT, 1);
        params.setMargins(dp(4), dp(3), dp(4), dp(3));
        row.addView(button, params);
        button.setOnClickListener(v -> send(key, button));
    }

    private void send(String key, View button) {
        String asset = commands.optString(key, "");
        if (asset.isEmpty()) return;
        button.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
        stopPlayer();
        try (AssetFileDescriptor fd = getAssets().openFd(asset)) {
            player = new MediaPlayer();
            player.setAudioAttributes(new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build());
            player.setDataSource(fd.getFileDescriptor(), fd.getStartOffset(), fd.getLength());
            player.setOnCompletionListener(mp -> stopPlayer());
            player.setOnErrorListener((mp, what, extra) -> {
                status.setText("เล่นเสียงไม่สำเร็จ (" + what + ")");
                stopPlayer();
                return true;
            });
            player.prepare();
            player.start();
            status.setText("ส่งคำสั่ง: " + label(key));
            updateRoute();
        } catch (Exception error) {
            status.setText("เล่นเสียงไม่สำเร็จ: " + error.getMessage());
            stopPlayer();
        }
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
        route.setText(wired ? "●  เสียงมีสาย" : "●  ไม่มีดองเกิล");
        route.setTextColor(wired ? Color.rgb(150, 251, 191) : Color.rgb(255, 205, 143));
    }
    private void showArt(ImageView art) {
        try (InputStream input = getAssets().open("art/car.png")) {
            art.setImageBitmap(BitmapFactory.decodeStream(input));
        } catch (Exception ignored) { art.setImageDrawable(null); }
    }
    private String pretty(String name) {
        return name.replace("Carbot", "Carbot ").trim();
    }
    private String label(String key) {
        switch (key) {
            case "both_forward": return "เดินหน้า";
            case "both_backward": return "ถอยหลัง";
            case "left_backward_right_forward": return "เลี้ยวซ้าย";
            case "left_forward_right_backward": return "เลี้ยวขวา";
            case "both_stop": return "หยุด";
            case "left_forward_right_stop": return "ซ้ายหน้า";
            case "left_backward_right_stop": return "ซ้ายหลัง";
            case "left_stop_right_forward": return "ขวาหน้า";
            case "left_stop_right_backward": return "ขวาหลัง";
            case "fire": return "ยิง";
            case "fire2": return "ยิง 2";
            case "boost": return "เร่งความเร็ว";
            default: return key;
        }
    }
    private TextView text(String value, int size, int color, boolean bold) {
        TextView text = new TextView(this);
        text.setText(value);
        text.setTextSize(size);
        text.setTextColor(color);
        text.setIncludeFontPadding(false);
        if (bold) text.setTypeface(null, Typeface.BOLD);
        return text;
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
    private StateListDrawable pressable(int normal, int pressed, int radius) {
        StateListDrawable states = new StateListDrawable();
        states.addState(new int[]{android.R.attr.state_pressed}, round(pressed, radius));
        states.addState(new int[]{}, round(normal, radius));
        return states;
    }
    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + .5f);
    }
    private void stopPlayer() {
        if (player != null) {
            player.setOnCompletionListener(null);
            player.setOnErrorListener(null);
            player.release();
            player = null;
        }
    }
    @Override protected void onResume() { super.onResume(); if (route != null) updateRoute(); }
    @Override protected void onPause() { stopPlayer(); super.onPause(); }
    @Override protected void onDestroy() { stopPlayer(); super.onDestroy(); }
}
