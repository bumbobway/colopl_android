package jp.colopl.libs.webkit;

import jp.colopl.R;
import jp.colopl.StartActivity;
import jp.colopl.dialog.ColoplDialog;
import android.content.DialogInterface;
import android.net.http.SslError;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewStub;
import android.webkit.JsPromptResult;
import android.webkit.JsResult;
import android.webkit.SslErrorHandler;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.widget.EditText;

public class ColoplWebChromeClient extends WebChromeClient {

	private static final String DELIMITER = "~~";
	private StartActivity mActivity;
	
	public ColoplWebChromeClient(StartActivity activity){
		mActivity = activity;
	}
	
	@Override
	public boolean onJsAlert(WebView view, String url, String message, final JsResult result){
	    if ( TextUtils.isEmpty(message) ) {
	    	return false;
	    }
	    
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
	    		dialog.setConfirmed(true);
	    		dialog.dismiss();
	    	}
	    });
	    dialog.setOnCancelListener(new DialogInterface.OnCancelListener() {
	    	@Override
	    	public void onCancel(DialogInterface dialog) {
	    		((ColoplDialog) dialog).setConfirmed(false);
	    		dialog.dismiss();
	    	}
	    });
	    dialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
			
			@Override
			public void onDismiss(DialogInterface dialog) {
				if( ((ColoplDialog) dialog).isConfirmed() ){
					result.confirm();
				}
				else{
					result.cancel();
				}
			}
		});
	    dialog.show();
	    return true;
	}
	
	
	@Override
	public boolean onJsConfirm (WebView view, String url, String message, final JsResult result){
	    if ( TextUtils.isEmpty(message) ) {
	    	return false;
	    }
	    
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
	    		dialog.setConfirmed(true);
	    		dialog.dismiss();
	    	}
	    });
	    dialog.setNegativeButton(R.string.cancel, new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				dialog.setConfirmed(false);
	    		dialog.dismiss();
			}
		});
	    dialog.setOnCancelListener(new DialogInterface.OnCancelListener() {
	    	@Override
	    	public void onCancel(DialogInterface dialog) {
	    		((ColoplDialog) dialog).setConfirmed(false);
	    		dialog.dismiss();
	    	}
	    });
	    dialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
			
			@Override
			public void onDismiss(DialogInterface dialog) {
				if( ((ColoplDialog) dialog).isConfirmed() ){
					result.confirm();
				}
				else{
					result.cancel();
				}
			}
		});
	    dialog.show();
	    return true;
	}
	
	
	@Override
	public boolean onJsPrompt (WebView view, String url, String message, String defaultValue, final JsPromptResult result){
	    if ( TextUtils.isEmpty(message) ) {
	    	return false;
	    }
	    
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
	    ViewStub stub = (ViewStub) dialog.findViewById(R.id.stub);
	    stub.setVisibility(View.VISIBLE);
	    stub.setLayoutResource(R.layout.colopl_dialog_edittext);
	    View inflated = stub.inflate();
	    final EditText editText = (EditText) inflated.findViewById(R.id.edit1);
	    if(! TextUtils.isEmpty(title) ){
	    	dialog.setText1(title);
	    }
	    dialog.setText2(body);
	    dialog.setPositiveButton(R.string.ok, new View.OnClickListener() {
	    	@Override
	    	public void onClick(View v) {
	    		dialog.setConfirmed(true);
	    		dialog.dismiss();
	    	}
	    });
	    dialog.setNegativeButton(R.string.cancel, new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				dialog.setConfirmed(false);
	    		dialog.dismiss();
			}
		});
	    dialog.setOnCancelListener(new DialogInterface.OnCancelListener() {
	    	@Override
	    	public void onCancel(DialogInterface dialog) {
	    		((ColoplDialog) dialog).setConfirmed(true);
	    		dialog.dismiss();
	    	}
	    });
	    dialog.setOnDismissListener(new DialogInterface.OnDismissListener() {			
			@Override
			public void onDismiss(DialogInterface dialog) {
				if( ((ColoplDialog) dialog).isConfirmed() ){
					result.confirm(editText.getText().toString());
				}
				else{
					result.cancel();
				}
			}
		});
	    dialog.show();
	    return true;
	}

	// https通信で画面が真っ白になる問題の回避策
	public void onReceivedSslError (WebView view, SslErrorHandler handler, SslError error) {
		 handler.proceed() ;
	}
}
