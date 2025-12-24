package gz.rmbgysz.ahitat

import android.graphics.Typeface
import android.os.Bundle
import android.text.util.Linkify
import android.view.MenuItem
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar

class HelpActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        this.enableEdgeToEdge()
        setTheme(R.style.MainAppTheme)

        Iconify
            .with(AhitatIconModule())

        setContentView(R.layout.activity_help)
        val toolbar = findViewById<Toolbar?>(R.id.help_toolbar)
        setSupportActionBar(toolbar)

        val help_title1 = findViewById<TextView>(R.id.help_title1)
        val help_title2 = findViewById<TextView>(R.id.help_title2)
        val help_title3 = findViewById<TextView>(R.id.help_title3)
        val help_title4 = findViewById<TextView>(R.id.help_title4)
        val help_content1 = findViewById<TextView>(R.id.help_content1)
        val help_content2 = findViewById<TextView>(R.id.help_content2)
        val help_content3 = findViewById<TextView>(R.id.help_content3)
        val help_content4 = findViewById<TextView>(R.id.help_content4)
        val help_content5 = findViewById<TextView>(R.id.help_content5)
        val help_content6_tv = findViewById<TextView>(R.id.help_content6)
        val help_content7 = findViewById<TextView>(R.id.help_content7)

        val m_BOLD = "merriweather_bold.ttf"
        help_title1.setTypeface(Typeface.createFromAsset(getAssets(), m_BOLD))
        help_title2.setTypeface(Typeface.createFromAsset(getAssets(), m_BOLD))
        help_title3.setTypeface(Typeface.createFromAsset(getAssets(), m_BOLD))
        help_title4.setTypeface(Typeface.createFromAsset(getAssets(), m_BOLD))
        val m_REGULAR = "merriweather_regular.ttf"
        help_content1.setTypeface(Typeface.createFromAsset(getAssets(), m_REGULAR))
        help_content2.setTypeface(Typeface.createFromAsset(getAssets(), m_REGULAR))
        help_content3.setTypeface(Typeface.createFromAsset(getAssets(), m_REGULAR))
        help_content4.setTypeface(Typeface.createFromAsset(getAssets(), m_REGULAR))
        help_content5.setTypeface(Typeface.createFromAsset(getAssets(), m_REGULAR))
        help_content6_tv.setTypeface(Typeface.createFromAsset(getAssets(), m_REGULAR))
        help_content7.setTypeface(Typeface.createFromAsset(getAssets(), m_REGULAR))

        if (getSupportActionBar() != null) {
            getSupportActionBar()!!.setDisplayHomeAsUpEnabled(false)
            getSupportActionBar()!!.setDisplayShowHomeEnabled(false)
        }

        Linkify.addLinks(help_content6_tv, Linkify.EMAIL_ADDRESSES)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.getItemId() == android.R.id.home) finish()
        return super.onOptionsItemSelected(item)
    }
}

