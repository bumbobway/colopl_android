package jp.colopl.libs.felica;

import java.util.Map;
import java.util.WeakHashMap;

import jp.colopl.util.Util;

import android.content.ComponentName;
import android.content.Intent;
import android.util.Log;

import com.felicanetworks.mfc.AppInfo;
import com.felicanetworks.mfc.Block;
import com.felicanetworks.mfc.BlockList;
import com.felicanetworks.mfc.Data;
import com.felicanetworks.mfc.Felica;
import com.felicanetworks.mfc.FelicaEventListener;
import com.felicanetworks.mfc.FelicaException;
import com.felicanetworks.mfc.PushIntentSegment;
import com.felicanetworks.mfc.PushStartBrowserSegment;
import com.felicanetworks.mfc.PushStartMailerSegment;
import com.felicanetworks.mfc.RandomData;

/**
 * MFCの利用方法のサンプルを示すクラス
 * 
 */
public class MobileFelicaClient implements FelicaEventListener {

	private static final String TAG = "MobileFelicaClient";

	public static final int ACTIVATE_ERROR = -1;
	public static final int ACTIVATE_OK = 0;
	public static final int ACTIVATE_ALREADY = 1;

	/* JNI ライブラリ */
	static {
		System.loadLibrary("mobfelica");
	}

	/* Felica 許可証の取得 */
	public native static String getPermit1();
	public native static String getPermit2();
	public native static String getPermit3();
	
	
	/**
	 * 許可証配列。必要に応じて適切な値を設定。 (サンプルアプリケーションではnullとしている)
	 */
	/*
	 * JNI 化しました。
	private static final String[] PERMITS = {
		//  00001 for DoCoMo
		  "MIICFDCCAQsWBDAwMDEWAjAyFgYwMDAwMDAWDFNOMDAwMDAwMDI0NRYEMDAwMDAqGBMyMDExMDYyMjAwMDAwMCswOTAwGBMyMDk5MTIzMTIzNTk1OSswOTAwFghTVjAwMDA0MxYzaHR0cHM6Ly9tcy5mbm9wZi5qcC93cy9yZXZvY2F0aW9uP2s9MDImaT0xMDAwMDEmbj0xMHgwEhYEMDAwMQQKMAgWBjEwMDAwMTA0FgQwMDAyBCwwKgQCAAAEAgAHMCAwHhYERkUwMDAWMBQWCDAwMDA3NENCFggwMDAwNzRDQjAsFgQwMDA0BCQwIgQgupg3yNxw1Yb3oCKWPzUfpbBdquKDU9VeBL5txVKj15UDggEBACKNT1aQ4PPQ8KndWBsHiMEN6cpJdF/YckPymceeF2hnoGGfJMecnlMiLeJS/7o4dTE+UfxbiyohbDvDG2iOwvL04r9MfxHmhsWvqSk1ZTDrkCBfsCYB7BIgDUtGmOHiDzZBQXn7JF9OlB2Mgxd+H+cJ37ft2ucj+PUIrYPEu802qDi0cTnO0p4C7m7PI9d8Ewpo3JlPSnDxHUxyqnRHFb+Wuh9QTpaCZrrIumQRPCW9iHgAZ9WpNwJI7nKP8sWML0vJs9mCyNoqGik+7JvM4inHOzHbzv4FEQwwjfUPBgMG9CaTP1lDCk4uYQ0K7g6V4g03Fg6Nt0oi44tuCB2YnyU=",
		//  00002 for KDDI
		  "MIICFDCCAQsWBDAwMDEWAjAyFgYwMDAwMDAWDFNOMDAwMDAwMDI0NhYEMDAwMDAqGBMyMDExMDYyMjAwMDAwMCswOTAwGBMyMDk5MTIzMTIzNTk1OSswOTAwFghTVjAwMDA0MxYzaHR0cHM6Ly9tcy5mbm9wZi5qcC93cy9yZXZvY2F0aW9uP2s9MDImaT0xMDAwMDImbj0xMHgwEhYEMDAwMQQKMAgWBjEwMDAwMjA0FgQwMDAyBCwwKgQCAAAEAgAHMCAwHhYERkUwMDAWMBQWCDAwMDA3NENCFggwMDAwNzRDQjAsFgQwMDA0BCQwIgQgupg3yNxw1Yb3oCKWPzUfpbBdquKDU9VeBL5txVKj15UDggEBACfnnH4m0jpeFeRQDKtSZzGW5WIFNK2w69AuFYQeQ0BTYtN/tPOzZPIYLLRNuK3t6dbstWDvBVTVtjMWpKby4Cshl/FjD3fgTMUJm/VcgLpk2boOaKwbFv5LO5OFPBFxsUfDeELIvt+9ygQkDvHrWwTfunmctbgssYBfdmiaf042q8NCsiHyN+7gYcXXJaDL5KlFWGTQ9q6+MpSRpmVJaNacZ8LtVzha9TKQ6W1rgCOuS6UcaFjKhWN8ajMwzT/zxhvrRRKGhoJLfv0oCI5smWBgKHcr/ypWlyevHNZsktaGKExBsBEzLZKso8WnNxbC+GDoQs/pe/IaHJDZL0lKDUo=",
		//  00003 for Softbank
		  "MIICFDCCAQsWBDAwMDEWAjAyFgYwMDAwMDAWDFNOMDAwMDAwMDI0NxYEMDAwMDAqGBMyMDExMDYyMjAwMDAwMCswOTAwGBMyMDk5MTIzMTIzNTk1OSswOTAwFghTVjAwMDA0MxYzaHR0cHM6Ly9tcy5mbm9wZi5qcC93cy9yZXZvY2F0aW9uP2s9MDImaT0xMDAwMDMmbj0xMHgwEhYEMDAwMQQKMAgWBjEwMDAwMzA0FgQwMDAyBCwwKgQCAAAEAgAHMCAwHhYERkUwMDAWMBQWCDAwMDA3NENCFggwMDAwNzRDQjAsFgQwMDA0BCQwIgQgupg3yNxw1Yb3oCKWPzUfpbBdquKDU9VeBL5txVKj15UDggEBAGtxreCb/9H4kozBZhA1buixdbkajNry+sLLBEjYt5XvH9w8cVIPZCSz84rujeSsdijGF6ytpuC9UR/7P39gtfULNuIWswuuOTIelanJJkxpdYpR9nI2ZjDfddLkU4iXlt9FudnZwm/1kUn9PCyVjXc2Lfs3LNC9v9cSYojnz67bi0+Ld3ryNZptcu0a3dLYxtkVtTvfqBGAcRzzoBFl1a0xGrLFSOSV/qkPcsCV0gd1L2W9qPJ5pMVJYGk/qoh9P1m1fdzUuHacge1TmKPZuaE6lw0urJ8j7JGNgQ9rqouGAZSU1XyZhuGMJvLUyseDI4Ge1JlaHwcHhIDohHPOjSA="
	};
	*/
	public static final String[] getPermits() {
		return new String[]{
				getPermit1(), getPermit2(), getPermit3()
		};
	}
	
