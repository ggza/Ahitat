package gz.rmbgysz.ahitat

import android.annotation.SuppressLint
import android.app.DatePickerDialog
import android.app.Dialog
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Typeface
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Bundle
import android.os.StrictMode
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.TextPaint
import android.text.style.AbsoluteSizeSpan
import android.text.style.MetricAffectingSpan
import android.view.GestureDetector
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.animation.Animation
import android.view.animation.AnimationUtils
import android.widget.Button
import android.widget.DatePicker
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import androidx.core.graphics.toColorInt
import androidx.core.view.WindowCompat
import androidx.fragment.app.DialogFragment
import com.getbase.floatingactionbutton.FloatingActionButton
import com.getbase.floatingactionbutton.FloatingActionsMenu
import com.google.android.material.snackbar.Snackbar
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.text.ParseException
import java.util.Locale
import kotlin.math.abs

@Suppress("DEPRECATION")
class MainAppActivity : AppCompatActivity(), DatePickerDialog.OnDateSetListener, ShareTypeListenerInterface {

    private val favoritesLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { refreshActivity() }

    private lateinit var actualDate: TextView
    private lateinit var delelott: TextView
    private lateinit var delutan: TextView
    private lateinit var amTitle: TextView
    private lateinit var amVerse: TextView
    private lateinit var amDailyDevotion: TextView
    private lateinit var amDailyDevotionAuthor: TextView
    private lateinit var bibleLecture: TextView
    private lateinit var prayer: TextView
    private lateinit var pmTitle: TextView
    private lateinit var pmVerse: TextView
    private lateinit var pmDailyDevotion: TextView
    private lateinit var pmDailyDevotionAuthor: TextView

    private lateinit var mGestureDetector: GestureDetector

    private var x1: Float = 0.0f
    private var y1: Float = 0.0f

    private lateinit var playPauseBtnAM: Button
    private lateinit var playPauseBtnPM: Button
    private var currentActiveButton: Button? = null
    private var mediaPlayer: MediaPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContentView(R.layout.main_app_activity)

        initSwipeNavigation()

        val windowInsetsController =
            WindowCompat.getInsetsController(window, window.decorView)

        windowInsetsController.isAppearanceLightStatusBars = true
        windowInsetsController.isAppearanceLightNavigationBars = true

        setTheme(R.style.MainAppTheme)
        setContentView(R.layout.main_app_activity)

        val titleFont = Typeface.createFromAsset(assets, "gripen.ttf")
        val titleText = getString(R.string.main_app__activity_title)

        val builder = SpannableStringBuilder(titleText)

        builder.setSpan(object : MetricAffectingSpan() {
            override fun updateMeasureState(p: TextPaint) {
                p.typeface = titleFont
            }

            override fun updateDrawState(tp: TextPaint) {
                tp.typeface = titleFont
            }
        }, 0, titleText.length, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)

        builder.setSpan(AbsoluteSizeSpan(40, true), 0, titleText.length, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)

        title = builder

        val toolbarView = findViewById<Toolbar>(R.id.toolbar)
        val iconView = ImageView(this)
        iconView.setImageResource(R.drawable.ahitat_logo) // Ensure this resource exists
        iconView.setColorFilter(android.graphics.Color.WHITE) // Ensure tint is white

        toolbarView.addView(iconView, layoutParams)

        actualDate = findViewById(R.id.actual_date)
        delelott = findViewById(R.id.delelott)
        delutan = findViewById(R.id.delutan)
        amTitle = findViewById(R.id.amTitle)
        amVerse = findViewById(R.id.amVerse)
        amDailyDevotion = findViewById(R.id.amDailyDevotion)
        amDailyDevotionAuthor = findViewById(R.id.amDailyDevotionAuthor)
        bibleLecture = findViewById(R.id.bibleLecture)
        prayer = findViewById(R.id.prayer)
        pmTitle = findViewById(R.id.pmTitle)
        pmVerse = findViewById(R.id.pmVerse)
        pmDailyDevotion = findViewById(R.id.pmDailyDevotion)
        pmDailyDevotionAuthor = findViewById(R.id.pmDailyDevotionAuthor)

