package gz.rmbgysz.ahitat;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.text.util.Linkify;
import android.view.MenuItem;
import android.graphics.Typeface;
import android.widget.TextView;

public class HelpActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setTheme(R.style.MainAppTheme);

        Iconify
                .with(new AhitatIconModule());

        setContentView(R.layout.activity_help);
        Toolbar toolbar = findViewById(R.id.help_toolbar);
        setSupportActionBar(toolbar);

        TextView help_title1 = findViewById(R.id.help_title1);
        TextView help_title2 = findViewById(R.id.help_title2);
        TextView help_title3 = findViewById(R.id.help_title3);
        TextView help_title4 = findViewById(R.id.help_title4);
        TextView help_content1 = findViewById(R.id.help_content1);
        TextView help_content2 = findViewById(R.id.help_content2);
        TextView help_content3 = findViewById(R.id.help_content3);
        TextView help_content4 = findViewById(R.id.help_content4);
        TextView help_content5 = findViewById(R.id.help_content5);
        TextView help_content6_tv = findViewById(R.id.help_content6);
        TextView help_content7 = findViewById(R.id.help_content7);

        String m_BOLD = "merriweather_bold.ttf";
        help_title1.setTypeface(Typeface.createFromAsset(getAssets(), m_BOLD));
        help_title2.setTypeface(Typeface.createFromAsset(getAssets(), m_BOLD));
        help_title3.setTypeface(Typeface.createFromAsset(getAssets(), m_BOLD));
        help_title4.setTypeface(Typeface.createFromAsset(getAssets(), m_BOLD));
        String m_REGULAR = "merriweather_regular.ttf";
        help_content1.setTypeface(Typeface.createFromAsset(getAssets(), m_REGULAR));
        help_content2.setTypeface(Typeface.createFromAsset(getAssets(), m_REGULAR));
        help_content3.setTypeface(Typeface.createFromAsset(getAssets(), m_REGULAR));
        help_content4.setTypeface(Typeface.createFromAsset(getAssets(), m_REGULAR));
        help_content5.setTypeface(Typeface.createFromAsset(getAssets(), m_REGULAR));
        help_content6_tv.setTypeface(Typeface.createFromAsset(getAssets(), m_REGULAR));
        help_content7.setTypeface(Typeface.createFromAsset(getAssets(), m_REGULAR));

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(false);
            getSupportActionBar().setDisplayShowHomeEnabled(false);
        }

       Linkify.addLinks(help_content6_tv, Linkify.EMAIL_ADDRESSES);

    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home)
            finish();
        return super.onOptionsItemSelected(item);
    }


}

