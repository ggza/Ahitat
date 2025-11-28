package gz.rmbgysz.ahitat;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import androidx.appcompat.widget.Toolbar;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ListView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.text.ParseException;

public class FavoritesActivity extends AppCompatActivity implements UpdateFavoritesInterface {

    private int selectedForDeleteCount = 0;
    private ListView listView;
    private FavoritesAdapter adapter;
    private FloatingActionButton fabDelete;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setTheme(R.style.MainAppTheme);
        setContentView(R.layout.activity_favorites);

        Toolbar favoritesToolbar = findViewById(R.id.favorites_toolbar);
        setSupportActionBar(favoritesToolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(false);
            getSupportActionBar().setDisplayShowHomeEnabled(false);
        }

        listView = findViewById(R.id.favorites_list);
        fabDelete = findViewById(R.id.fab_delete_favorites);

        adapter = new FavoritesAdapter(this);

        // Assign adapter to ListView
        listView.setAdapter(adapter);

        // ListView Item Click Listener
        listView.setOnItemClickListener((parent, view, position, id) -> {

            // ListView Clicked item value
            Favorite item = (Favorite) listView.getItemAtPosition(position);

            try {
                DateManager.getInstance().setDate(item.getDate());
                finish();
            } catch (ParseException e) {
                e.printStackTrace();
            }
        });

        // Initialize Back FAB
        FloatingActionButton fabBack = findViewById(R.id.fab_back_favorites);
        if (fabBack != null) {
            fabBack.setOnClickListener(view -> {
                // This closes the FavoritesActivity and returns to the previous screen
                getOnBackPressedDispatcher().onBackPressed();
            });
        }
        
        // Initialize Delete FAB
        if (fabDelete != null) {
            fabDelete.setOnClickListener(view -> showAlertDialog());
        }
    }


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        return true;
    }

    @Override
    public boolean onPrepareOptionsMenu (Menu menu) {
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home)
            finish();
        return super.onOptionsItemSelected(item);
    }

    public void updateMenu(int count) {
        this.selectedForDeleteCount = count;
        if (fabDelete != null) {
            if (count > 0) {
                fabDelete.show();
            } else {
                fabDelete.hide();
            }
        }
    }

    public void gotPositiveResult() {
        adapter.deleteItemsAndRefresh();
    }

    public void gotNegativeResult() {
    }

    public void showAlertDialog() {
        final UpdateFavoritesInterface listener = this;
        AlertDialog.Builder builder = new AlertDialog.Builder(this);

        builder.setTitle(getString(R.string.deletetitle));
        builder.setMessage(getString(R.string.areyousure));

        builder.setPositiveButton(getString(R.string.ok2), (dialog, which) -> {
            listener.gotPositiveResult();
            dialog.dismiss();
        });

        builder.setNegativeButton(getString(R.string.cancel), (dialog, which) -> {
            // Do nothing
            listener.gotNegativeResult();
            dialog.dismiss();
        });
        builder.show();
    }
}
