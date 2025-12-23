package gz.rmbgysz.ahitat;

import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;

import androidx.annotation.NonNull;

import com.google.android.material.snackbar.Snackbar;

import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.fragment.app.DialogFragment;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.os.StrictMode;
import android.view.GestureDetector;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.DatePicker;
import android.widget.TextView;
import android.widget.Toast;

import java.net.HttpURLConnection;
import java.net.URL;
import java.text.ParseException;
import java.util.Locale;

import androidx.activity.EdgeToEdge;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.widget.Button;

import java.io.IOException;

import android.media.AudioAttributes;


public class MainAppActivity extends AppCompatActivity
        implements DatePickerDialog.OnDateSetListener, ShareTypeListenerInterface {

    // Define the Activity Result Launcher
    private final androidx.activity.result.ActivityResultLauncher<Intent> favoritesLauncher = registerForActivityResult(
            new androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult(),
            result -> {
                // This code runs when FavoritesActivity closes
                refreshActivity();
            });

    TextView actual_date, delelott, delutan, amTitle, amVerse, amDailyDevotion, amDailyDevotionAuthor, bibleLecture, prayer, pmTitle, pmVerse, pmDailyDevotion, pmDailyDevotionAuthor;

    private GestureDetector mGestureDetector;

    // Variables to track touch direction
    private float x1;
    private float y1;

    public static final int FAVORITES_REQUEST_CODE = 0xe23;
    public static final int AM_DAILYDEVOTION = 0;
    public static final int PM_DAILYDEVOTION = 1;

    // creating a variable for
    // button and media player
    private Button playPauseBtnAM;
    private Button playPauseBtnPM;
    private Button currentActiveButton;
    MediaPlayer mediaPlayer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 1. Edge-to-Edge engedélyezése (Ez a kért javítás)
        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_main_app); // Vagy ami a layoutod neve

        initSwipeNavigation();

        // 2. Ha szabályozni akarod, hogy az ikonok sötétek vagy világosak legyenek
        // (A setStatusBarColor helyett ezt használd)
        WindowInsetsControllerCompat windowInsetsController =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());

        // true = sötét ikonok (világos háttérhez), false = világos ikonok (sötét háttérhez)
        windowInsetsController.setAppearanceLightStatusBars(true);
        windowInsetsController.setAppearanceLightNavigationBars(true);

        setTheme(R.style.MainAppTheme);
        setContentView(R.layout.activity_main_app);

        // Create a SpannableStringBuilder to set custom font, size, and add an icon
        Typeface titleFont = Typeface.createFromAsset(getAssets(), "gripen.ttf");
        String titleText = getString(R.string.main_app__activity_title);

        android.text.SpannableStringBuilder builder = new android.text.SpannableStringBuilder(titleText);

        // 1. Set Custom Font
        builder.setSpan(new android.text.style.MetricAffectingSpan() {
            @Override
            public void updateMeasureState(@NonNull android.text.TextPaint p) {
                p.setTypeface(titleFont);
            }

            @Override
            public void updateDrawState(android.text.TextPaint tp) {
                tp.setTypeface(titleFont);
            }
        }, 0, titleText.length(), android.text.Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);

        // 2. Set Custom Size (40dp)
        builder.setSpan(new android.text.style.AbsoluteSizeSpan(40, true), 0, titleText.length(), android.text.Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);

        // Set the title (Text only)
        setTitle(builder);

        // 3. Add Floating Icon to the Right of the Toolbar
        Toolbar toolbarView = findViewById(R.id.toolbar);
        if (toolbarView != null) {
            android.widget.ImageView iconView = new android.widget.ImageView(this);
            iconView.setImageResource(R.drawable.ahitat_logo); // Ensure this resource exists
            iconView.setColorFilter(android.graphics.Color.WHITE); // Ensure tint is white

            // CALCULATE SIZE: Convert 32dp (standard icon size) to Pixels
            Toolbar.LayoutParams params = getLayoutParams();

            toolbarView.addView(iconView, params);
        }

        actual_date= findViewById(R.id.actual_date);
        delelott= findViewById(R.id.delelott);
        delutan= findViewById(R.id.delutan);
        amTitle= findViewById(R.id.amTitle);
        amVerse= findViewById(R.id.amVerse);
        amDailyDevotion= findViewById(R.id.amDailyDevotion);
        amDailyDevotionAuthor= findViewById(R.id.amDailyDevotionAuthor);
        bibleLecture= findViewById(R.id.bibleLecture);
        prayer= findViewById(R.id.prayer);
        pmTitle= findViewById(R.id.pmTitle);
        pmVerse= findViewById(R.id.pmVerse);
        pmDailyDevotion= findViewById(R.id.pmDailyDevotion);
        pmDailyDevotionAuthor= findViewById(R.id.pmDailyDevotionAuthor);

        String m_REGULAR = "merriweather_regular.ttf";
        actual_date.setTypeface(Typeface.createFromAsset(getAssets(), m_REGULAR));
        delelott.setTypeface(Typeface.createFromAsset(getAssets(), m_REGULAR));
        delutan.setTypeface(Typeface.createFromAsset(getAssets(), m_REGULAR));
        String m_BOLD = "merriweather_bold.ttf";
        amTitle.setTypeface(Typeface.createFromAsset(getAssets(), m_BOLD));
        String m_ITALIC = "merriweather_italic.ttf";
        amVerse.setTypeface(Typeface.createFromAsset(getAssets(), m_ITALIC));
        amDailyDevotion.setTypeface(Typeface.createFromAsset(getAssets(), m_REGULAR));
        amDailyDevotionAuthor.setTypeface(Typeface.createFromAsset(getAssets(), m_ITALIC));
        bibleLecture.setTypeface(Typeface.createFromAsset(getAssets(), m_ITALIC));
        prayer.setTypeface(Typeface.createFromAsset(getAssets(), m_ITALIC));
        pmTitle.setTypeface(Typeface.createFromAsset(getAssets(), m_BOLD));
        pmVerse.setTypeface(Typeface.createFromAsset(getAssets(), m_ITALIC));
        pmDailyDevotion.setTypeface(Typeface.createFromAsset(getAssets(), m_REGULAR));
        pmDailyDevotionAuthor.setTypeface(Typeface.createFromAsset(getAssets(), m_ITALIC));

        @SuppressLint("CutPasteId") Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Assuming you have already set up the toolbar like: setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(false); // Hides the back/menu arrow
            getSupportActionBar().setHomeButtonEnabled(false);      // Disables the click area
        }

        refreshTextViews(DatabaseHelper.getInstance(this).
        getDailyDevotionByDate(DateManager.getInstance().getDateString()));

        // Initialize the swipe navigation
        initSwipeNavigation();

        // Show a tooltip hint for swiping (using Snackbar)
        View parentLayout = findViewById(R.id.content_main_app);
        if (parentLayout != null) {
            Snackbar snackbar = Snackbar.make(parentLayout, "Húzd el jobbra vagy balra a lapozáshoz!", Snackbar.LENGTH_SHORT);
            snackbar.addCallback(new com.google.android.material.snackbar.Snackbar.Callback() {
                // This MUST match the android:layout_marginBottom="110dp" in your XML
                final int ORIGINAL_BOTTOM_MARGIN_DP = 55;

                @Override
                public void onShown(com.google.android.material.snackbar.Snackbar sb) {
                    super.onShown(sb);
                    // Find the parent LinearLayout container of the FAB menu
                    View fabMenu = findViewById(R.id.fab_menu);
                    if (fabMenu != null && fabMenu.getParent() instanceof View container) {

                        if (container.getLayoutParams() instanceof android.view.ViewGroup.MarginLayoutParams params) {

                            // Move UP: Original Margin + Snackbar Height
                            int originalPx = (int) (ORIGINAL_BOTTOM_MARGIN_DP * getResources().getDisplayMetrics().density);
                            params.bottomMargin = originalPx + sb.getView().getHeight();
                            container.setLayoutParams(params);
                        }
                    }
                }

                @Override
                public void onDismissed(com.google.android.material.snackbar.Snackbar sb, int event) {
                    super.onDismissed(sb, event);
                    // Find the parent LinearLayout container again
                    View fabMenu = findViewById(R.id.fab_menu);
                    if (fabMenu != null && fabMenu.getParent() instanceof View container) {

                        if (container.getLayoutParams() instanceof android.view.ViewGroup.MarginLayoutParams params) {

                            // Move DOWN: Reset exactly to the XML value (110dp)
                            params.bottomMargin = (int) (ORIGINAL_BOTTOM_MARGIN_DP * getResources().getDisplayMetrics().density);
                            container.setLayoutParams(params);
                        }
                    }
                }
            });

        // 1. Set the Action Button color to White
        snackbar.setActionTextColor(androidx.core.content.ContextCompat.getColor(this, R.color.lightBlue));
        snackbar.setAction("OK", v -> snackbar.dismiss());
        snackbar.show();

        }

        setupFloatingActionMenu();

        // Handle System Back Press
        getOnBackPressedDispatcher().addCallback(this, new androidx.activity.OnBackPressedCallback(true) {
            @Override            public void handleOnBackPressed() {
                com.getbase.floatingactionbutton.FloatingActionsMenu fabMenu = findViewById(R.id.fab_menu);

                if (fabMenu != null && fabMenu.isExpanded()) {
                    fabMenu.collapse(); // Close menu if open
                } else {
                    setEnabled(false); // Disable callback to let default behavior happen
                    getOnBackPressedDispatcher().onBackPressed(); // Exit app
                }
            }
        });

        // initializing our buttons
        playPauseBtnAM = findViewById(R.id.idBtnPlayPauseAM);

        // DÉLELŐTTI GOMB
        playPauseBtnAM.setOnClickListener(v -> {if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            pauseAudio();
        } else {
            // A linket minden kattintáskor frissen generáljuk az aktuális dátum alapján
            String currentDate = DateManager.getInstance().getDateString();
            String audioUrl = generateAudioUrl(currentDate, "am");

            if (!audioUrl.isEmpty()) {
                playAudio(audioUrl, playPauseBtnAM);
            }
        }
        });

        // Initializing PM button
        playPauseBtnPM = findViewById(R.id.idBtnPlayPausePM);

        // DÉLUTÁNI GOMB
        playPauseBtnPM.setOnClickListener(v -> {
            // Ellenőrizzük, hogy váltottunk-e a gombok között
            if (currentActiveButton != null && currentActiveButton != playPauseBtnPM && mediaPlayer != null) {
                stopAudio(); // Leállítjuk az előző hangot
            }

            if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                pauseAudio();
            } else {
                // A linket minden kattintáskor frissen generáljuk az aktuális dátum alapján
                String currentDate = DateManager.getInstance().getDateString();
                String audioUrl = generateAudioUrl(currentDate, "pm");

                if (!audioUrl.isEmpty()) {
                    playAudio(audioUrl, playPauseBtnPM);
                }
            }
        });

    }

    private Toolbar.LayoutParams getLayoutParams() {
        int iconSizeInDp = 36;
        int sizeInPixels = (int) (iconSizeInDp * getResources().getDisplayMetrics().density);

        // Set layout params with Gravity.END
        Toolbar.LayoutParams params = new Toolbar.LayoutParams(
                sizeInPixels,
                sizeInPixels,
                android.view.Gravity.END | android.view.Gravity.CENTER_VERTICAL
        );

        // Add 16dp margin from the right edge
        int marginInPixels = (int) (16 * getResources().getDisplayMetrics().density);
        params.setMarginEnd(marginInPixels);
        return params;
    }

    /**
     * Dinamikusan generál egy URL-t a hangfájlhoz az adott dátum és napszak alapján.
     * @param dateString A dátum "YYYY-MM-DD" formátumban.
     * @param timeOfDay "am" (délelőtt) vagy "pm" (délután).
     * @return A teljes, letölthető URL a hangfájlhoz.
     */
    private String generateAudioUrl(String dateString, String timeOfDay) {
        if (dateString == null || dateString.isEmpty() || timeOfDay == null) {
            return ""; // Visszaad egy üres stringet, ha hiányoznak az adatok
        }

        // *** EZT A RÉSZT SZABD TESTRE A SAJÁT LINKSÉMÁD ALAPJÁN! ***
        String baseUrl = "https://rmbgysz.ro/sites/default/files/hangosahitat/"; // A szerver címe
        String fileSuffix = timeOfDay.equals("am") ? "_de.m4a" : "_du.m4a"; // "_de.mp3" vagy "_du.mp3"

        // Összefűzi a linket, pl: "https://rmbgysz.ro/sites/default/files/hangosahitat/2025-12-21_de.mp3"
        return baseUrl + dateString + fileSuffix;
    }

    // MainAppActivity.java

    /**
     * Executes a network HEAD request in the background to check if a URL exists.
     * This is a synchronous (blocking) call internally, so it MUST be run on a background thread.
     * @param urlString The URL to check.
     * @return true if the URL exists and returns a 200 OK status, false otherwise.
     */
    private boolean doesUrlExist(String urlString) {
        // We must run this off the main thread.
        // Temporarily permit network operations on this thread for this specific, short task.
        StrictMode.ThreadPolicy oldPolicy = StrictMode.getThreadPolicy();
        StrictMode.setThreadPolicy(new StrictMode.ThreadPolicy.Builder(oldPolicy)
                .permitNetwork()
                .build());

        boolean exists;
        try {
            URL url = new URL(urlString);
            HttpURLConnection huc = (HttpURLConnection) url.openConnection();
            huc.setRequestMethod("HEAD");
            huc.setConnectTimeout(5000); // 5-second timeout
            huc.setReadTimeout(5000);    // 5-second timeout
            huc.connect();
            exists = huc.getResponseCode() == HttpURLConnection.HTTP_OK;
            huc.disconnect();
        } catch (IOException e) {
            // Log the error, but we'll return false, as the URL is not accessible.
            android.util.Log.w("MainAppActivity", "URL existence check failed for: " + urlString, e);
            exists = false;
        } finally {
            // VERY IMPORTANT: Restore the original StrictMode policy
            StrictMode.setThreadPolicy(oldPolicy);
        }
        return exists;
    }


    // Updated to accept the specific button (AM or PM)
    private void playAudio(String audioUrl, Button btnToControl) {
        currentActiveButton = btnToControl;

        if (mediaPlayer == null) {
            mediaPlayer = new MediaPlayer();
            mediaPlayer.setAudioAttributes(new AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build());

            mediaPlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);
            try {
                mediaPlayer.setDataSource(audioUrl);
                mediaPlayer.prepareAsync();
//                Toast.makeText(MainAppActivity.this, "Hanganyag betöltése...", Toast.LENGTH_SHORT).show();
            } catch (IOException e) {
                android.util.Log.e("MainAppActivity", "Error setting data source", e);
                Toast.makeText(this, "Hiba a hanganyag betöltésekor.", Toast.LENGTH_SHORT).show();
                mediaPlayer.release();
                mediaPlayer = null;
                currentActiveButton = null;
                return;
            }

            mediaPlayer.setOnPreparedListener(mp -> {
                mp.start();
                // Change the icon of the CURRENT active button
                if (currentActiveButton != null) {
                    currentActiveButton.setCompoundDrawablesWithIntrinsicBounds(0, R.drawable.pause_circle, 0, 0);
                }
//                Toast.makeText(MainAppActivity.this, "Lejátszás...", Toast.LENGTH_SHORT).show();
            });

            mediaPlayer.setOnCompletionListener(mp -> {
                // Reset the icon of the button that was playing
                if (currentActiveButton != null) {
                    currentActiveButton.setCompoundDrawablesWithIntrinsicBounds(0, R.drawable.play_circle, 0, 0);
                }
                currentActiveButton = null;
            });

        } else if (!mediaPlayer.isPlaying()) {
            mediaPlayer.start();
            // Resume: update icon
            if (currentActiveButton != null) {
                currentActiveButton.setCompoundDrawablesWithIntrinsicBounds(0, R.drawable.pause_circle, 0, 0);
            }
//            Toast.makeText(MainAppActivity.this, "Lejátszás folytatása...", Toast.LENGTH_SHORT).show();
        }
    }

    private void pauseAudio() {
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
            // Change icon back to Play
            if (currentActiveButton != null) {
                currentActiveButton.setCompoundDrawablesWithIntrinsicBounds(0, R.drawable.play_circle, 0, 0);
            }
//            Toast.makeText(this, "Szüneteltetve", Toast.LENGTH_SHORT).show();
        }
    }

    private void stopAudio() {
        if (mediaPlayer != null) {
            if (mediaPlayer.isPlaying()) {
                mediaPlayer.stop();
            }
            mediaPlayer.release();
            mediaPlayer = null;

            // Reset icons for BOTH buttons to be safe
            if (playPauseBtnAM != null) {
                playPauseBtnAM.setCompoundDrawablesWithIntrinsicBounds(0, R.drawable.play_circle, 0, 0);
            }
            if (playPauseBtnPM != null) {
                playPauseBtnPM.setCompoundDrawablesWithIntrinsicBounds(0, R.drawable.play_circle, 0, 0);
            }
            currentActiveButton = null;
        }
    }

    public void refreshActivity() {
        refreshTextViews(DatabaseHelper.getInstance(this).
                getDailyDevotionByDate(DateManager.getInstance().getDateString()));
    }

    // MainAppActivity.java

    private void refreshTextViews(DailyDevotion devItem) {
        updateFavoritesIcon();

        Button playPauseBtnAM = findViewById(R.id.idBtnPlayPauseAM);
        Button playPauseBtnPM = findViewById(R.id.idBtnPlayPausePM);
        String currentDate = DateManager.getInstance().getDateString();

        // Szöveges tartalmak betöltése (ez azonnal megtörténhet)
        if (devItem == null) {
            fillTextViewsWithEmptyText();
            Toast.makeText(this, getString(R.string.notfounddailydevotion) + " (" +
                    currentDate + ")", Toast.LENGTH_SHORT).show();
        } else {
            setTextViews(DateManager.getInstance().getFormattedDateWithDayName(this), devItem);
        }

        // --- Gombok láthatóságának beállítása a háttérben ---
        // Kezdetben rejtsük el a gombokat, amíg az ellenőrzés lefut.
        playPauseBtnAM.setVisibility(View.GONE);
        playPauseBtnPM.setVisibility(View.GONE);

        // URL-ek generálása
        String audioUrlAM = generateAudioUrl(currentDate, "am");
        String audioUrlPM = generateAudioUrl(currentDate, "pm");

        // Háttérszál indítása az URL-ek ellenőrzéséhez
        new Thread(() -> {
            // Ellenőrizzük, hogy léteznek-e a fájlok a szerveren
            final boolean amExists = doesUrlExist(audioUrlAM);
            final boolean pmExists = doesUrlExist(audioUrlPM);

            // A UI-t (gombok láthatóságát) a fő szálon kell frissíteni!
            runOnUiThread(() -> {
                if (amExists) {
                    playPauseBtnAM.setVisibility(View.VISIBLE);
                }
                if (pmExists) {
                    playPauseBtnPM.setVisibility(View.VISIBLE);
                }
            });
        }).start();
    }

    private void setTextViews(String actualDateString, DailyDevotion item) {

        TextView actualDate = findViewById(R.id.actual_date);
        actualDate.setText(actualDateString);

        TextView amTitle = findViewById(R.id.amTitle);
        amTitle.setText(item.getAmTitle());

        TextView amVerse = findViewById(R.id.amVerse);
        amVerse.setText(item.getAmVerse());

        TextView amDailyDevotion = findViewById(R.id.amDailyDevotion);
        amDailyDevotion.setText(item.getAmDailyDevotion());

        TextView amDailyDevotionAuthor = findViewById(R.id.amDailyDevotionAuthor);
        amDailyDevotionAuthor.setText(item.getAmDailyDevotionAuthor());

        // Itt változtattuk: Nem kérünk le LayoutParams-t
        TextView bibleLecture = findViewById(R.id.bibleLecture);
        TextView prayer = findViewById(R.id.prayer);

        // Új metódus hívása a paraméterezés helyett
        updateVisibilityBasedOnContent(item, bibleLecture, prayer);

        bibleLecture.setText(item.getBibleLecture());
        prayer.setText(item.getPrayer());

        TextView pmTitle = findViewById(R.id.pmTitle);
        pmTitle.setText(item.getPmTitle());

        TextView pmVerse = findViewById(R.id.pmVerse);
        pmVerse.setText(item.getPmVerse());

        TextView pmDailyDevotion = findViewById(R.id.pmDailyDevotion);
        pmDailyDevotion.setText(item.getPmDailyDevotion());

        TextView pmDailyDevotionAuthor = findViewById(R.id.pmDailyDevotionAuthor);
        pmDailyDevotionAuthor.setText(item.getPmDailyDevotionAuthor());

        TextView am = findViewById(R.id.delelott);
        am.setVisibility(View.VISIBLE);

        TextView pm = findViewById(R.id.delutan);
        pm.setVisibility(View.VISIBLE);
    }

    /**
     * A fix magasságok és margók manuális állítása helyett (ami layout problémákat okoz
     * nagy képernyőkön és forgatáskor), a View.GONE és View.VISIBLE tulajdonságokat használjuk.
     * Ha GONE, a View és a margói teljesen eltűnnek a layoutból.
     * Ha VISIBLE, az XML-ben beállított wrap_content és margók érvényesülnek.
     */
    private void updateVisibilityBasedOnContent(DailyDevotion item, TextView bibleLecture, TextView prayer) {
        if (bibleLecture == null || prayer == null) return;

        if (item.getBibleLecture().isEmpty()) {
            bibleLecture.setVisibility(View.GONE);
            prayer.setVisibility(View.GONE);
        } else {
            bibleLecture.setVisibility(View.VISIBLE);
            prayer.setVisibility(View.VISIBLE);
        }
    }

    private void fillTextViewsWithEmptyText() {
        TextView actualDate = findViewById(R.id.actual_date);
        actualDate.setText("");

        TextView amTitle = findViewById(R.id.amTitle);
        amTitle.setText("");

        TextView amVerse = findViewById(R.id.amVerse);
        amVerse.setText("");

        TextView amDailyDevotion = findViewById(R.id.amDailyDevotion);
        amDailyDevotion.setText("");

        TextView amDailyDevotionAuthor = findViewById(R.id.amDailyDevotionAuthor);
        amDailyDevotionAuthor.setText("");

        TextView pmTitle = findViewById(R.id.pmTitle);
        pmTitle.setText("");

        TextView pmVerse = findViewById(R.id.pmVerse);
        pmVerse.setText("");

        TextView pmDailyDevotion = findViewById(R.id.pmDailyDevotion);
        pmDailyDevotion.setText("");

        TextView pmDailyDevotionAuthor = findViewById(R.id.pmDailyDevotionAuthor);
        pmDailyDevotionAuthor.setText("");

        TextView bibleLecture = findViewById(R.id.bibleLecture);
        bibleLecture.setVisibility(View.GONE);

        TextView prayer = findViewById(R.id.prayer);
        prayer.setVisibility(View.GONE);

        TextView am = findViewById(R.id.delelott);
        am.setVisibility(View.GONE);

        TextView pm = findViewById(R.id.delutan);
        pm.setVisibility(View.GONE);

    }

    @Override
    protected void onActivityResult( int requestCode, int resultCode, Intent data) {
     super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == FAVORITES_REQUEST_CODE) {
            refreshActivity();
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        // Old logic removed as it is now handled by FABs
        return super.onOptionsItemSelected(item);
    }
    private void setupFloatingActionMenu() {
        // 1. Daily Devotion FAB (nav_actual_lecture functionality)
        com.getbase.floatingactionbutton.FloatingActionButton fabLecture = findViewById(R.id.fab_actual_lecture);
        if (fabLecture != null) {
            fabLecture.setOnClickListener(v -> {
                DateManager.getInstance().setActualDate();
                refreshTextViews(DatabaseHelper.getInstance(this).
                        getDailyDevotionByDate(DateManager.getInstance().getDateString()));
                ((com.getbase.floatingactionbutton.FloatingActionsMenu) findViewById(R.id.fab_menu)).collapse();
            });
        }

        // 2. Search by Date FAB (nav_search_by_date functionality)
        com.getbase.floatingactionbutton.FloatingActionButton fabSearch = findViewById(R.id.fab_search_date);
        if (fabSearch != null) {
            fabSearch.setOnClickListener(v -> {
                DialogFragment newFragment = new DatePickerFragment();
                Bundle bundle = null;
                try {
                    bundle = getBundleForDatePicker();
                } catch (ParseException e) {
                    // REPLACED: e.printStackTrace();
                    // Log the error with a tag for easier debugging
                    android.util.Log.e("MainAppActivity", "Error parsing date for DatePicker", e);

                    // Inform the user that something went wrong
                    Toast.makeText(MainAppActivity.this, "Hiba a dátumválasztó megnyitásakor.", Toast.LENGTH_SHORT).show();
                }

                if (bundle != null) {
                    newFragment.setArguments(bundle);
                    newFragment.show(getSupportFragmentManager(), "datePicker");
                }
                ((com.getbase.floatingactionbutton.FloatingActionsMenu) findViewById(R.id.fab_menu)).collapse();
            });
        }

        // 3. Share FAB
        com.getbase.floatingactionbutton.FloatingActionButton fabShare = findViewById(R.id.fab_share);
        if (fabShare != null) {
            fabShare.setOnClickListener(v -> {
                DialogFragment newChoice = new ChoiceDialogFragment();
                newChoice.show(getSupportFragmentManager(), "choseDailyDevotionType");
                ((com.getbase.floatingactionbutton.FloatingActionsMenu) findViewById(R.id.fab_menu)).collapse();
            });
        }

        // 4. Open Favorites Activity (Inside Menu)
        com.getbase.floatingactionbutton.FloatingActionButton fabOpenFavorites = findViewById(R.id.fab_open_favorites);
        if (fabOpenFavorites != null) {
            fabOpenFavorites.setOnClickListener(v -> {
                Intent intent = new Intent(this, FavoritesActivity.class);
                favoritesLauncher.launch(intent);
                ((com.getbase.floatingactionbutton.FloatingActionsMenu) findViewById(R.id.fab_menu)).collapse();
            });
        }

        // Inside onCreate method
        com.getbase.floatingactionbutton.FloatingActionButton fabInfo = findViewById(R.id.fab_info);

        if (fabInfo != null) {
            fabInfo.setOnClickListener(view -> {
                Intent intent = new Intent(view.getContext(), InfoActivity.class);
                startActivity(intent);
            });
        }

        // 5. Standalone "Add to Favorites" FAB (Next to Menu)
        // This handles the click for the button next to the menu toggle
        View fabStandalone = findViewById(R.id.fab_add_to_favorites_standalone);
        if (fabStandalone != null) {
            fabStandalone.setOnClickListener(v -> addToFavorites());
        }
    }

    @SuppressLint("SetTextI18n")
    private void addToFavorites() {
        String dateString = DateManager.getInstance().getDateString();
        // Check if there is valid content for the current date
        if (DatabaseHelper.getInstance(this).getDailyDevotionByDate(dateString) != null) {

            boolean isFavorite = DatabaseHelper.getInstance(this).isFavorite(dateString);
            boolean inserted;

            if (isFavorite) {
                DatabaseHelper.getInstance(this).deleteFavorite(dateString);
                inserted = false;
            } else {
                inserted = DatabaseHelper.getInstance(this).insertFavoriteIfNotExist(dateString);
            }

            // Create a custom layout for the Toast
            android.widget.LinearLayout toastLayout = new android.widget.LinearLayout(this);
            toastLayout.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            toastLayout.setPadding(32, 24, 32, 24);
            toastLayout.setGravity(android.view.Gravity.CENTER_VERTICAL);

            // Create background shape programmatically (Dark gray rounded rect)
            android.graphics.drawable.GradientDrawable shape = new android.graphics.drawable.GradientDrawable();
            shape.setColor(android.graphics.Color.parseColor("#CC444444")); // Semi-transparent dark gray
            shape.setCornerRadius(48);
            toastLayout.setBackground(shape);

            // Add Icon
            android.widget.ImageView iconView = new android.widget.ImageView(this);
            // Use your heart icon or fallback to standard info icon
            int iconRes = inserted ? R.drawable.ahitat_logo: android.R.drawable.ic_dialog_info;
            iconView.setImageResource(iconRes);
            iconView.setColorFilter(android.graphics.Color.WHITE); // Tint white
            toastLayout.addView(iconView);

            // Add Text
            android.widget.TextView textView = new android.widget.TextView(this);
            textView.setTextColor(android.graphics.Color.WHITE);
            textView.setTextSize(16);
            textView.setPadding(24, 0, 0, 0); // Margin left

            if (inserted) {
                textView.setText(getString(R.string.kedvencekhez_hozzaadva) + DateManager.getInstance().getFormattedDateWithDayName(this));
            } else {
                textView.setText(R.string.eltavolitva_a_kedvencek_kozul);
            }
            toastLayout.addView(textView);

            // Create and Show the Toast
            android.widget.Toast toast = new android.widget.Toast(getApplicationContext());
            toast.setGravity(android.view.Gravity.CENTER, 0, 0); // Center on screen
            toast.setDuration(android.widget.Toast.LENGTH_SHORT);
            toast.setView(toastLayout);
            toast.show();

            updateFavoritesIcon();
        }
    }

    private void updateFavoritesIcon() {
        String dateString = DateManager.getInstance().getDateString();
        boolean isFavorite = DatabaseHelper.getInstance(this).isFavorite(dateString);
        com.getbase.floatingactionbutton.FloatingActionButton fabStandalone = findViewById(R.id.fab_add_to_favorites_standalone);
        if (fabStandalone != null) {
            if (isFavorite) {
                fabStandalone.setIcon(R.drawable.ic_heart_filled_white);
            } else {
                fabStandalone.setIcon(R.drawable.ic_heart_linear_white);
            }
        }
    }


    @NonNull
    private Bundle getBundleForDatePicker() throws ParseException {
        Bundle bundle = new Bundle();
        bundle.putInt("year",DateManager.getInstance().getYear());
        bundle.putInt("month",DateManager.getInstance().getMonth());
        bundle.putInt("day",DateManager.getInstance().getDay());
        bundle.putLong("minDate", DateManager.getInstance().getMinDate());
        bundle.putLong("maxDate", DateManager.getInstance().getMaxDate());
        return bundle;
    }

    private void initSwipeNavigation() {
        mGestureDetector = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onDown(@NonNull MotionEvent e) {
                return true;
            }

            @Override
            public boolean onFling(MotionEvent e1, @NonNull MotionEvent e2, float velocityX, float velocityY) {
                try {
                    float diffY = e2.getY() - e1.getY();
                    float diffX = e2.getX() - e1.getX();

                    // Get the main content view to animate
                    final View contentView = findViewById(R.id.content_main_app);

                    // Check if swipe is horizontal (X difference > Y difference)
                    if (Math.abs(diffX) > Math.abs(diffY)) {
                        // SWIPE THRESHOLD: Distance must be > 100 and Velocity > 100
                        if (Math.abs(diffX) > 100 && Math.abs(velocityX) > 100) {

                            Animation animOut;
                            final Animation animIn;
                            final boolean isNextDay;

                            if (diffX > 0) {
                                // Swipe Right -> Previous Day (View slides out to right, comes in from left)
                                isNextDay = false;
                                animOut = AnimationUtils.loadAnimation(MainAppActivity.this, R.anim.slide_out_right);
                                animIn = AnimationUtils.loadAnimation(MainAppActivity.this, R.anim.slide_in_left);
                            } else {
                                // Swipe Left -> Next Day (View slides out to left, comes in from right)
                                isNextDay = true;
                                animOut = AnimationUtils.loadAnimation(MainAppActivity.this, R.anim.slide_out_left);
                                animIn = AnimationUtils.loadAnimation(MainAppActivity.this, R.anim.slide_in_right);
                            }

                            stopAudio();

                            // Set listener to change data AFTER the view slides out (or halfway through)
                            animOut.setAnimationListener(new Animation.AnimationListener() {
                                @Override
                                public void onAnimationStart(Animation animation) {}

                                @Override
                                public void onAnimationEnd(Animation animation) {
                                    // 1. Change the date
                                    if (isNextDay) {
                                        DateManager.getInstance().stepToNextDay();
                                    } else {
                                        DateManager.getInstance().stepToPreviousDay();
                                    }

                                    // 2. Update the text
                                    refreshTextViews(DatabaseHelper.getInstance(MainAppActivity.this).
                                            getDailyDevotionByDate(DateManager.getInstance().getDateString()));

                                    // 3. Slide the view back in with the new data
                                    contentView.startAnimation(animIn);
                                }

                                @Override
                                public void onAnimationRepeat(Animation animation) {}
                            });

                            // Start the animation
                            contentView.startAnimation(animOut);

                            return true;
                        }
                    }
                } catch (Exception exception) {
                    android.util.Log.e("MainAppActivity", "Error processing swipe gesture", exception);
                }
                return false;
            }
        });

        // Inside initSwipeNavigation
        final View contentView = findViewById(R.id.content_main_app);
        contentView.setOverScrollMode(View.OVER_SCROLL_NEVER); // Disable bounce effect

    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        // 1. Handle Gesture Detector (for the swipe action)
        if (mGestureDetector != null) {
            mGestureDetector.onTouchEvent(ev);
        }

        // 2. Handle Scroll Blocking (prevent vertical scroll when swiping sideways)
        switch (ev.getAction()) {
            case MotionEvent.ACTION_DOWN:
                x1 = ev.getX();
                y1 = ev.getY();
                break;
            case MotionEvent.ACTION_MOVE:
                float x2 = ev.getX();
                float y2 = ev.getY();
                float dx = x2 - x1;
                float dy = y2 - y1;

                // If movement is clearly horizontal (X > Y), block the ScrollView
                if (Math.abs(dx) > Math.abs(dy)) {
                    // Send the event ONLY to the GestureDetector (which we did above)
                    // and return true to tell the system "We handled this, don't scroll"
                    return true;
                }
                break;
        }

        // 3. Otherwise, allow normal scrolling/clicking
        return super.dispatchTouchEvent(ev);
    }

    @Override
    public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
        try {
            stopAudio();
            DateManager.getInstance().setDate(year, month , dayOfMonth);
            //getItemFromMap(texts_map);
            refreshTextViews(DatabaseHelper.getInstance(this).
                    getDailyDevotionByDate(DateManager.getInstance().getDateString()));
        } catch (ParseException e) {
            Toast.makeText(view.getContext(), R.string.datesettingerror, Toast.LENGTH_SHORT).show();
        }
    }

    public static class DatePickerFragment extends DialogFragment {
        @NonNull
        @Override

        public Dialog onCreateDialog(Bundle savedInstanceState) {

            Locale.setDefault(java.util.Locale.forLanguageTag("hu")
            );

            assert getArguments() != null;
            int year = getArguments().getInt("year");
            int month = getArguments().getInt("month");
            int day = getArguments().getInt("day");
            long minDate = getArguments().getLong("minDate");
            long maxDate = getArguments().getLong("maxDate");
            DatePickerDialog dpd = new DatePickerDialog(requireActivity(),R.style.DatepickerTheme,
                    (DatePickerDialog.OnDateSetListener)
                            getActivity(), year, month, day);

            dpd.getDatePicker().setMinDate(minDate);
            dpd.getDatePicker().setMaxDate(maxDate);
            dpd.setButton(DatePickerDialog.BUTTON_NEGATIVE, getString(R.string.cancel), dpd);
            dpd.setButton(DatePickerDialog.BUTTON_POSITIVE, getString(R.string.ok), dpd);

            return dpd;
        }
    }

    @Override
    public void gotPositiveResultFromChoiceDialog(int choosedId) {
        prepareTextForSharing(choosedId);
    }

    private void prepareTextForSharing(int type) {
        //DailyDevotion actualItem = (DailyDevotion) texts_map.get(dateManager.getDateString());
        DailyDevotion actualItem = DatabaseHelper.getInstance(MainAppActivity.this).
                getDailyDevotionByDate(DateManager.getInstance().getDateString());
        String  shareString =  prepareStringForSharing(type, actualItem);

        if (!shareString.isEmpty()) {
            Intent sharingIntent = new Intent(Intent.ACTION_SEND);
            sharingIntent.setType("text/html");

            sharingIntent.putExtra(Intent.EXTRA_TEXT, shareString);

            try {
                startActivity(Intent.createChooser(sharingIntent, getString(R.string.sharedtitle)));
            } catch (ActivityNotFoundException e) {
                // Ha nincs telepítve alkalmazás, ami kezelni tudná a megosztást
                Toast.makeText(this, getString(R.string.nosharedapp), Toast.LENGTH_SHORT).show();
            }
        }
    }

    private String prepareStringForSharing(int type, DailyDevotion actualItem) {
        String returnString = "";
        if (type == AM_DAILYDEVOTION) {
            returnString =  DateManager.getInstance().
                    getFormattedDateWithDayName(MainAppActivity.this) + "\n\n" +
                            actualItem.getAmTitle() + "\n"+
                            actualItem.getAmVerse() + "\n\n" +
                            actualItem.getAmDailyDevotion() + "\n\n" +
                            actualItem.getAmDailyDevotionAuthor();

        }
        else if (type == PM_DAILYDEVOTION) {
            returnString =  DateManager.getInstance().
                    getFormattedDateWithDayName(MainAppActivity.this) + "\n\n" +
                    actualItem.getPmTitle() + "\n"+
                    actualItem.getPmVerse() + "\n\n" +
                    actualItem.getPmDailyDevotion() + "\n\n" +
                    actualItem.getPmDailyDevotionAuthor();
        }
        return returnString;
    }

    public static class ChoiceDialogFragment extends DialogFragment {
        ShareTypeListenerInterface mListener;

        @Override
        public void onAttach(@NonNull Context context) {
            super.onAttach(context);
            try {
                mListener = (ShareTypeListenerInterface) getActivity();
            } catch (ClassCastException e) {
                throw new ClassCastException(requireActivity()
                        + " must implement ShareTypeListenerInterface");
            }
        }

        @NonNull
        public Dialog onCreateDialog(Bundle savedInstanceState) {

            AlertDialog.Builder builder = new AlertDialog.Builder(requireActivity());
            final int[] choosed = {-1};
            // Set the dialog title
            builder.setTitle(R.string.sharetypetitle);

            builder.setSingleChoiceItems(R.array.daily_devotion_choice_items, choosed[0],
                    (dialog, which) -> choosed[0] = which);

            // Set the action buttons
            builder.setPositiveButton(R.string.ok, (dialog, id) -> mListener.gotPositiveResultFromChoiceDialog(choosed[0]));

            builder.setNegativeButton(R.string.cancel, (dialog, id) -> {
            });

            return builder.create();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }

}