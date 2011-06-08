package jp.colopl.notification;

import java.util.List;

import org.json.JSONException;
import org.json.JSONObject;

import com.github.droidfu.imageloader.ImageLoader;

import jp.colopl.R;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

public class NotificationAdapter extends ArrayAdapter<JSONObject> {

	private List<JSONObject> items;
	private LayoutInflater inflater;
	
	public NotificationAdapter(Context context, int textViewResourceId,
			List<JSONObject> items) {
		super(context, textViewResourceId, items);
		this.items= items;
		this.inflater = (LayoutInflater)context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
	}
	
	@Override
	public View getView(int position, View convertView, ViewGroup parent) {
		if(convertView == null){  
			convertView = inflater.inflate(R.layout.notification_list_row, null);  
        }
		TextView content = (TextView)convertView.findViewById(R.id.content);
		TextView fedAt = (TextView)convertView.findViewById(R.id.fedAt);
		ImageView thumb = (ImageView)convertView.findViewById(R.id.thumbnail);
		JSONObject o = items.get(position);
		try {
			content.setText(o.getString("content"));
			fedAt.setText(o.getString("fedAt"));
			ImageLoader.start(o.getString("thumbnailUrl"), thumb);
		} catch (JSONException e) {
			e.printStackTrace();
		}
		return convertView;
	}
}