        val mRegular = "merriweather_regular.ttf"
        actualDate.typeface = Typeface.createFromAsset(assets, mRegular)
        delelott.typeface = Typeface.createFromAsset(assets, mRegular)
        delutan.typeface = Typeface.createFromAsset(assets, mRegular)
        val mBold = "merriweather_bold.ttf"
        amTitle.typeface = Typeface.createFromAsset(assets, mBold)
        val mItalic = "merriweather_italic.ttf"
        amVerse.typeface = Typeface.createFromAsset(assets, mItalic)
        amDailyDevotion.typeface = Typeface.createFromAsset(assets, mRegular)
        amDailyDevotionAuthor.typeface = Typeface.createFromAsset(assets, mItalic)
        bibleLecture.typeface = Typeface.createFromAsset(assets, mItalic)
        prayer.typeface = Typeface.createFromAsset(assets, mItalic)
        pmTitle.typeface = Typeface.createFromAsset(assets, mBold)
        pmVerse.typeface = Typeface.createFromAsset(assets, mItalic)
        pmDailyDevotion.typeface = Typeface.createFromAsset(assets, mRegular)
        pmDailyDevotionAuthor.typeface = Typeface.createFromAsset(assets, mItalic)

        val toolbar = this.findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        supportActionBar?.setDisplayHomeAsUpEnabled(false) // Hides the back/menu arrow
        supportActionBar?.setHomeButtonEnabled(false)      // Disables the click area

        refreshTextViews(DatabaseHelper.getInstance(this).getDailyDevotionByDate(DateManager.getDateString()))

        initSwipeNavigation()

        val parentLayout = findViewById<View>(R.id.content_main_app)
        val snackbar = Snackbar.make(parentLayout, "Húzd el jobbra vagy balra a lapozáshoz!", Snackbar.LENGTH_SHORT)
        snackbar.addCallback(object : Snackbar.Callback() {
            val originalBottomMarginDp = 55

            override fun onShown(sb: Snackbar) {
                super.onShown(sb)
                val fabMenu = findViewById<View>(R.id.fab_menu)
                val container = fabMenu?.parent as? View
                val params = container?.layoutParams as? android.view.ViewGroup.MarginLayoutParams
                if (params != null) {
                    val originalPx = (originalBottomMarginDp * resources.displayMetrics.density).toInt()
                    params.bottomMargin = originalPx + sb.view.height
                    container.layoutParams = params
                }
            }

            override fun onDismissed(sb: Snackbar, event: Int) {
                super.onDismissed(sb, event)
                val fabMenu = findViewById<View>(R.id.fab_menu)
                val container = fabMenu?.parent as? View
                val params = container?.layoutParams as? android.view.ViewGroup.MarginLayoutParams
                if (params != null) {
                    params.bottomMargin = (originalBottomMarginDp * resources.displayMetrics.density).toInt()
                    container.layoutParams = params
                }
            }
        })

        snackbar.setActionTextColor(ContextCompat.getColor(this, R.color.lightBlue))
        snackbar.setAction("OK") { snackbar.dismiss() }
        snackbar.show()

