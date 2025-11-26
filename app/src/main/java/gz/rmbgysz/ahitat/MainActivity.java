package gz.rmbgysz.ahitat;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.pm.ActivityInfo;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatDelegate;

import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.widget.TextView;

import java.io.IOException;

public class MainActivity extends AppCompatActivity {

    @SuppressLint("ClickableViewAccessibility")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        AppCompatDelegate.setCompatVectorFromResourcesEnabled(true);
        setContentView(R.layout.activity_main);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
        TextView textYear = findViewById(R.id.textYear);
        if (textYear != null) { // 2. Get the actual system year dynamically
            int currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR);
            // 3. Set the TextView text to the current year (overriding the XML value)
            textYear.setText(String.valueOf(currentYear));
        }
        // ... existing year code ...
        if (textYear != null) {
            int currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR);
            textYear.setText(String.valueOf(currentYear));
        }// --- Pulse Animation for Start Button ---
        View startButton = findViewById(R.id.start_button); // Ensure this ID matches your XML
        if (startButton != null) {
            android.view.animation.Animation pulse = android.view.animation.AnimationUtils.loadAnimation(this, R.anim.pulse_animation);
            startButton.startAnimation(pulse);
        }

        GestureDetector gestureDetector = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onDown(@NonNull MotionEvent e) {
                return true; // Required to detect flings!
            }

            @Override
            public boolean onFling(MotionEvent e1, @NonNull MotionEvent e2, float velocityX, float velocityY) {
                // Reduced thresholds for faster response
                final int SWIPE_THRESHOLD = 50;
                final int SWIPE_VELOCITY_THRESHOLD = 50;

                if (e1 == null) return false;

                float diffY = e2.getY() - e1.getY();
                float diffX = e2.getX() - e1.getX();

                if ((Math.abs(diffX) > Math.abs(diffY)) && (Math.abs(diffX) > SWIPE_THRESHOLD && Math.abs(velocityX) > SWIPE_VELOCITY_THRESHOLD)) {
                    if (diffX < 0) { // Swipe Left
                        startMainApp(findViewById(R.id.start_button));
                        return true;
                    }
                } else if (Math.abs(diffY) > SWIPE_THRESHOLD && Math.abs(velocityY) > SWIPE_VELOCITY_THRESHOLD) {
                    if (diffY < 0) { // Swipe Up
                        startMainApp(findViewById(R.id.start_button));
                        return true;
                    }
                }
                return false;
            }

        });

        // Attach the listener to the root view so it captures touches
        View rootView = findViewById(android.R.id.content);
        if (rootView != null) {
            rootView.setOnTouchListener((v, event) -> gestureDetector.onTouchEvent(event));
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Restart the pulse animation when returning to this screen
        View startButton = findViewById(R.id.start_button);
        if (startButton != null) {
            android.view.animation.Animation pulse = android.view.animation.AnimationUtils.loadAnimation(this, R.anim.pulse_animation);
            startButton.startAnimation(pulse);
        }
    }


    @Override
    public void onDestroy() {
        DatabaseHelper.getInstance(this).closeDB();
        super.onDestroy();
    }

    public void startMainApp(View view) {
        if (view != null) {
            view.clearAnimation();
        }

        // 1. Start the new Activity IMMEDIATELY
        Intent intent = new Intent(this, MainAppActivity.class);
        startActivity(intent);

        // 2. Initialize Database in a background thread so it doesn't freeze the UI
        new Thread(() -> {
            try {
                // This might take 1-2 seconds, but the UI won't freeze now
                DatabaseHelper.getInstance(getApplicationContext()).init();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }).start();
    }

}