	private static final int SYSTEM_CODE = 0xfe00;

	/**
	 * Felicaインスタンス
	 */
	private Felica felica = null;

	private MobileFelicaClientCallback callback = null;

	// シングルトンにする
	private static MobileFelicaClient instance = new MobileFelicaClient();

	private MobileFelicaClient() {

	}

	public static MobileFelicaClient getInstance() {
		return instance;
	}

	public void setFelica(Felica felica) {
		this.felica = felica;
	}

	public void setCallback(MobileFelicaClientCallback callback) {
		this.callback = callback;
	}

	public byte[] getIDm(){
		// 状態チェック
		if( ! checkFelica() ){
			printErrorLog("Felica#getIDm() failed.");
			return null;
		}
		byte[] idm = null;
		try{
			felica.select(Felica.INTERFACE_WIRED, SYSTEM_CODE);
			idm = felica.getIDm();
		} catch (Exception e){
			printErrorLog("Felica#getIDm() exception = " + e.toString() );
		}
		return idm;
	}

    /**
     * ランダムサービスリード用ラップ
     * @param serviceCode		サービスコード
     * @param blockFrom	read希望のブロック番号from
     * @param blockTo		read希望のブロック番号from
     * @return	読み込み結果を１６進表意文字列で返却
     * @throws Exception
     */
    public String[] readRandom(int serviceCode,int blockFrom,int blockTo) throws Exception {
    	int i;
    	String[] result;
    	Data[] data;
    	RandomData[] m_rdmData;
    	BlockList blockList = new BlockList();

    	for (i = blockFrom ; i <= blockTo ; i++) {
    		blockList.add(new Block(serviceCode,i));
    	}
    	data  = felica.read(blockList);

    	m_rdmData = new RandomData[data.length];
    	for(i = 0 ; i < data.length ; i++) {
    		m_rdmData[i] = (RandomData)data[i];
    	}
    	result = new String[m_rdmData.length];
    	for(i = 0 ; i < m_rdmData.length ; i++) {
    		result[i] = Util.getDump(m_rdmData[i].getBytes());
    	}
    	return result;
    }
    
