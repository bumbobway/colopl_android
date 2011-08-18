package jp.colopl;

import java.util.ArrayList;
import java.util.List;

import com.github.droidfu.imageloader.ImageLoader;

import android.content.Context;
import android.graphics.Color;
import android.os.Parcelable;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

public class SortingAppAdapter extends ArrayAdapter<Parcelable> {

	private static final String TAG = "SortingAppAdapter";
	
	private LayoutInflater inflater;
	private ArrayList<Integer> history = new ArrayList<Integer>();
	
	private static class ViewHolder{
		TextView textView;
		ImageView imageView;
	}

	public SortingAppAdapter(Context context, int textViewResourceId, List<Parcelable> objects){
		super(context, textViewResourceId, objects);
		this.inflater = (LayoutInflater)context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
	}

	@Override
	public View getView(int position, View convertView, ViewGroup parent) {
		
		ViewHolder holder;
		
		if(convertView == null){  
			convertView = inflater.inflate(R.layout.sorting_app_list_row, null);
			holder = new ViewHolder();
			holder.textView = (TextView) convertView.findViewById(R.id.text1);
			holder.imageView = (ImageView) convertView.findViewById(R.id.image1);
			convertView.setTag(holder);
        }
		else{
			holder = (ViewHolder) convertView.getTag();
		}
		
		ColoplApp item = getItem(position);
		holder.textView.setText(item.getName());
		ImageLoader.start(item.getIconUrl(), holder.imageView);
		
		Log.d(TAG, "position:" + position + "" + isEnabled(position));

		if( isEnabled(position) ){
			convertView.setBackgroundDrawable( null );
			holder.textView.setTextColor( Color.BLACK );
		}
		else{
			convertView.setBackgroundResource( R.drawable.list_selector_background_pressed );
			holder.textView.setTextColor( Color.GRAY );
		}

		return convertView;
	}
	
	@Override
	public ColoplApp getItem(int position){
		return (ColoplApp) super.getItem(position);
	}

	public void undoAppSelection(){
		if( history.size() == 0 ){
			return;
		}
		int lastSelect = history.remove(history.size()-1);
		swapItem(history.size(), lastSelect, false);
	}

	public void selectToSwapItem(int srcPos){
		if( history.size() >= getCount() ){
			return;
		}
		swapItem(srcPos, history.size(), true);
		history.add(srcPos);
	}
	
	private void swapItem(int srcPos, int dstPos, boolean isForward){
		ColoplApp app = getItem(srcPos);
		remove(app);
		insert(app, dstPos);
		notifyDataSetChanged();
	}
	
	@Override
	public boolean isEnabled(int position){
		return position >= history.size();
	}

	public int getHistorySize() {
		return history.size();
	}
	
}
