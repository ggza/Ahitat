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
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.DatePicker;
import android.widget.TextView;
import android.widget.Toast;

import com.getbase.floatingactionbutton.FloatingActionButton;
import com.getbase.floatingactionbutton.FloatingActionsMenu;

import java.text.ParseException;
import java.util.Locale;

import androidx.activity.EdgeToEdge;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;


public class MainAppActivity extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener, DatePickerDialog.OnDateSetListener, ShareTypeListenerInterface {

    TextView actual_date, delelott, delutan, amTitle, amVerse, amDailyDevotion, amDailyDevotionAuthor, bibleLecture, prayer, pmTitle, pmVerse, pmDailyDevotion, pmDailyDevotionAuthor;

    public static final int FAVORITES_REQUEST_CODE = 0xe23;
    public static final int AM_DAILYDEVOTION = 0;
    public static final int PM_DAILYDEVOTION = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 1. Edge-to-Edge engedélyezése (Ez a kért javítás)
        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_main_app); // Vagy ami a layoutod neve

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
        setTitle(R.string.main_app__activity_title);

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

        initFloatingActionButtonMenu();

        refreshTextViews(DatabaseHelper.getInstance(this).
                getDailyDevotionByDate(DateManager.getInstance().getDateString()));

        DrawerLayout mDrawerLayout = findViewById(R.id.drawer_layout);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, mDrawerLayout, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        mDrawerLayout.addDrawerListener(toggle);
        toggle.syncState();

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

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.main_app, menu);
        return true;
    }

    @Override
    protected void onActivityResult( int requestCode, int resultCode, Intent data) {
     super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == FAVORITES_REQUEST_CODE) {
            refreshActivity();
        }
    }


    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        int id = item.getItemId();

        if (id == R.id.go_to_bible) {
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("http://www.abibliamindenkie.hu"));
            startActivity(browserIntent);
            return true;
        }

        if (DatabaseHelper.getInstance(this).getDailyDevotionByDate(DateManager.getInstance().getDateString()) != null) {
            boolean ret = DatabaseHelper.getInstance(this).
                    insertFavoriteIfNotExist(DateManager.getInstance().getDateString());

            if (ret) {
                if (id == R.id.add_to_favorites) {
                    Snackbar.make(findViewById(R.id.content_main_app), "Kedvencekhez hozzáadva: " + DateManager.getInstance().getFormattedDateWithDayName(this), Snackbar.LENGTH_LONG)
                            .setAction("clicked", null)
                            .show();
                }
        }

            return true;
        }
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

            newFragment.setArguments(bundle);
            newFragment.show(getSupportFragmentManager(), "datePicker");

        } else if (id == R.id.nav_favorites) {
            Intent intent = new Intent(this, FavoritesActivity.class);
            startActivityForResult(intent, FAVORITES_REQUEST_CODE);
        } else if (id == R.id.nav_share) {
            DialogFragment newChoice = new ChoiceDialogFragment();
            newChoice.show(getSupportFragmentManager(), "choseDailyDevotionType");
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

    private void initFloatingActionButtonMenu() {
        final FloatingActionsMenu floatingActionsMenu = findViewById(R.id.fab_menu);
        final FloatingActionButton goBack = findViewById(R.id.action_go_back);
        goBack.setOnClickListener(view -> {
            DateManager.getInstance().stepToPreviousDay();
            refreshTextViews(DatabaseHelper.getInstance(MainAppActivity.this).
                    getDailyDevotionByDate(DateManager.getInstance().getDateString()));
            floatingActionsMenu.collapse();
        });
        final FloatingActionButton goForward = findViewById(R.id.action_go_forward);
        goForward.setOnClickListener(view -> {
            DateManager.getInstance().stepToNextDay();
            refreshTextViews(DatabaseHelper.getInstance(MainAppActivity.this).
                    getDailyDevotionByDate(DateManager.getInstance().getDateString()));
            floatingActionsMenu.collapse();
        });

        final View floatingMenuBackground = findViewById(R.id.floating_menu_background);
        floatingMenuBackground.setOnClickListener(view -> floatingActionsMenu.collapse());

        floatingActionsMenu.setOnFloatingActionsMenuUpdateListener(new FloatingActionsMenu.OnFloatingActionsMenuUpdateListener() {
            @Override
            public void onMenuExpanded() {
                floatingMenuBackground.setVisibility(View.VISIBLE);
            }

            @Override
            public void onMenuCollapsed() {
                floatingMenuBackground.setVisibility(View.GONE);
            }
        });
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
            //lokalizacio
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
