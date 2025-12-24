package gz.rmbgysz.ahitat

import android.annotation.SuppressLint
import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.CheckBox
import android.widget.TextView

class FavoritesAdapter(private val context: Context) : BaseAdapter() {

    private val listener: UpdateFavoritesInterface = context as UpdateFavoritesInterface
    private val inflater: LayoutInflater = context.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
    private var dataSource: ArrayList<Favorite> = DatabaseHelper.getInstance(context).getAllFavoritesWithTitles()
    private val selectedForDelete = ArrayList<String>()

    override fun getCount(): Int {
        return dataSource.size
    }

    override fun getItem(position: Int): Any {
        return dataSource[position]
    }

    override fun getItemId(position: Int): Long {
        return position.toLong()
    }

    @SuppressLint("ViewHolder")
    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val rowView = inflater.inflate(R.layout.list_item, parent, false)
        val selectedForDeleteCheckBox = rowView.findViewById<CheckBox>(R.id.deleteCheckBox)

        val favorite = getItem(position) as Favorite
        selectedForDeleteCheckBox.setOnClickListener { v ->
            val cb = v as CheckBox

            if (cb.isChecked) {
                if (!selectedForDelete.contains(favorite.date)) {
                    selectedForDelete.add(favorite.date)
                }
            } else {
                selectedForDelete.remove(favorite.date)
            }

            try {
                listener.updateMenu(selectedForDelete.size)
            } catch (exception: ClassCastException) {
                Log.e(TAG, "Listener must implement UpdateFavoritesInterface", exception)
            }
        }

        val datum = rowView.findViewById<TextView>(R.id.dailyDevotionDate)
        val deCim = rowView.findViewById<TextView>(R.id.amTitle)
        val duCim = rowView.findViewById<TextView>(R.id.pmTitle)

        datum.text = favorite.formattedDatum
        deCim.text = favorite.amTitle
        duCim.text = favorite.pmTitle

        return rowView
    }

    fun deleteItemsAndRefresh() {
        if (selectedForDelete.isNotEmpty()) {
            DatabaseHelper.getInstance(context).deleteFavorites(selectedForDelete)
            selectedForDelete.clear()

            dataSource = DatabaseHelper.getInstance(context).getAllFavoritesWithTitles()
            notifyDataSetChanged()
            listener.updateMenu(selectedForDelete.size)
        }
    }

    companion object {
        private const val TAG = "FavoritesAdapter"
    }
}