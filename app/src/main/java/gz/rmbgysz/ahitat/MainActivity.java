package gz.rmbgysz.ahitat;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

public class MainActivity extends AppCompatActivity {

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable slideOutRunnable = () -> startMainApp(null);

    @SuppressLint("ClickableViewAccessibility")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        AppCompatDelegate.setCompatVectorFromResourcesEnabled(true);
        setContentView(R.layout.activity_main);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);

        ImageView startButton = findViewById(R.id.start_button);
//        if (startButton != null) {
//            Animation pulse = AnimationUtils.loadAnimation(this, R.anim.pulse_animation);
//            startButton.startAnimation(pulse);
//        }

        TextView textYear = findViewById(R.id.textYear);
        if (textYear != null) { // 2. Get the actual system year dynamically
            int currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR);
            // 3. Set the TextView text to the current year (overriding the XML value)
            textYear.setText("\u00A9 " + currentYear);
        }

        GestureDetector gestureDetector = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onDown(@NonNull MotionEvent e) {
                return true; // Required to detect flings!
            }

            @Override
            public boolean onSingleTapUp(@NonNull MotionEvent e) {
                startMainApp(null);
                return true;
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
        // Start/Restart the timer when the activity becomes visible
        handler.postDelayed(slideOutRunnable, 2000);
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Stop the timer if the activity is no longer in the foreground
        handler.removeCallbacks(slideOutRunnable);
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacks(slideOutRunnable);
        DatabaseHelper.getInstance(this).closeDB();
        super.onDestroy();
    }

    public void startMainApp(View view) {
        handler.removeCallbacks(slideOutRunnable);
        DatabaseHelper.getInstance(this).init();
        Intent intent = new Intent(this, MainAppActivity.class);
        startActivity(intent);
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
    }
}