    /*
	 * 共通処理のサンプルコード
	 */

	
	/**
	 * Felicaの利用開始処理を実行します。
	 */
	public int activateFelica() {

		// 状態チェック
		if( ! checkFelica() ){
			printErrorLog("Felica#activateFelica() failed.");
			return ACTIVATE_ERROR;
		}

		try {
			// FeliCaチップの利用開始処理
			// 第1引数には、フェリカネットワークスより払い出された許可証
			// (複数ある場合は許可証配列)を、第2引数には、
			// 利用開始処理結果通知用リスナFelicaEventListenerを指定。
			felica.activateFelica(getPermits(), this);
			printDebugLog("Felica#activateFelica() succeeded. waiting...");
		} catch (IllegalArgumentException e) {
			// 不正な引数が指定された場合
			printErrorLog(e.getMessage());
			return ACTIVATE_ERROR;
		} catch (FelicaException e) {
			// FelicaExceptionをキャッチした場合
			handleFelicaException(e);
			if( e.getType() == FelicaException.TYPE_ALREADY_ACTIVATED ){
				return ACTIVATE_ALREADY;
			}
			return ACTIVATE_ERROR;
		} catch (Exception e) {
			// 予期せぬ例外をキャッチした場合
			handleUnexpectedException(e);
			return ACTIVATE_ERROR;
		}
		
		return ACTIVATE_OK;
	}

	/**
	 * Felicaの利用終了処理を実行します。
	 */
	public boolean inactivateFelica() {

		// 状態チェック
		if( !checkFelica() ){
			printErrorLog("Felica#inactivateFelica() failed");
			return false;
		}

		try {
			// FeliCaチップの利用終了処理
			// (Felica#activateFelica()の処理結果待ちの場合、利用開始処理をキャンセルする)
			felica.inactivateFelica();
			printDebugLog("Felica#inactivateFelica() succeeded!");
		} catch (FelicaException e) {
			// FelicaExceptionをキャッチした場合
			handleFelicaException(e);
			return false;
		} catch (Exception e) {
			// 予期せぬ例外をキャッチした場合
			handleUnexpectedException(e);
			return false;
		}
		
		return true;
	}

	/**
	 * Felicaチップをオープンします。
	 */
	public void open() throws Exception {

		// 状態チェック
		if( !checkFelica() ){
			printErrorLog("Felica#open() failed.");
			throw new Exception("checkFelica failed");
		}

		// FeliCaチップのオープン
		felica.open();
		printDebugLog("Felica#open() succeeded!");

	}

	/**
	 * Felicaチップをクローズします。
	 */
	public boolean close() {

		// 状態チェック
		if( !checkFelica() ){
			printErrorLog("Felica#close() failed.");
			return false;
		}

		try {
			// FeliCaチップのクローズ
			felica.close();
			printDebugLog("Felica#close() succeeded!");
		} catch (FelicaException e) {
			// FelicaExceptionをキャッチした場合
			handleFelicaException(e);
			return false;
		} catch (Exception e) {
			// 予期せぬ例外をキャッチした場合
			handleUnexpectedException(e);
			return false;
		}
		
		return true;
	}

	/*
	 * Push送信のサンプルコード
	 */

