package jp.colopl.view;

import android.widget.ImageView;
import android.widget.TextView;

public class MenuItemContainer {

    private TextView textView;  
    private ImageView imageView;
    
    public void setImageView(ImageView imageView) {
    	this.imageView = imageView;
    }
    
    public ImageView getImageView() {
    	return this.imageView;
    }
    
    public void setTextView(TextView textView) {
    	this.textView = textView;
    }
    
    public TextView getTextView() {
    	return this.textView;
    }
    
}
