package com.jarvis;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraManager;
import android.net.Uri;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {
    private TextToSpeech tts;
    private TextView text;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setBackgroundColor(Color.rgb(5, 10, 20));

        Button orb = new Button(this);
        orb.setText("JARVIS");
        orb.setTextColor(Color.CYAN);
        orb.setTextSize(24);
        GradientDrawable ring = new GradientDrawable();
        ring.setShape(GradientDrawable.OVAL);
        ring.setColor(Color.rgb(8, 30, 50));
        ring.setStroke(12, Color.CYAN);
        orb.setBackground(ring);
        orb.setOnClickListener(v -> listen());

        text = new TextView(this);
        text.setText("Tap and speak");
        text.setTextColor(Color.WHITE);
        text.setTextSize(18);
        text.setGravity(Gravity.CENTER);
        text.setPadding(40, 80, 40, 0);

        root.addView(orb, new LinearLayout.LayoutParams(600, 600));
        root.addView(text);
        setContentView(root);

        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) tts.setLanguage(Locale.US);
        });
    }

    private void listen() {
        Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        try {
            startActivityForResult(i, 1);
        } catch (Exception e) {
            say("Speech recognition is not available");
        }
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        if (request != 1 || result != RESULT_OK || data == null) return;
        ArrayList<String> words =
                data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
        if (words != null && !words.isEmpty()) answer(words.get(0).toLowerCase(Locale.US));
    }

    private void answer(String q) {
        if (q.contains("torch") || q.contains("flashlight")) {
            torch(!q.contains("off"));
        } else if (q.contains("time")) {
            say("It is " + new SimpleDateFormat("h:mm a", Locale.US).format(new Date()));
        } else if (q.contains("youtube")) {
            say("Opening YouTube");
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com")));
        } else if (q.contains("hello")) {
            say("Hello. How can I help?");
        } else {
            say("I heard: " + q + ". I can't do that yet.");
        }
    }

    private void torch(boolean on) {
        try {
            CameraManager cm = (CameraManager) getSystemService(CAMERA_SERVICE);
            for (String id : cm.getCameraIdList()) {
                Boolean flash = cm.getCameraCharacteristics(id)
                        .get(CameraCharacteristics.FLASH_INFO_AVAILABLE);
                if (flash != null && flash) {
                    cm.setTorchMode(id, on);
                    say(on ? "Torch on" : "Torch off");
                    return;
                }
            }
            say("No flash found");
        } catch (Exception e) {
            say("I could not use the torch");
        }
    }

    private void say(String s) {
        text.setText(s);
        tts.speak(s, TextToSpeech.QUEUE_FLUSH, null, "jarvis");
    }

    @Override
    protected void onDestroy() {
        tts.shutdown();
        super.onDestroy();
    }
}
