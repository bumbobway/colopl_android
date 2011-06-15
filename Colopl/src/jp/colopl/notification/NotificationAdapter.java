package jp.colopl.notification;

import java.util.List;

import org.json.JSONException;
import org.json.JSONObject;

import com.github.droidfu.imageloader.ImageLoader;

import jp.colopl.R;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

public class NotificationAdapter extends ArrayAdapter<JSONObject> {

	private List<JSONObject> items;
	private LayoutInflater inflater;
	private int numOfNewNotification;
	
	public NotificationAdapter(Context context, int textViewResourceId,
			List<JSONObject> items, int numOfNewNotification) {
		super(context, textViewResourceId, items);
		this.items= items;
		this.inflater = (LayoutInflater)context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
		this.numOfNewNotification = numOfNewNotification;
	}
	
	@Override
	public View getView(int position, View convertView, ViewGroup parent) {
		if(convertView == null){  
			convertView = inflater.inflate(R.layout.notification_list_row, null);  
        }
		View view = convertView.findViewById(R.id.notification_row);
		if (numOfNewNotification >= (position + 1)) {
			view.setBackgroundColor(Color.argb(200, 0xBC, 0xDD, 0xF4));
		} else {
			view.setBackgroundColor(Color.TRANSPARENT);
		}
		TextView content = (TextView)convertView.findViewById(R.id.content);
		TextView fedAt = (TextView)convertView.findViewById(R.id.fedAt);
		ImageView thumb = (ImageView)convertView.findViewById(R.id.thumbnail);
		TextView notificationUrl = (TextView)convertView.findViewById(R.id.notification_url);
		ImageView icon = (ImageView)convertView.findViewById(R.id.icon);
		JSONObject o = items.get(position);
		try {
			content.setText(o.getString("content"));
			fedAt.setText(o.getString("fedAt"));
			notificationUrl.setText(o.getString("url"));
			ImageLoader.start(o.getString("thumbnailUrl"), thumb);
			ImageLoader.start(o.getString("iconUrl"), icon);
		} catch (JSONException e) {
			e.printStackTrace();
		}
		return convertView;
	}
}
