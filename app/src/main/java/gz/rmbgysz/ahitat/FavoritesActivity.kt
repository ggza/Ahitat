package gz.rmbgysz.ahitat

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.ListView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.text.ParseException

class FavoritesActivity : AppCompatActivity(), UpdateFavoritesInterface {

    private lateinit var listView: ListView
    private lateinit var adapter: FavoritesAdapter
    private lateinit var fabDelete: FloatingActionButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setTheme(R.style.MainAppTheme)
        setContentView(R.layout.activity_favorites)

        val favoritesToolbar = findViewById<Toolbar>(R.id.favorites_toolbar)
        setSupportActionBar(favoritesToolbar)

        supportActionBar?.setDisplayHomeAsUpEnabled(false)
        supportActionBar?.setDisplayShowHomeEnabled(false)

        listView = findViewById(R.id.favorites_list)
        fabDelete = findViewById(R.id.fab_delete_favorites)

        adapter = FavoritesAdapter(this)

        listView.adapter = adapter

        listView.setOnItemClickListener { _, _, position, _ ->
            val item = listView.getItemAtPosition(position) as Favorite
            try {
                DateManager.setDate(item.date)
                finish()
            } catch (e: ParseException) {
                e.printStackTrace()
            }
        }

        val fabBack = findViewById<FloatingActionButton>(R.id.fab_back_favorites)
        fabBack?.setOnClickListener { onBackPressedDispatcher.onBackPressed() }

        fabDelete.setOnClickListener { showAlertDialog() }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        return true
    }

    override fun onPrepareOptionsMenu(menu: Menu): Boolean {
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
        }
        return super.onOptionsItemSelected(item)
    }

    override fun updateMenu(count: Int) {
        if (count > 0) {
            fabDelete.show()
        } else {
            fabDelete.hide()
        }
    }

    override fun gotPositiveResult() {
        adapter.deleteItemsAndRefresh()
    }

    override fun gotNegativeResult() {}

    private fun showAlertDialog() {
        val listener: UpdateFavoritesInterface = this
        val builder = AlertDialog.Builder(this)

        builder.setTitle(getString(R.string.deletetitle))
        builder.setMessage(getString(R.string.areyousure))

        builder.setPositiveButton(getString(R.string.ok2)) { dialog, _ ->
            listener.gotPositiveResult()
            dialog.dismiss()
        }

        builder.setNegativeButton(getString(R.string.cancel)) { dialog, _ ->
            listener.gotNegativeResult()
            dialog.dismiss()
        }
        builder.show()
    }
}