	/**
	 * Push送信によって、ブラウザを起動します。
	 */
	public boolean pushToStartBrowser(String url, String browserStartupParam) {

		// 状態チェック
		if( !checkFelica() ){
			printErrorLog("Felica#push() (start browser) failed.");
			return false;
		}

		try {
			// ブラウザ起動パラメータの生成
			PushStartBrowserSegment pushSegment = new PushStartBrowserSegment(url, browserStartupParam);

			// Push送信
			felica.push(pushSegment);

			printDebugLog("Felica#push() (start browser) succeeded!");
		} catch (IllegalArgumentException e) {
			// // 不正な引数が指定された場合
			printErrorLog(e.getMessage());
			return false;
		} catch (FelicaException e) {
			// FelicaExceptionをキャッチした場合
			handleFelicaException(e);
			return false;
		} catch (Exception e) {
			// 予期せぬ例外をキャッチした場合
			handleUnexpectedException(e);
			return false;
		}
		
		return true;
		
	}

	/**
	 * Push送信によって、メーラを起動します。
	 */
	public boolean pushToStartMailer(String[] to_address, String[] cc_address, String subject, String body) {

		// 状態チェック
		if( !checkFelica() ){
			printErrorLog("Felica#push() (start mailer) failed.");
			return false;
		}

		try {
			// メーラ起動パラメータの生成
			PushStartMailerSegment pushSegment = new PushStartMailerSegment(to_address, cc_address, subject, body, null);

			// Push送信
			felica.push(pushSegment);

			printDebugLog("Felica#push() (start mailer) succeeded!");
		} catch (IllegalArgumentException e) {
			// 不正な引数が指定された場合
			printErrorLog(e.getMessage());
			return false;
		} catch (FelicaException e) {
			// FelicaExceptionをキャッチした場合
			handleFelicaException(e);
			return false;
		} catch (Exception e) {
			// 予期せぬ例外をキャッチした場合
			handleUnexpectedException(e);
			return false;
		}
		
		return true;
	}

	/**
	 * Push送信によって、インテントを送信します。
	 */
	public boolean pushToSendIntent(Intent intent) {

		if( !checkFelica() ) {
			printErrorLog("Felica#push() (send Intent) failed.");
			return false;
		}

		try {
			// Androidインテント実行パラメータの生成
			PushIntentSegment pushSegment = new PushIntentSegment(intent);

			// Push送信
			felica.push(pushSegment);

			printDebugLog("Felica#push() (send Intent) succeeded!");
		} catch (IllegalArgumentException e) {
			// 不正な引数が指定された場合
			printDebugLog(e.getMessage());
			return false;
		} catch (FelicaException e) {
			// FelicaExceptionをキャッチした場合
			handleFelicaException(e);
			return false;
		} catch (Exception e) {
			// 予期せぬ例外をキャッチした場合
			handleUnexpectedException(e);
			return false;
		}
		
		return true;
	}

	/*
	 * Android依存コード(ここまで)
	 */

	/*
	 * オフライン処理のサンプルコード
	 */

	/**
	 * RFSの状態を取得します。
	 */
	public boolean getRFSState() {

		// 状態チェック
		if( !checkFelica() ){
			printErrorLog("Felica#getRFSState() failed.");
			return false;
		}

		try {
			// 搬送波の受信状況の取得
			boolean state = felica.getRFSState();

			printDebugLog("Felica#getRFSState() result:" + state);
		} catch (FelicaException e) {
			// FelicaExceptionをキャッチした場合
			handleFelicaException(e);
			return false;
		} catch (Exception e) {
			// 予期せぬ例外をキャッチした場合
			handleUnexpectedException(e);
			return false;
		}
		
		return true;
	}

	/*
	 * Felica#activateFelica()}の処理結果通知リスナの実装
	 */

	@Override
	public void errorOccurred(int id, String msg, AppInfo otherAppInfo) {

		String result = "Felica#activateFelica() failed\nError:";

		switch (id) {
		case FelicaEventListener.TYPE_USED_BY_OTHER_APP:
			// 他アプリケーションによってFeliCaチップが使用中の場合
			result += "FeliCa Chip is used by other application(PID:" + otherAppInfo.getPid() + ")";
			break;
		case FelicaEventListener.TYPE_NOT_FOUND_ERROR:
			// 利用可能な許可証がみつからなかった場合
			result += "valid permits not found";
			break;
		case FelicaEventListener.TYPE_HTTP_ERROR:
			// 許可証検証中にHTTPエラーが発生した場合
			result += "HTTP error";
			break;
		case FelicaEventListener.TYPE_MFC_VERSION_ERROR:
			// MFCのバージョンアップが必要な場合
			result += "MFC version is too old";
			break;
		case FelicaEventListener.TYPE_UTILITY_VERSION_ERROR:
			// MFCユーティリティのバージョンアップが必要な場合
			result += "MFC utility version is too old";
			break;
		case FelicaEventListener.TYPE_UNKNOWN_ERROR:
			// その他のエラー
			result += "unknown error";
			break;
		default:
			// MFC仕様上、想定外のパス
			result += "nexpected error";
			break;
		}
		if (msg != null) {
			result += "\nerror detail:" + msg;
		}
		printErrorLog(result);
		if (callback != null) {
			callback.failActivateFelica(id, msg, otherAppInfo);
		}
	}

