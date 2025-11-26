package gz.rmbgysz.ahitat;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;

import com.google.android.material.navigation.NavigationView;
import com.google.android.material.snackbar.Snackbar;

import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.fragment.app.DialogFragment;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.view.GestureDetector;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.DatePicker;
import android.widget.TextView;
import android.widget.Toast;

import java.text.ParseException;
import java.util.Locale;

import androidx.activity.EdgeToEdge;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;


public class MainAppActivity extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener, DatePickerDialog.OnDateSetListener, ShareTypeListenerInterface {

    TextView actual_date, delelott, delutan, amTitle, amVerse, amDailyDevotion, amDailyDevotionAuthor, bibleLecture, prayer, pmTitle, pmVerse, pmDailyDevotion, pmDailyDevotionAuthor;

    private GestureDetector mGestureDetector;

    // Variables to track touch direction
    private float x1;
    private float y1;

    public static final int FAVORITES_REQUEST_CODE = 0xe23;
    public static final int AM_DAILYDEVOTION = 0;
    public static final int PM_DAILYDEVOTION = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 1. Edge-to-Edge engedélyezése (Ez a kért javítás)
        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_main_app); // Vagy ami a layoutod neve

        // --- Floating Action Menu Logic ---

        // 1. Add to Favorites FAB
        com.getbase.floatingactionbutton.FloatingActionButton fabFavorites = findViewById(R.id.fab_favorites);
        if (fabFavorites != null) {
            fabFavorites.setOnClickListener(v -> {
                addToFavorites(); // Uses your existing helper method
                // Collapse the menu after clicking
                ((com.getbase.floatingactionbutton.FloatingActionsMenu) findViewById(R.id.fab_menu)).collapse();
            });
        }

        // 2. Go to Bible FAB
        com.getbase.floatingactionbutton.FloatingActionButton fabBible = findViewById(R.id.fab_bible);
        if (fabBible != null) {
            fabBible.setOnClickListener(v -> {
                Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("http://www.abibliamindenkie.hu"));
                startActivity(browserIntent);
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

        // 4. Drawer Toggle FAB (Existing)
        com.getbase.floatingactionbutton.FloatingActionButton fabToggle = findViewById(R.id.fab_toggle);
        if (fabToggle != null) {
            fabToggle.setOnClickListener(view -> {
                DrawerLayout drawer = findViewById(R.id.drawer_layout);
                if (drawer.isDrawerOpen(GravityCompat.START)) {
                    drawer.closeDrawer(GravityCompat.START);
                } else {
                    drawer.openDrawer(GravityCompat.START);
                }
                ((com.getbase.floatingactionbutton.FloatingActionsMenu) findViewById(R.id.fab_menu)).collapse();
            });
        }


        initSwipeNavigation();

        // 2. Ha szabályozni akarod, hogy az ikonok sötétek vagy világosak legyenek
        // (A setStatusBarColor helyett ezt használd)
        WindowInsetsControllerCompat windowInsetsController =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());

        // true = sötét ikonok (világos háttérhez), false = világos ikonok (sötét háttérhez)
        windowInsetsController.setAppearanceLightStatusBars(true);
        windowInsetsController.setAppearanceLightNavigationBars(true);

        // 3. Padding beállítása, hogy a tartalom ne lógjon a system bar-ok alá
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.drawer_layout), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        setTheme(R.style.MainAppTheme);
        setContentView(R.layout.activity_main_app);

        // Create a SpannableString to set a custom font and size on the Activity Title
        Typeface titleFont = Typeface.createFromAsset(getAssets(), "gripen.ttf");
        android.text.SpannableString titleSpannable = new android.text.SpannableString(getString(R.string.main_app__activity_title));

        // Set Custom Font
        titleSpannable.setSpan(new android.text.style.MetricAffectingSpan() {
            @Override
            public void updateMeasureState(@NonNull android.text.TextPaint p) {
                p.setTypeface(titleFont);
            }

            @Override
            public void updateDrawState(android.text.TextPaint tp) {
                tp.setTypeface(titleFont);
            }
        }, 0, titleSpannable.length(), android.text.Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);

        // Set Custom Size (1.5f makes it 1.5 times larger than default)
        titleSpannable.setSpan(new android.text.style.RelativeSizeSpan(2f), 0, titleSpannable.length(), android.text.Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);

        setTitle(titleSpannable);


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

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Assuming you have already set up the toolbar like: setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(false); // Hides the back/menu arrow
            getSupportActionBar().setHomeButtonEnabled(false);      // Disables the click area
        }

        refreshTextViews(DatabaseHelper.getInstance(this).
        getDailyDevotionByDate(DateManager.getInstance().getDateString()));

        DrawerLayout mDrawerLayout = findViewById(R.id.drawer_layout);

        // --- Custom Bottom|Start Toggle Button Logic ---
        // Ensure you have added a FloatingActionButton to activity_main_app.xml with:
        // android:layout_gravity="bottom|start" and android:id="@+id/fab_toggle"

