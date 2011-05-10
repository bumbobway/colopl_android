package jp.colopl.api.docomo;

import java.io.InputStream;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;

import jp.colopl.ColoplApplication;
import jp.colopl.R;
import jp.colopl.util.HTTP;

public class DoCoMoAPI {

	public static final String ENTRY_POINT = "https://api.spmode.ne.jp/nwLocation/GetLocation";
	public static final String SETTING_SITE_URL = "https://spmode.ne.jp/setting/apiControlAuthKeyClean.do";
	
	private static final String REQUEST_XML = "<?xml version=\"1.0\" encoding=\"UTF-8\"?><DDF ver=\"1.0\"><RequestInfo><RequestParam>"
								+ "<APIKey><APIKey1_ID>%s</APIKey1_ID ><APIKey2>%s</APIKey2></APIKey>"
								+ "<OptionProperty><AreaCode></AreaCode><AreaName></AreaName><Adr></Adr><AdrCode></AdrCode><PostCode></PostCode></OptionProperty>"
								+ "</RequestParam></RequestInfo></DDF>";
	
	public static final String PSEUDO_NAME_AS_LOCATION_PROVIDER = "DoCoMoSPApi";
	public static final float PSEUDO_ACCURACY = 250.0f;  // DoCoMo API は精度がないので便宜上精度を付ける必要がある
	
	public static final int RESULT_SUCCEEDED = 0;       // 2000 番台
	public static final int RESULT_SERVICE_ERROR = 2;   // 3000 番台
	public static final int RESULT_AUTHORIZE_ERROR = 3; // 4000 番台
	public static final int RESULT_REQUEST_INVALID_ERROR = -3;    // 5000 番
	public static final int RESULT_SYSTEM_ERROR = 4;    // 5000 番台(5000をのぞく)
	public static final int REULST_POST_ERROR = -2;     // post に失敗して InputStream が null で返ってきた
	public static final int RESULT_UNKNOWN_ERROR = -1;  // 仕様書にはないレスポンスコード
	
	/* Native暗号ライブラリ */
	static {
		System.loadLibrary("dcapikey");
	}
	
	public native static String getApiKey1();
	public native static String getApiKey2();
	
	public static String getRequestXML(){
		return String.format(REQUEST_XML, getApiKey1(), getApiKey2() );
	}
	
	public static String getEntryPoint(){
		return ENTRY_POINT;
	}
	
	public static boolean isAvailableDoCoMoAPI(ColoplApplication app){
		return app.isCarrierDoCoMo() && app.isMobileConnectivity();
	}
	
	public static AlertDialog getDialogToOpenSPModeAuthorize(final Context context, final String url){
		return new AlertDialog.Builder(context)
		.setIcon(R.drawable.spacedog)
		.setTitle( context.getString(R.string.need_spmode_authorize_title) )
		.setMessage( context.getString(R.string.need_spmode_authorize_message) )
		.setCancelable(true)
		.setPositiveButton( context.getString(R.string.need_spmode_authorize_ok), new DialogInterface.OnClickListener() {
			@Override
			public void onClick( DialogInterface dialog, int whichButton) {
				Intent intent = new Intent( Intent.ACTION_VIEW, Uri.parse( url != null ? url : "" ) );
				context.startActivity(intent);
				dialog.dismiss();
			}
		})
		.setNegativeButton( R.string.need_spmode_authorize_cancel, null )
		.create();
	}
	
	public InputStream post(){
		return HTTP.postXML(DoCoMoAPI.ENTRY_POINT, DoCoMoAPI.getRequestXML() );
	}
	
	public DoCoMoLocationInfo getLocationInfo(){
		InputStream is = post();
		if( is == null ){
			return null;
		}
		DoCoMoLocationInfoHandler handler = new DoCoMoLocationInfoHandler();
		DoCoMoLocationInfo result = handler.parse(is);
		return result;
	}
	
}
