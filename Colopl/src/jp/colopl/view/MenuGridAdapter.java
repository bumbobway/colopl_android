package jp.colopl.view;

import jp.colopl.R;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

public class MenuGridAdapter extends ArrayAdapter<GridMenuIcon> {

    private LayoutInflater inflater;  
    private int layoutId;  
        
    public class ViewHolder {  
        TextView textView;  
        ImageView imageView;
    }   
    
    public MenuGridAdapter(Context context, int layoutId, GridMenuIcon[] objects) {  
        super(context, 0, objects);
        this.inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);  
        this.layoutId = layoutId;  
    }  

    @Override  
    public View getView(int position, View convertView, ViewGroup parent) {  
        ViewHolder holder;  

        if (convertView == null) {  
            convertView = inflater.inflate(layoutId, parent, false);  
            holder = new ViewHolder();  
            holder.textView = (TextView) convertView.findViewById(R.id.textview);  
            holder.imageView = (ImageView) convertView.findViewById(R.id.imageview);
            convertView.setTag(holder);  
        } else {  
            holder = (ViewHolder) convertView.getTag();  
        }  
        GridMenuIcon gridMenuIcon= getItem(position);  
        holder.textView.setText(gridMenuIcon.getTitle());  
        holder.imageView.setImageResource(gridMenuIcon.getIconId());
        return convertView;  
    }  
}