//        View fabToggle = findViewById(R.id.fab_toggle);
        if (fabToggle != null) {
            fabToggle.setOnClickListener(view -> {
                if (mDrawerLayout.isDrawerOpen(GravityCompat.START)) {
                    mDrawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    mDrawerLayout.openDrawer(GravityCompat.START);
                }
            });
        }

        NavigationView navigationView = findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this);

        // Ezt másold be az onCreate() metódus végére:

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                DrawerLayout drawer = findViewById(R.id.drawer_layout);
                if (drawer != null && drawer.isDrawerOpen(GravityCompat.START)) {
                    // Ha a menü nyitva van, zárjuk be
                    drawer.closeDrawer(GravityCompat.START);
                } else {
                    // Ha nincs nyitva, engedélyezzük az alapértelmezett visszalépést
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });

        // Initialize the swipe navigation
        initSwipeNavigation();

        // Show a tooltip hint for swiping (using Snackbar)
        View parentLayout = findViewById(R.id.content_main_app);
        if (parentLayout != null) {
            Snackbar snackbar = Snackbar.make(parentLayout, "Húzd el jobbra vagy balra a lapozáshoz!", Snackbar.LENGTH_INDEFINITE);

            snackbar.addCallback(new com.google.android.material.snackbar.Snackbar.Callback() {@Override
            public void onDismissed(com.google.android.material.snackbar.Snackbar transientBottomBar, int event) {
                super.onDismissed(transientBottomBar, event);
                // Move FAB menu down when Snackbar closes
                View fabMenu = findViewById(R.id.fab_menu);
                if (fabMenu != null) {
                    android.view.ViewGroup.MarginLayoutParams params = (android.view.ViewGroup.MarginLayoutParams) fabMenu.getLayoutParams();
                    params.setMargins(params.leftMargin, params.topMargin, params.rightMargin, (int) (50 * getResources().getDisplayMetrics().density)); // Set to standard 20dp
                    fabMenu.setLayoutParams(params);
                }
            }
            });

            // 1. Set the Action Button color to White
            snackbar.setActionTextColor(getResources().getColor(R.color.lightBlue));

            snackbar.setAction("OK", v -> snackbar.dismiss());
            snackbar.show();
        }

        setupFloatingActionMenu();

    }

    public void refreshActivity() {
        refreshTextViews(DatabaseHelper.getInstance(this).
                getDailyDevotionByDate(DateManager.getInstance().getDateString()));
    }

    private void refreshTextViews(DailyDevotion devItem) {
        if (devItem == null) {
            fillTextViewsWithEmptyText();
            Toast.makeText(this, getString(R.string.notfounddailydevotion) + " (" +
                    DateManager.getInstance().getDateString() + ")", Toast.LENGTH_SHORT).show();
        } else {
            setTextViews(DateManager.getInstance().getFormattedDateWithDayName(this), devItem);
        }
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

//    @Override
//    public boolean onCreateOptionsMenu(Menu menu) {
//        // Inflate the menu; this adds items to the action bar if it is present.
//        getMenuInflater().inflate(R.menu.main_app, menu);
//        return true;
//    }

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

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        // Handle navigation view item clicks here.
        int id = item.getItemId();

        if (id == R.id.nav_actual_lecture) {
            DateManager.getInstance().setActualDate();
            refreshTextViews(DatabaseHelper.getInstance(this).
                    getDailyDevotionByDate(DateManager.getInstance().getDateString()));

        } else if (id == R.id.nav_search_by_date) {
            DialogFragment newFragment = new DatePickerFragment();
            Bundle bundle = null;
            try {
                bundle = getBundleForDatePicker();
            } catch (ParseException e) {
                e.printStackTrace();
            }

            if (bundle != null) {
                newFragment.setArguments(bundle);
                newFragment.show(getSupportFragmentManager(), "datePicker");
            }

        } else if (id == R.id.nav_favorites) {
            Intent intent = new Intent(this, FavoritesActivity.class);
            startActivityForResult(intent, FAVORITES_REQUEST_CODE);

        } else if (id == R.id.nav_help) {
            Intent intent = new Intent(this, HelpActivity.class);
            startActivity(intent);

        } else if (id == R.id.nav_info) {
            Intent intent = new Intent(this, InfoActivity.class);
            startActivity(intent);
        }

        DrawerLayout drawer = findViewById(R.id.drawer_layout);
        drawer.closeDrawer(GravityCompat.START);
        return true;
    }

    private void setupFloatingActionMenu() {
        // 1. Add to Favorites FAB
        com.getbase.floatingactionbutton.FloatingActionButton fabFavorites = findViewById(R.id.fab_favorites);
        if (fabFavorites != null) {
            fabFavorites.setOnClickListener(v -> {
                addToFavorites();
                // Collapse menu after action
                ((com.getbase.floatingactionbutton.FloatingActionsMenu) findViewById(R.id.fab_menu)).collapse();
            });
        }

        // 2. Go to Bible FAB
        com.getbase.floatingactionbutton.FloatingActionButton fabBible = findViewById(R.id.fab_bible);
        if (fabBible != null) {
            fabBible.setOnClickListener(v -> {
                Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("http://www.abibliamindenkie.hu"));
                startActivity(browserIntent);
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

        // 4. Drawer Toggle FAB
        com.getbase.floatingactionbutton.FloatingActionButton fabToggle = findViewById(R.id.fab_toggle);
        if (fabToggle != null) {
            fabToggle.setOnClickListener(view -> {
                DrawerLayout drawer = findViewById(R.id.drawer_layout);
                if (drawer.isDrawerOpen(GravityCompat.START)) {
                    drawer.closeDrawer(GravityCompat.START);
                } else {
                    drawer.openDrawer(GravityCompat.START);
                }
                ((com.getbase.floatingactionbutton.FloatingActionsMenu) findViewById(R.id.fab_menu)).collapse();
            });
        }
    }

    private void addToFavorites() {
        if (DatabaseHelper.getInstance(this).getDailyDevotionByDate(DateManager.getInstance().getDateString()) != null) {
            boolean inserted = DatabaseHelper.getInstance(this).insertFavoriteIfNotExist(DateManager.getInstance().getDateString());

            if (inserted) {
                com.google.android.material.snackbar.Snackbar.make(findViewById(R.id.content_main_app),
                        "Kedvencekhez hozzáadva: " + DateManager.getInstance().getFormattedDateWithDayName(this),
                        com.google.android.material.snackbar.Snackbar.LENGTH_LONG).setAction("OK", null).show();
            } else {
                com.google.android.material.snackbar.Snackbar.make(findViewById(R.id.content_main_app), "Már szerepel a kedvencekben.", com.google.android.material.snackbar.Snackbar.LENGTH_SHORT).show();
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
                    exception.printStackTrace();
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

            Locale.setDefault(new Locale("HU"));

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


}
