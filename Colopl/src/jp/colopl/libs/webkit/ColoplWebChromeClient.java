package jp.colopl.libs.webkit;

import jp.colopl.R;
import jp.colopl.StartActivity;
import jp.colopl.dialog.ColoplDialog;
import android.content.DialogInterface;
import android.text.TextUtils;
import android.view.View;
import android.webkit.JsResult;
import android.webkit.WebChromeClient;
import android.webkit.WebView;

public class ColoplWebChromeClient extends WebChromeClient {

	private static final String DELIMITER = "~~";
	private StartActivity mActivity;
	
	public ColoplWebChromeClient(StartActivity activity){
		mActivity = activity;
	}
	
	@Override
	public boolean onJsAlert(WebView view, String url, String message, final JsResult result){
	    if ( !TextUtils.isEmpty(message) ) {
	    	String title = null;
	    	String body = null;

	    	int indexOfDelimiter = message.indexOf(DELIMITER);
	    	if( indexOfDelimiter != 0){
	    		String[] tmp = message.split(DELIMITER);
	    		if( tmp != null ){
	    			body = tmp[0];
	    			if( tmp.length > 1 ){
	    				title = tmp[1];
	    			}
	    		}
	    	}
	    	else{
	    		body = message;
	    	}
	    	
	    	final ColoplDialog dialog = new ColoplDialog.Builder(mActivity).createJsAlertDialog();
	    	if(! TextUtils.isEmpty(title) ){
	    		dialog.setText1(title);
	    	}
	    	dialog.setText2(body);
	        dialog.setPositiveButton(R.string.ok, new View.OnClickListener() {
	        	@Override
				public void onClick(View v) {
	        		result.confirm();
					dialog.dismiss();
				}
			});
	        dialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
				@Override
				public void onDismiss(DialogInterface dialog) {
					result.cancel();
				}
			});
	        dialog.show();
	        return true;
	    }
	    
	    return false;
	}
	
	
	// javascript 側からの呼び出しで confirm がブロックされないために使えない。
	// result.confirm() か result.cancel() を呼び出した時点で、呼び出し元の confirm から値が返ってくるのが
	// ただしい動作だと思ってたんだけどそうならない。
	/*
	@Override
	public boolean onJsConfirm (WebView view, String url, String message, final JsResult result){
	    if ( !TextUtils.isEmpty(message) ) {
	    	String title = null;
	    	String body = null;

	    	int indexOfDelimiter = message.indexOf(DELIMITER);
	    	if( indexOfDelimiter != 0){
	    		String[] tmp = message.split(DELIMITER);
	    		if( tmp != null ){
	    			body = tmp[0];
	    			if( tmp.length > 1 ){
	    				title = tmp[1];
	    			}
	    		}
	    	}
	    	else{
	    		body = message;
	    	}
	    	
	    	final ColoplDialog dialog = new ColoplDialog.Builder(mActivity).createJsAlertDialog();
	    	if(! TextUtils.isEmpty(title) ){
	    		dialog.setText1(title);
	    	}
	    	dialog.setText2(body);
	        dialog.setPositiveButton(R.string.ok, new View.OnClickListener() {
	        	@Override
				public void onClick(View v) {
	        		result.confirm();
					dialog.dismiss();
				}
			});
	        dialog.setNegativeButton(R.string.cancel, new View.OnClickListener() {
	        	@Override
				public void onClick(View v) {
	        		result.cancel();
					dialog.dismiss();
				}
			});
	        dialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
				@Override
				public void onDismiss(DialogInterface dialog) {
					result.cancel();
				}
			});
	        dialog.show();
	        return true;
	    }
	    else{
	    	return false;
	    }
	}
	*/
}
