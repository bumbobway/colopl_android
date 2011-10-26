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

	private LayoutInflater inflater;
	private int numOfNewNotification;
	
	public NotificationAdapter(Context context, int textViewResourceId,
			List<JSONObject> items, int numOfNewNotification) {
		super(context, textViewResourceId, items);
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
		TextView description = (TextView)convertView.findViewById(R.id.description);
		TextView fedAt = (TextView)convertView.findViewById(R.id.fedAt);
		ImageView thumb = (ImageView)convertView.findViewById(R.id.thumbnail);
		TextView notificationUrl = (TextView)convertView.findViewById(R.id.notification_url);
		ImageView icon = (ImageView)convertView.findViewById(R.id.icon);
		JSONObject o = getItem(position);
		
		
		String contentText = null;
		String descriptionText = null;
		String fedAtText = null;
		String notifiUrlText = null;
		String thumbnailUrlText = null;
		String iconUrlText = null;
		
		try {
			contentText = o.getString("content");
			descriptionText = o.has("description") ? o.getString("description") : "";
			fedAtText = o.getString("fedAt");
			notifiUrlText = o.getString("url");
			thumbnailUrlText = o.getString("thumbnailUrl");
			iconUrlText = o.getString("iconUrl");
		} catch (JSONException e) {
			e.printStackTrace();
		}

		content.setText(contentText);
		description.setText(descriptionText);
		fedAt.setText(fedAtText);
		notificationUrl.setText(notifiUrlText);
		if( thumbnailUrlText == null ){
			thumb.setImageBitmap(null);
		} else{
			ImageLoader.start(thumbnailUrlText, thumb);
		}
		
		if( iconUrlText == null ){
			icon.setImageBitmap(null);
		} else {
			ImageLoader.start(iconUrlText, icon);
		}

		convertView.setBackgroundResource( position%2==0 ? R.color.notification_row_background_even : R.color.notification_row_background_odd);
		return convertView;
	}
}
