package gz.rmbgysz.ahitat;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import android.view.MenuItem;
import android.graphics.Typeface;
import android.widget.TextView;

public class InfoActivity extends AppCompatActivity {

    TextView info_title, info_title1, info_content, info_content1;

    private final String M_REGULAR;

    {
        M_REGULAR = "merriweather_regular.ttf";
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setTheme(R.style.MainAppTheme);
        setContentView(R.layout.activity_info);
        Toolbar toolbar = findViewById(R.id.info_toolbar);
        setSupportActionBar(toolbar);

        info_title= findViewById(R.id.info_title);
        info_title1= findViewById(R.id.info_title1);
        info_content= findViewById(R.id.info_content);
        info_content1= findViewById(R.id.info_content1);

        String m_BOLD = "merriweather_bold.ttf";
        info_title.setTypeface(Typeface.createFromAsset(getAssets(), m_BOLD));
        info_title1.setTypeface(Typeface.createFromAsset(getAssets(), m_BOLD));
        info_content.setTypeface(Typeface.createFromAsset(getAssets(), M_REGULAR));
        info_content1.setTypeface(Typeface.createFromAsset(getAssets(), M_REGULAR));


        info_title1.setText(String.format("%s %s", getString(R.string.info_versiontitle), BuildConfig.VERSION_NAME));

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(false);
            getSupportActionBar().setDisplayShowHomeEnabled(false);
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home)
            finish();
        return super.onOptionsItemSelected(item);
    }

}
