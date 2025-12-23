package gz.rmbgysz.ahitat

import android.graphics.Typeface
import android.os.Bundle
import android.text.util.Linkify
import android.view.MenuItem
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar

class InfoActivity : AppCompatActivity() {

    private lateinit var infoTitle: TextView
    private lateinit var infoTitle1: TextView
    private lateinit var infoTitle2: TextView
    private lateinit var helpTitle7: TextView
    private lateinit var helpContent10: TextView
    private lateinit var infoContent: TextView
    private lateinit var infoContent1: TextView
    private lateinit var infoContentSponsor: TextView

    private val mRegular = "merriweather_regular.ttf"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setTheme(R.style.MainAppTheme)
        setContentView(R.layout.activity_info)
        val toolbar = findViewById<Toolbar>(R.id.info_toolbar)
        setSupportActionBar(toolbar)

        infoTitle = findViewById(R.id.info_title)
        infoTitle1 = findViewById(R.id.info_title1)
        infoContent = findViewById(R.id.info_content)
        infoContent1 = findViewById(R.id.info_content1)
        infoTitle2 = findViewById(R.id.info_title2)
        infoContentSponsor = findViewById(R.id.info_content_sponsor)
        helpTitle7 = findViewById(R.id.help_title7)
        helpContent10 = findViewById(R.id.help_content10)

        val mBold = "merriweather_bold.ttf"
        infoTitle.typeface = Typeface.createFromAsset(assets, mBold)
        infoTitle1.typeface = Typeface.createFromAsset(assets, mBold)
        infoTitle2.typeface = Typeface.createFromAsset(assets, mBold)
        infoContent.typeface = Typeface.createFromAsset(assets, mRegular)
        infoContent1.typeface = Typeface.createFromAsset(assets, mRegular)
        infoContentSponsor.typeface = Typeface.createFromAsset(assets, mRegular)
        helpTitle7.typeface = Typeface.createFromAsset(assets, mBold)
        helpContent10.typeface = Typeface.createFromAsset(assets, mRegular)

        infoTitle1.text = getString(
            R.string.info_title1,
            getString(R.string.info_versiontitle),
            BuildConfig.VERSION_NAME
        )

        supportActionBar?.setDisplayHomeAsUpEnabled(false)
        supportActionBar?.setDisplayShowHomeEnabled(false)

        Linkify.addLinks(helpContent10, Linkify.EMAIL_ADDRESSES)
        Linkify.addLinks(infoContent, Linkify.EMAIL_ADDRESSES)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
        }
        return super.onOptionsItemSelected(item)
    }
}