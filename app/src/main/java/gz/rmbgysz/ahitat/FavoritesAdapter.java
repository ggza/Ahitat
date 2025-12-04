package gz.rmbgysz.ahitat;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.TextView;

import java.util.ArrayList;

/**
 * Created by gzoli on 2017.02.15..
 */

public class FavoritesAdapter extends BaseAdapter{

    private static final String TAG = "FavoritesAdapter";
    private final Context mContext;
    private final UpdateFavoritesInterface listener;
    private final LayoutInflater mInflater;
    private ArrayList<Favorite> mDataSource;
    private final ArrayList<String> mSelectedForDelete;

    public FavoritesAdapter(Context context) {
        this.mContext = context;
        this.mInflater = (LayoutInflater)mContext.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        this.listener = (UpdateFavoritesInterface) mContext;
        mSelectedForDelete = new ArrayList<>();
        mDataSource = DatabaseHelper.getInstance(mContext).getAllFavoritesWithTitles();
    }

    @Override
    public int getCount() {
        return mDataSource.size();
    }

    @Override
    public Object getItem(int position) {
        return mDataSource.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        View rowView = mInflater.inflate(R.layout.list_item, parent, false);
        CheckBox selectedForDelete = rowView.findViewById(R.id.deleteCheckBox);

        final Favorite favorite = (Favorite) getItem(position);
        selectedForDelete.setOnClickListener(v -> {
            CheckBox cb = (CheckBox) v;

            if (cb.isChecked()) {
                if (!mSelectedForDelete.contains(favorite.getDate())) {
                    mSelectedForDelete.add(favorite.getDate());
                }
            }

            else {
                mSelectedForDelete.remove(favorite.getDate());
            }

            try {
                listener.updateMenu(mSelectedForDelete.size());
            }
            catch (ClassCastException exception) {
                Log.e(TAG, "Listener must implement UpdateFavoritesInterface", exception);
            }

        });

        TextView datum = rowView.findViewById(R.id.dailyDevotionDate);
        TextView de_cim = rowView.findViewById(R.id.amTitle);
        TextView du_cim = rowView.findViewById(R.id.pmTitle);

        datum.setText(favorite.getFormattedDatum());
        de_cim.setText(favorite.getAmTitle());
        du_cim.setText(favorite.getPmTitle());

        return rowView;
    }

    public void deleteItemsAndRefresh() {
        // Use the new batch delete method for better performance
        if (!mSelectedForDelete.isEmpty()) {
            DatabaseHelper.getInstance(this.mContext).deleteFavorites(mSelectedForDelete);
            mSelectedForDelete.clear();
            
            // Refresh the list
            mDataSource = DatabaseHelper.getInstance(mContext).getAllFavoritesWithTitles();
            this.notifyDataSetChanged();
            listener.updateMenu(mSelectedForDelete.size());
        }
    }

}
