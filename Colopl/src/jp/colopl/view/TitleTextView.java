package jp.colopl.view;

import jp.colopl.StartActivity;
import jp.colopl.R;
import android.app.Activity;
import android.content.Context;
import android.util.AttributeSet;
import android.util.Log;
import android.view.MotionEvent;
import android.webkit.WebView;

public class TitleTextView extends GestureDetectableTextView {

	private WebView webView = null;
	private int rid = 0;
	
	public TitleTextView(Context context){
		super(context);
	}

	public TitleTextView(Context context, AttributeSet attrs) {
		super(context, attrs);
		String packageName = context.getApplicationContext().getPackageName(); // jp.colopl
		rid = attrs.getAttributeResourceValue("http://schemas.android.com/apk/res/"+packageName, "targetToDoubleTapScroll", 0);
		// Activity からの setContentView が完了してないため、ここで findViewById しても webView は取れない。 
	}

	public TitleTextView(Context context, AttributeSet attrs, int defStyle) {
		super(context, attrs, defStyle);
	}
	
	public void setWebView( WebView webView ){
		this.webView = webView;
	}

	public WebView getWebView(){
		if( webView == null ){
			webView = (WebView) ((StartActivity) getContext()).findViewById(rid);
		}
		return webView;
	}
	
	@Override
	public boolean onSingleTapUp(MotionEvent e) {
		if(getWebView() != null){
			getWebView().scrollTo( getScrollX(), 0);
			return true;
		}
		return false;
	}
}
