package jp.colopl.view;

import android.content.Context;
import android.util.AttributeSet;
import android.util.Log;
import android.view.MotionEvent;
import android.webkit.WebView;

public class TitleTextView extends GestureDetectableTextView {

	private WebView webView = null;
	
	public TitleTextView(Context context){
		super(context);
	}

	public TitleTextView(Context context, AttributeSet attrs) {
		super(context, attrs);
	}

	public TitleTextView(Context context, AttributeSet attrs, int defStyle) {
		super(context, attrs, defStyle);
	}
	
	public void setWebView( WebView webView ){
		this.webView = webView;
	}

	public WebView getWebView(){
		return webView;
	}
	
	@Override
	public boolean onDoubleTap(MotionEvent e) {
		if(webView != null){
			webView.scrollTo( getScrollX(), 0);
			return true;
		}
		return false;
	}
}
