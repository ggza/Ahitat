package gz.rmbgysz.ahitat;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.text.util.Linkify;
import android.view.MenuItem;
import android.graphics.Typeface;
import android.widget.TextView;

public class InfoActivity extends AppCompatActivity {

    TextView info_title, info_title1, info_title2, help_title7, help_content10, info_content, info_content1, info_content_sponsor;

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
        info_title2= findViewById(R.id.info_title2);
        info_content_sponsor= findViewById(R.id.info_content_sponsor);
        help_title7 = findViewById(R.id.help_title7);
        help_content10 = findViewById(R.id.help_content10);

        String m_BOLD = "merriweather_bold.ttf";
        info_title.setTypeface(Typeface.createFromAsset(getAssets(), m_BOLD));
        info_title1.setTypeface(Typeface.createFromAsset(getAssets(), m_BOLD));
        info_title2.setTypeface(Typeface.createFromAsset(getAssets(), m_BOLD));
        info_content.setTypeface(Typeface.createFromAsset(getAssets(), M_REGULAR));
        info_content1.setTypeface(Typeface.createFromAsset(getAssets(), M_REGULAR));
        info_content_sponsor.setTypeface(Typeface.createFromAsset(getAssets(), M_REGULAR));
        help_title7.setTypeface(Typeface.createFromAsset(getAssets(), m_BOLD));
        help_content10.setTypeface(Typeface.createFromAsset(getAssets(), M_REGULAR));

        info_title1.setText(String.format("%s %s", getString(R.string.info_versiontitle), BuildConfig.VERSION_NAME));

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(false);
            getSupportActionBar().setDisplayShowHomeEnabled(false);
        }

        Linkify.addLinks(help_content10, Linkify.EMAIL_ADDRESSES);
        Linkify.addLinks(info_content, Linkify.EMAIL_ADDRESSES);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home)
            finish();
        return super.onOptionsItemSelected(item);
    }

}
