package gz.rmbgysz.ahitat;

import android.content.Intent;
import android.content.pm.ActivityInfo;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatDelegate;
import android.view.View;
import android.widget.TextView;

import java.io.IOException;

public class MainActivity extends AppCompatActivity {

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
    }

    @Override
    public void onDestroy() {
        DatabaseHelper.getInstance(this).closeDB();
        super.onDestroy();
    }

    public void startMainApp(View view) {
        try {
            DatabaseHelper.getInstance(this).init();
            Intent intent = new Intent(this, MainAppActivity.class);
            startActivity(intent);
        } catch (IOException ioe) {
            throw new Error("Unable to create database");
        }
    }
}