	@Override
	public void finished() {
		printDebugLog("Felica#activateFelica() succeeded!");
		if (callback != null) {
			callback.successActivateFelica();
		}
	}

	/*
	 * 以降はprivateメソッド
	 */

	/**
	 * Felicaが設定されていることをチェックします
	 */
	private boolean checkFelica(){
		return felica != null;
	}

	/**
	 * FelicaExceptionの種別を文字列に変換するためのマップ。
	 */
	private static final Map<Integer, String> FELICA_EXCEPTION_ID_CONVERSION_MAP = new WeakHashMap<Integer, String>() {
		{
			put(FelicaException.ID_UNKNOWN_ERROR, "ID_UNKNOWN_ERROR");
			put(FelicaException.ID_ILLEGAL_STATE_ERROR, "ID_ILLEGAL_STATE_ERROR");
			put(FelicaException.ID_IO_ERROR, "ID_IO_ERROR");
			put(FelicaException.ID_GET_KEY_VERSION_ERROR, "ID_GET_KEY_VERSION_ERROR");
			put(FelicaException.ID_READ_ERROR, "ID_READ_ERROR");
			put(FelicaException.ID_WRITE_ERROR, "ID_WRITE_ERROR");
			put(FelicaException.ID_SET_NODECODESIZE_ERROR, "ID_SET_NODECODESIZE_ERROR");
			put(FelicaException.ID_OPEN_ERROR, "ID_OPEN_ERROR");
			put(FelicaException.ID_GET_NODE_INFORMATION_ERROR, "ID_GET_NODE_INFORMATION_ERROR");
			put(FelicaException.ID_GET_PRIVACY_NODE_INFORMATION_ERROR, "ID_GET_PRIVACY_NODE_INFORMATION_ERROR");
			put(FelicaException.ID_SET_PRIVACY_ERROR, "ID_SET_PRIVACY_ERROR");
			put(FelicaException.ID_PERMISSION_ERROR, "ID_PERMISSION_ERROR");
			put(FelicaException.ID_GET_BLOCK_COUNT_INFORMATION_ERROR, "ID_GET_BLOCK_COUNT_INFORMATION_ERROR");
		}
	};

