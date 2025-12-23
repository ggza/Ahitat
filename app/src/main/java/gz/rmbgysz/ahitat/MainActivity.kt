package gz.rmbgysz.ahitat

import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.ActivityInfo
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import java.util.Calendar
import kotlin.math.abs

class MainActivity : AppCompatActivity() {

    private val handler = Handler(Looper.getMainLooper())
    private val slideOutRunnable = Runnable { startMainApp() }

    @SuppressLint("ClickableViewAccessibility", "SetTextI18n")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        AppCompatDelegate.setCompatVectorFromResourcesEnabled(true)
        setContentView(R.layout.activity_main)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED

        findViewById<View>(R.id.start_button)

        val textYear = findViewById<TextView>(R.id.textYear)
        textYear?.text = "© " + Calendar.getInstance().get(Calendar.YEAR)

        val gestureDetector = GestureDetector(this, object : GestureDetector.SimpleOnGestureListener() {
            override fun onDown(e: MotionEvent): Boolean {
                return true // Required to detect flings!
            }

            override fun onSingleTapUp(e: MotionEvent): Boolean {
                startMainApp()
                return true
            }

            override fun onFling(e1: MotionEvent?, e2: MotionEvent, velocityX: Float, velocityY: Float): Boolean {
                // Reduced thresholds for faster response
                val swipeThreshold = 50
                val swipeVelocityThreshold = 50

                if (e1 == null) return false

                val diffY = e2.y - e1.y
                val diffX = e2.x - e1.x

                if (abs(diffX) > abs(diffY) && abs(diffX) > swipeThreshold && abs(velocityX) > swipeVelocityThreshold) {
                    if (diffX < 0) { // Swipe Left
                        startMainApp()
                        return true
                    }
                } else if (abs(diffY) > swipeThreshold && abs(velocityY) > swipeVelocityThreshold) {
                    if (diffY < 0) { // Swipe Up
                        startMainApp()
                        return true
                    }
                }
                return false
            }
        })

        // Attach the listener to the root view so it captures touches
        val rootView = findViewById<View>(android.R.id.content)
        rootView?.setOnTouchListener { _, event -> gestureDetector.onTouchEvent(event) }
    }

    override fun onResume() {
        super.onResume()
        // Start/Restart the timer when the activity becomes visible
        handler.postDelayed(slideOutRunnable, 3000)
    }

    override fun onPause() {
        super.onPause()
        // Stop the timer if the activity is no longer in the foreground
        handler.removeCallbacks(slideOutRunnable)
    }

    override fun onDestroy() {
        handler.removeCallbacks(slideOutRunnable)
        super.onDestroy()
    }

    fun startMainApp() {
        handler.removeCallbacks(slideOutRunnable)
        val intent = Intent(this, MainAppActivity::class.java)
        startActivity(intent)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            overrideActivityTransition(OVERRIDE_TRANSITION_OPEN, R.anim.slide_in_right, R.anim.slide_out_left)
        } else {
            @Suppress("DEPRECATION")
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
        }
    }

}