        setupFloatingActionMenu()

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                val fabMenu = findViewById<FloatingActionsMenu>(R.id.fab_menu)
                if (fabMenu != null && fabMenu.isExpanded) {
                    fabMenu.collapse() // Close menu if open
                } else {
                    isEnabled = false // Disable callback to let default behavior happen
                    onBackPressedDispatcher.onBackPressed() // Exit app
                }
            }
        })

        playPauseBtnAM = findViewById(R.id.idBtnPlayPauseAM)

        playPauseBtnAM.setOnClickListener {
            if (mediaPlayer?.isPlaying == true) {
                pauseAudio()
            } else {
                val currentDate = DateManager.getDateString()
                val audioUrl = generateAudioUrl(currentDate, "am")

                if (audioUrl.isNotEmpty()) {
                    playAudio(audioUrl, playPauseBtnAM)
                }
            }
        }

        playPauseBtnPM = findViewById(R.id.idBtnPlayPausePM)

        playPauseBtnPM.setOnClickListener {
            if (currentActiveButton != null && currentActiveButton != playPauseBtnPM && mediaPlayer != null) {
                stopAudio()
            }

            if (mediaPlayer?.isPlaying == true) {
                pauseAudio()
            } else {
                val currentDate = DateManager.getDateString()
                val audioUrl = generateAudioUrl(currentDate, "pm")

                if (audioUrl.isNotEmpty()) {
                    playAudio(audioUrl, playPauseBtnPM)
                }
            }
        }
    }

    private val layoutParams: Toolbar.LayoutParams
        get() {
            val iconSizeInDp = 36
            val sizeInPixels = (iconSizeInDp * resources.displayMetrics.density).toInt()

            val params = Toolbar.LayoutParams(
                sizeInPixels,
                sizeInPixels,
                Gravity.END or Gravity.CENTER_VERTICAL
            )

            val marginInPixels = (16 * resources.displayMetrics.density).toInt()
            params.marginEnd = marginInPixels
            return params
        }

    private fun generateAudioUrl(dateString: String?, timeOfDay: String?): String {
        if (dateString.isNullOrEmpty() || timeOfDay == null) {
            return ""
        }

        val baseUrl = "https://rmbgysz.ro/sites/default/files/hangosahitat/"
        val fileSuffix = if (timeOfDay == "am") "_de.m4a" else "_du.m4a"

        return baseUrl + dateString + fileSuffix
    }

    private fun doesUrlExist(urlString: String): Boolean {
        val oldPolicy = StrictMode.getThreadPolicy()
        StrictMode.setThreadPolicy(
            StrictMode.ThreadPolicy.Builder(oldPolicy)
                .permitNetwork()
                .build()
        )

        var exists: Boolean
        try {
            val url = URL(urlString)
            val huc = url.openConnection() as HttpURLConnection
            huc.requestMethod = "HEAD"
            huc.connectTimeout = 5000
            huc.readTimeout = 5000
            huc.connect()
            exists = huc.responseCode == HttpURLConnection.HTTP_OK
            huc.disconnect()
        } catch (e: IOException) {
            android.util.Log.w("MainAppActivity", "URL existence check failed for: $urlString", e)
            exists = false
        } finally {
            StrictMode.setThreadPolicy(oldPolicy)
        }
        return exists
    }

    private fun playAudio(audioUrl: String, btnToControl: Button) {
        currentActiveButton = btnToControl

        if (mediaPlayer == null) {
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                @Suppress("DEPRECATION")
                setAudioStreamType(AudioManager.STREAM_MUSIC)
                try {
                    setDataSource(audioUrl)
                    prepareAsync()
                } catch (e: IOException) {
                    android.util.Log.e("MainAppActivity", "Error setting data source", e)
                    Toast.makeText(this@MainAppActivity, "Hiba a hanganyag betöltésekor.", Toast.LENGTH_SHORT).show()
                    release()
                    mediaPlayer = null
                    currentActiveButton = null
                    return
                }

                setOnPreparedListener { mp ->
                    mp.start()
                    currentActiveButton?.setCompoundDrawablesWithIntrinsicBounds(0, R.drawable.pause_circle, 0, 0)
                }

                setOnCompletionListener {
                    currentActiveButton?.setCompoundDrawablesWithIntrinsicBounds(0, R.drawable.play_circle, 0, 0)
                    currentActiveButton = null
                }
            }
        } else if (mediaPlayer?.isPlaying == false) {
            mediaPlayer?.start()
            currentActiveButton?.setCompoundDrawablesWithIntrinsicBounds(0, R.drawable.pause_circle, 0, 0)
        }
    }

    private fun pauseAudio() {
        if (mediaPlayer?.isPlaying == true) {
            mediaPlayer?.pause()
            currentActiveButton?.setCompoundDrawablesWithIntrinsicBounds(0, R.drawable.play_circle, 0, 0)
        }
    }

    private fun stopAudio() {
        mediaPlayer?.let {
            if (it.isPlaying) {
                it.stop()
            }
            it.release()
            mediaPlayer = null

            playPauseBtnAM.setCompoundDrawablesWithIntrinsicBounds(0, R.drawable.play_circle, 0, 0)
            playPauseBtnPM.setCompoundDrawablesWithIntrinsicBounds(0, R.drawable.play_circle, 0, 0)
            currentActiveButton = null
        }
    }

    fun refreshActivity() {
        refreshTextViews(DatabaseHelper.getInstance(this).getDailyDevotionByDate(DateManager.getDateString()))
    }

    private fun refreshTextViews(devItem: DailyDevotion?) {
        updateFavoritesIcon()

        val playPauseBtnAM = findViewById<Button>(R.id.idBtnPlayPauseAM)
        val playPauseBtnPM = findViewById<Button>(R.id.idBtnPlayPausePM)
        val currentDate = DateManager.getDateString()

        if (devItem == null) {
            fillTextViewsWithEmptyText()
            Toast.makeText(this, "${getString(R.string.notfounddailydevotion)} ($currentDate)", Toast.LENGTH_SHORT).show()
        } else {
            setTextViews(DateManager.getFormattedDateWithDayName(this), devItem)
        }

        playPauseBtnAM.visibility = View.GONE
        playPauseBtnPM.visibility = View.GONE

        val audioUrlAM = generateAudioUrl(currentDate, "am")
        val audioUrlPM = generateAudioUrl(currentDate, "pm")

        Thread {
            val amExists = doesUrlExist(audioUrlAM)
            val pmExists = doesUrlExist(audioUrlPM)

            runOnUiThread {
                if (amExists) {
                    playPauseBtnAM.visibility = View.VISIBLE
                }
                if (pmExists) {
                    playPauseBtnPM.visibility = View.VISIBLE
                }
            }
        }.start()
    }

    private fun setTextViews(actualDateString: String, item: DailyDevotion) {
        findViewById<TextView>(R.id.actual_date).text = actualDateString
        findViewById<TextView>(R.id.amTitle).text = item.formattedAmTitle
        findViewById<TextView>(R.id.amVerse).text = item.formattedAmVerse
        findViewById<TextView>(R.id.amDailyDevotion).text = item.formattedAmDailyDevotion
        findViewById<TextView>(R.id.amDailyDevotionAuthor).text = item.formattedAmDailyDevotionAuthor

        val bibleLecture = findViewById<TextView>(R.id.bibleLecture)
        val prayer = findViewById<TextView>(R.id.prayer)

        updateVisibilityBasedOnContent(item, bibleLecture, prayer)

        bibleLecture.text = item.formattedBibleLecture
        prayer.text = item.formattedPrayer

        findViewById<TextView>(R.id.pmTitle).text = item.formattedPmTitle
        findViewById<TextView>(R.id.pmVerse).text = item.formattedPmVerse
        findViewById<TextView>(R.id.pmDailyDevotion).text = item.formattedPmDailyDevotion
        findViewById<TextView>(R.id.pmDailyDevotionAuthor).text = item.formattedPmDailyDevotionAuthor

        findViewById<TextView>(R.id.delelott).visibility = View.VISIBLE
        findViewById<TextView>(R.id.delutan).visibility = View.VISIBLE
    }

    private fun updateVisibilityBasedOnContent(item: DailyDevotion, bibleLecture: TextView?, prayer: TextView?) {
        if (bibleLecture == null || prayer == null) return

        if (item.formattedBibleLecture.isEmpty()) {
            bibleLecture.visibility = View.GONE
            prayer.visibility = View.GONE
        } else {
            bibleLecture.visibility = View.VISIBLE
            prayer.visibility = View.VISIBLE
        }
    }

    private fun fillTextViewsWithEmptyText() {
        findViewById<TextView>(R.id.actual_date).text = ""
        findViewById<TextView>(R.id.amTitle).text = ""
        findViewById<TextView>(R.id.amVerse).text = ""
        findViewById<TextView>(R.id.amDailyDevotion).text = ""
        findViewById<TextView>(R.id.amDailyDevotionAuthor).text = ""
        findViewById<TextView>(R.id.pmTitle).text = ""
        findViewById<TextView>(R.id.pmVerse).text = ""
        findViewById<TextView>(R.id.pmDailyDevotion).text = ""
        findViewById<TextView>(R.id.pmDailyDevotionAuthor).text = ""

        findViewById<TextView>(R.id.bibleLecture).visibility = View.GONE
        findViewById<TextView>(R.id.prayer).visibility = View.GONE
        findViewById<TextView>(R.id.delelott).visibility = View.GONE
        findViewById<TextView>(R.id.delutan).visibility = View.GONE
    }

    private fun setupFloatingActionMenu() {
        val fabLecture = findViewById<FloatingActionButton>(R.id.fab_actual_lecture)
        fabLecture?.setOnClickListener {
            DateManager.setActualDate()
            refreshTextViews(DatabaseHelper.getInstance(this).getDailyDevotionByDate(DateManager.getDateString()))
            findViewById<FloatingActionsMenu>(R.id.fab_menu).collapse()
        }

        val fabSearch = findViewById<FloatingActionButton>(R.id.fab_search_date)
        fabSearch?.setOnClickListener {
            val newFragment = DatePickerFragment()
            var bundle: Bundle? = null
            try {
                bundle = bundleForDatePicker
            } catch (e: ParseException) {
                android.util.Log.e("MainAppActivity", "Error parsing date for DatePicker", e)
                Toast.makeText(this@MainAppActivity, "Hiba a dátumválasztó megnyitásakor.", Toast.LENGTH_SHORT).show()
            }

            if (bundle != null) {
                newFragment.arguments = bundle
                newFragment.show(supportFragmentManager, "datePicker")
            }
            findViewById<FloatingActionsMenu>(R.id.fab_menu).collapse()
        }

        val fabShare = findViewById<FloatingActionButton>(R.id.fab_share)
        fabShare?.setOnClickListener {
            val newChoice = ChoiceDialogFragment()
            newChoice.show(supportFragmentManager, "choseDailyDevotionType")
            findViewById<FloatingActionsMenu>(R.id.fab_menu).collapse()
        }

        val fabOpenFavorites = findViewById<FloatingActionButton>(R.id.fab_open_favorites)
        fabOpenFavorites?.setOnClickListener {
            val intent = Intent(this, FavoritesActivity::class.java)
            favoritesLauncher.launch(intent)
            findViewById<FloatingActionsMenu>(R.id.fab_menu).collapse()
        }

        val fabInfo = findViewById<FloatingActionButton>(R.id.fab_info)
        fabInfo?.setOnClickListener { view ->
            val intent = Intent(view.context, InfoActivity::class.java)
            startActivity(intent)
        }

        val fabStandalone = findViewById<View>(R.id.fab_add_to_favorites_standalone)
        fabStandalone?.setOnClickListener { addToFavorites() }
    }

    @SuppressLint("SetTextI18n")
    private fun addToFavorites() {
        val dateString = DateManager.getDateString()
        if (DatabaseHelper.getInstance(this).getDailyDevotionByDate(dateString) != null) {
            val isFavorite = DatabaseHelper.getInstance(this).isFavorite(dateString)
            val inserted: Boolean

            if (isFavorite) {
                DatabaseHelper.getInstance(this).deleteFavorite(dateString)
                inserted = false
            } else {
                inserted = DatabaseHelper.getInstance(this).insertFavoriteIfNotExist(dateString)
            }

            val toastLayout = LinearLayout(this)
            toastLayout.orientation = LinearLayout.HORIZONTAL
            toastLayout.setPadding(32, 24, 32, 24)
            toastLayout.gravity = Gravity.CENTER_VERTICAL

            val shape = android.graphics.drawable.GradientDrawable()
            shape.setColor("#CC444444".toColorInt())
            shape.cornerRadius = 48f
            toastLayout.background = shape

            val iconView = ImageView(this)
            val iconRes = if (inserted) R.drawable.ahitat_logo else android.R.drawable.ic_dialog_info
            iconView.setImageResource(iconRes)
            iconView.setColorFilter(android.graphics.Color.WHITE)
            toastLayout.addView(iconView)

            val textView = TextView(this)
            textView.setTextColor(android.graphics.Color.WHITE)
            textView.textSize = 16f
            textView.setPadding(24, 0, 0, 0)

            if (inserted) {
                textView.text = getString(R.string.kedvencekhez_hozzaadva) + DateManager.getFormattedDateWithDayName(this)
            } else {
                textView.text = getString(R.string.eltavolitva_a_kedvencek_kozul)
            }
            toastLayout.addView(textView)

            val toast = Toast(applicationContext)
            toast.setGravity(Gravity.CENTER, 0, 0)
            toast.duration = Toast.LENGTH_SHORT
            toast.view = toastLayout
            toast.show()

            updateFavoritesIcon()
        }
    }

    private fun updateFavoritesIcon() {
        val dateString = DateManager.getDateString()
        val isFavorite = DatabaseHelper.getInstance(this).isFavorite(dateString)
        val fabStandalone = findViewById<FloatingActionButton>(R.id.fab_add_to_favorites_standalone)
        if (isFavorite) {
            fabStandalone.setIcon(R.drawable.ic_heart_filled_white)
        } else {
            fabStandalone.setIcon(R.drawable.ic_heart_linear_white)
        }
    }

    private val bundleForDatePicker: Bundle
        @Throws(ParseException::class)
        get() = Bundle().apply {
            putInt("year", DateManager.getYear())
            putInt("month", DateManager.getMonth())
            putInt("day", DateManager.getDay())
            putLong("minDate", DateManager.getMinDate())
            putLong("maxDate", DateManager.getMaxDate())
        }

    private fun initSwipeNavigation() {
        mGestureDetector = GestureDetector(this, object : GestureDetector.SimpleOnGestureListener() {
            override fun onDown(e: MotionEvent): Boolean {
                return true
            }

            override fun onFling(e1: MotionEvent?, e2: MotionEvent, velocityX: Float, velocityY: Float): Boolean {
                if (e1 == null) return false
                try {
                    val diffY = e2.y - e1.y
                    val diffX = e2.x - e1.x

                    val contentView = findViewById<View>(R.id.content_main_app)

                    if (abs(diffX) > abs(diffY)) {
                        if (abs(diffX) > 100 && abs(velocityX) > 100) {
                            val (animOut, animIn, isNextDay) = if (diffX > 0) {
                                Triple(AnimationUtils.loadAnimation(this@MainAppActivity, R.anim.slide_out_right),
                                    AnimationUtils.loadAnimation(this@MainAppActivity, R.anim.slide_in_left),
                                    false)
                            } else {
                                Triple(AnimationUtils.loadAnimation(this@MainAppActivity, R.anim.slide_out_left),
                                    AnimationUtils.loadAnimation(this@MainAppActivity, R.anim.slide_in_right),
                                    true)
                            }

                            stopAudio()

                            animOut.setAnimationListener(object : Animation.AnimationListener {
                                override fun onAnimationStart(animation: Animation) {}

                                override fun onAnimationEnd(animation: Animation) {
                                    if (isNextDay) {
                                        DateManager.stepToNextDay()
                                    } else {
                                        DateManager.stepToPreviousDay()
                                    }

                                    refreshTextViews(DatabaseHelper.getInstance(this@MainAppActivity)
                                        .getDailyDevotionByDate(DateManager.getDateString()))

                                    contentView.startAnimation(animIn)
                                }

                                override fun onAnimationRepeat(animation: Animation) {}
                            })

                            contentView.startAnimation(animOut)

                            return true
                        }
                    }
                } catch (exception: Exception) {
                    android.util.Log.e("MainAppActivity", "Error processing swipe gesture", exception)
                }
                return false
            }
        })

        val contentView = findViewById<View>(R.id.content_main_app)
        contentView.overScrollMode = View.OVER_SCROLL_NEVER
    }

    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        mGestureDetector.onTouchEvent(ev)

        when (ev.action) {
            MotionEvent.ACTION_DOWN -> {
                x1 = ev.x
                y1 = ev.y
            }
            MotionEvent.ACTION_MOVE -> {
                val x2 = ev.x
                val y2 = ev.y
                val dx = x2 - x1
                val dy = y2 - y1

                if (abs(dx) > abs(dy)) {
                    return true
                }
            }
        }

        return super.dispatchTouchEvent(ev)
    }

    override fun onDateSet(view: DatePicker, year: Int, month: Int, dayOfMonth: Int) {
        try {
            stopAudio()
            DateManager.setDate(year, month, dayOfMonth)
            refreshTextViews(DatabaseHelper.getInstance(this).getDailyDevotionByDate(DateManager.getDateString()))
        } catch (_: ParseException) {
            Toast.makeText(view.context, R.string.datesettingerror, Toast.LENGTH_SHORT).show()
        }
    }

    class DatePickerFragment : DialogFragment() {
        override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
            Locale.setDefault(Locale.forLanguageTag("hu"))

            val year = arguments?.getInt("year")!!
            val month = arguments?.getInt("month")!!
            val day = arguments?.getInt("day")!!
            val minDate = arguments?.getLong("minDate")!!
            val maxDate = arguments?.getLong("maxDate")!!
            val dpd = DatePickerDialog(
                requireActivity(), R.style.DatepickerTheme,
                activity as DatePickerDialog.OnDateSetListener?, year, month, day
            )

            dpd.datePicker.minDate = minDate
            dpd.datePicker.maxDate = maxDate
            dpd.setButton(DatePickerDialog.BUTTON_NEGATIVE, getString(R.string.cancel), dpd)
            dpd.setButton(DatePickerDialog.BUTTON_POSITIVE, getString(R.string.ok), dpd)

            return dpd
        }
    }

    override fun gotPositiveResultFromChoiceDialog(choosedId: Int) {
        prepareTextForSharing(choosedId)
    }

    private fun prepareTextForSharing(type: Int) {
        val actualItem = DatabaseHelper.getInstance(this@MainAppActivity)
            .getDailyDevotionByDate(DateManager.getDateString())
        val shareString = prepareStringForSharing(type, actualItem)

        if (shareString.isNotEmpty()) {
            val sharingIntent = Intent(Intent.ACTION_SEND)
            sharingIntent.type = "text/html"

            sharingIntent.putExtra(Intent.EXTRA_TEXT, shareString)

            try {
                startActivity(Intent.createChooser(sharingIntent, getString(R.string.sharedtitle)))
            } catch (_: ActivityNotFoundException) {
                Toast.makeText(this, getString(R.string.nosharedapp), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun prepareStringForSharing(type: Int, actualItem: DailyDevotion?): String {
        var returnString = ""
        if (actualItem != null) {
            if (type == AM_DAILYDEVOTION) {
                returnString = "${DateManager.getFormattedDateWithDayName(this@MainAppActivity)}\n\n" +
                        "${actualItem.formattedAmTitle}\n" +
                        "${actualItem.formattedAmVerse}\n\n" +
                        "${actualItem.formattedAmDailyDevotion}\n\n" +
                        actualItem.formattedAmDailyDevotionAuthor
            } else if (type == PM_DAILYDEVOTION) {
                returnString = "${DateManager.getFormattedDateWithDayName(this@MainAppActivity)}\n\n" +
                        "${actualItem.formattedPmTitle}\n" +
                        "${actualItem.formattedPmVerse}\n\n" +
                        "${actualItem.formattedPmDailyDevotion}\n\n" +
                        actualItem.formattedPmDailyDevotionAuthor
            }
        }
        return returnString
    }

    class ChoiceDialogFragment : DialogFragment() {
        private lateinit var mListener: ShareTypeListenerInterface

        override fun onAttach(context: Context) {
            super.onAttach(context)
            try {
                mListener = activity as ShareTypeListenerInterface
            } catch (_: ClassCastException) {
                throw ClassCastException("$activity must implement ShareTypeListenerInterface")
            }
        }

        override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
            val builder = AlertDialog.Builder(requireActivity())
            var choosed = -1
            builder.setTitle(R.string.sharetypetitle)

            builder.setSingleChoiceItems(R.array.daily_devotion_choice_items, choosed) { _, which -> choosed = which }

            builder.setPositiveButton(R.string.ok) { _, _ -> mListener.gotPositiveResultFromChoiceDialog(choosed) }

            builder.setNegativeButton(R.string.cancel) { _, _ -> }

            return builder.create()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
        mediaPlayer = null
    }

    companion object {
        const val AM_DAILYDEVOTION = 0
        const val PM_DAILYDEVOTION = 1
    }
}