	/**
	 * FelicaExceptionのタイプを文字列に変換するためのマップ。
	 */
	private static final Map<Integer, String> FELICA_EXCEPTION_TYPE_CONVERSION_MAP = new WeakHashMap<Integer, String>() {
		{
			put(FelicaException.TYPE_NOT_OPENED, "TYPE_NOT_OPENED");
			put(FelicaException.TYPE_CURRENTLY_ONLINE, "TYPE_CURRENTLY_ONLINE");
			put(FelicaException.TYPE_NOT_SELECTED, "TYPE_NOT_SELECTED");
			put(FelicaException.TYPE_NOT_ACTIVATED, "TYPE_NOT_ACTIVATED");
			put(FelicaException.TYPE_INVALID_RESPONSE, "TYPE_INVALID_RESPONSE");
			put(FelicaException.TYPE_TIMEOUT_OCCURRED, "TYPE_TIMEOUT_OCCURRED");
			put(FelicaException.TYPE_OPEN_FAILED, "TYPE_OPEN_FAILED");
			put(FelicaException.TYPE_SELECT_FAILED, "TYPE_SELECT_FAILED");
			put(FelicaException.TYPE_GET_KEY_VERSION_FAILED, "TYPE_GET_KEY_VERSION_FAILED");
			put(FelicaException.TYPE_SERVICE_NOT_FOUND, "TYPE_SERVICE_NOT_FOUND");
			put(FelicaException.TYPE_BLOCK_NOT_FOUND, "TYPE_BLOCK_NOT_FOUND");
			put(FelicaException.TYPE_PIN_NOT_CHECKED, "TYPE_PIN_NOT_CHECKED");
			put(FelicaException.TYPE_READ_FAILED, "TYPE_READ_FAILED");
			put(FelicaException.TYPE_PURSE_FAILED, "TYPE_PURSE_FAILED");
			put(FelicaException.TYPE_CASH_BACK_FAILED, "TYPE_CASH_BACK_FAILED");
			put(FelicaException.TYPE_INVALID_PIN, "TYPE_INVALID_PIN");
			put(FelicaException.TYPE_CHECK_PIN_LIMIT, "TYPE_CHECK_PIN_LIMIT");
			put(FelicaException.TYPE_CHECK_PIN_OVERRUN, "TYPE_CHECK_PIN_OVERRUN");
			put(FelicaException.TYPE_WRITE_FAILED, "TYPE_WRITE_FAILED");
			put(FelicaException.TYPE_ENABLE_PIN_FAILED, "TYPE_ENABLE_PIN_FAILED");
			put(FelicaException.TYPE_FELICA_NOT_SET, "TYPE_FELICA_NOT_SET");
			put(FelicaException.TYPE_DEVICELIST_NOT_SET, "TYPE_DEVICELIST_NOT_SET");
			put(FelicaException.TYPE_LISTENER_NOT_SET, "TYPE_LISTENER_NOT_SET");
			put(FelicaException.TYPE_COMMUNICATION_START_FAILED, "TYPE_COMMUNICATION_START_FAILED");
			put(FelicaException.TYPE_SET_NODECODESIZE_FAILED, "TYPE_SET_NODECODESIZE_FAILED");
			put(FelicaException.TYPE_GET_CONTAINER_ISSUE_INFORMATION_FAILED, "TYPE_GET_CONTAINER_ISSUE_INFORMATION_FAILED");
			put(FelicaException.TYPE_NOT_IC_CHIP_FORMATTING, "TYPE_NOT_IC_CHIP_FORMATTING");
			put(FelicaException.TYPE_ILLEGAL_NODECODE, "TYPE_ILLEGAL_NODECODE");
			put(FelicaException.TYPE_GET_NODE_INFORMATION_FAILED, "TYPE_GET_NODE_INFORMATION_FAILED");
			put(FelicaException.TYPE_GET_PRIVACY_NODE_INFORMATION_FAILED, "TYPE_GET_PRIVACY_NODE_INFORMATION_FAILED");
			put(FelicaException.TYPE_SET_PRIVACY_FAILED, "TYPE_SET_PRIVACY_FAILED");
			put(FelicaException.TYPE_NOT_CLOSED, "TYPE_NOT_CLOSED");
			put(FelicaException.TYPE_ILLEGAL_METHOD_CALL, "TYPE_ILLEGAL_METHOD_CALL");
			put(FelicaException.TYPE_PUSH_FAILED, "TYPE_PUSH_FAILED");
			put(FelicaException.TYPE_ALREADY_ACTIVATED, "TYPE_ALREADY_ACTIVATED");
			put(FelicaException.TYPE_GET_BLOCK_COUNT_INFORMATION_FAILED, "TYPE_GET_BLOCK_COUNT_INFORMATION_FAILED");
			put(FelicaException.TYPE_RESET_FAILED, "TYPE_RESET_FAILED");
			put(FelicaException.TYPE_GET_SYSTEM_CODE_LIST_FAILED, "TYPE_GET_SYSTEM_CODE_LIST_FAILED");
			put(FelicaException.TYPE_GET_CONTAINER_ID_FAILED, "TYPE_GET_CONTAINER_ID_FAILED");
			put(FelicaException.TYPE_REMOTE_ACCESS_FAILED, "TYPE_REMOTE_ACCESS_FAILED");
			put(FelicaException.TYPE_CURRENTLY_ACTIVATING, "TYPE_CURRENTLY_ACTIVATING");
			put(FelicaException.TYPE_ILLEGAL_SYSTEMCODE, "TYPE_ILLEGAL_SYSTEMCODE");
			put(FelicaException.TYPE_GET_RFS_STATE_FAILED, "TYPE_GET_RFS_STATE_FAILED");
			put(FelicaException.TYPE_INVALID_SELECTED_INTERFACE, "TYPE_INVALID_SELECTED_INTERFACE");
			put(FelicaException.TYPE_FELICA_NOT_AVAILABLE, "TYPE_FELICA_NOT_AVAILABLE");
		}
	};

	/**
	 * FelicaExceptionの内容に応じて、エラー処理を実施します。 処理の内容は以下の通り。
	 * ・ID_UNKNOWN_ERRORが発生した場合に、FeliCaチップのクローズ、およびFeliCaチップの利用終了処理を実施
	 * ・(ID_OPEN_ERROR, TYPE_NOT_IC_CHIP_FORMATTING)が発生した場合に、FeliCaチップの利用終了処理を実施
	 * ・エラー内容を画面に表示
	 * 
	 * @param e
	 *            処理対象のFelicaException
	 */
	private void handleFelicaException(FelicaException e) {

		String errMsg;
		String iDString = FELICA_EXCEPTION_ID_CONVERSION_MAP.get(e.getID());
		String typeString = FELICA_EXCEPTION_TYPE_CONVERSION_MAP.get(e.getType());
		String additionalMsg = null;

		switch (e.getID()) {
		case FelicaException.ID_UNKNOWN_ERROR:
			// 未知のエラーが発生
			// 復帰不能なのでFelica#close()、#inactivateFelica()を実行
			try {
				felica.close();
				felica.inactivateFelica();
			} catch (FelicaException e1) {
				// 強制終了処理に失敗した場合、キャッチした例外を無視
			}
			break;
		case FelicaException.ID_OPEN_ERROR:
			if (e.getType() == FelicaException.TYPE_NOT_IC_CHIP_FORMATTING) {
				// Felica#inactivateFelica()を実行し、FeliCaチップの利用終了処理を実施
				try {
					felica.inactivateFelica();
				} catch (FelicaException e1) {
					// 利用終了処理に失敗した場合、キャッチした例外を無視
				}
			}
			break;
		default:
			break;
		}

		// エラー内容をViewに表示

		// ベースメッセージ生成
		errMsg = "caught FelicaException\n(ID, TYPE)=(" + iDString + ", " + typeString + ")";

		// 追加メッセージ作成
		switch (e.getID()) {
		case FelicaException.ID_UNKNOWN_ERROR:
			// 復帰困難なエラーが発生した旨を表示
			additionalMsg = "(Non-recoverable error)";
			break;
		case FelicaException.ID_READ_ERROR:
		case FelicaException.ID_WRITE_ERROR:
		case FelicaException.ID_GET_NODE_INFORMATION_ERROR:
		case FelicaException.ID_GET_PRIVACY_NODE_INFORMATION_ERROR:
		case FelicaException.ID_GET_BLOCK_COUNT_INFORMATION_ERROR:
		case FelicaException.ID_SET_PRIVACY_ERROR:
			// ステータスフラグ取得
			additionalMsg = "Status Flag1:" + e.getStatusFlag1() + ", StatusFlag2:" + e.getStatusFlag2();
			break;
		default:
			break;
		}

		if (additionalMsg != null) {
			errMsg += "\n";
			errMsg += additionalMsg;
		}
		printErrorLog(errMsg);
	}

	/**
	 * 予期しないエラーへの処理を実施します(予期しないエラーか否かは呼出元で判定済)。 処理の内容は以下の通り。
	 * ・FeliCaチップのクローズ、およびFeliCaチップの利用終了処理を実施 ・エラー内容を画面に表示
	 * 
	 * @param e
	 *            処理対象のException
	 */
	private void handleUnexpectedException(Exception e) {

		// 復帰不能なのでFelica#close()、#inactivateFelica()を実行
		try {
			felica.close();
			felica.inactivateFelica();
		} catch (FelicaException e1) {
			// 強制終了処理に失敗した場合、キャッチした例外を無視
		}
		printErrorLog(e.getMessage());
	}

	/**
	 * Log 出力のラッパ
	 * 
	 * @param content
	 *            表示内容
	 */
	private void printDebugLog(String content) {
		Log.d(TAG, content);
	}

	private void printErrorLog(String content) {
		Log.e(TAG, content);
	}

}
