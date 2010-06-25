package jp.colopl;

import org.json.JSONException;
import org.json.JSONObject;

// Util class
public class Util {

	/**
	 * Jsonのresultの値をboolで返す
	 * 
	 * @param json コンテンツ
	 * @return 結果
	 */
	public static boolean getResult(String json) {
		if (json != null) {
			try {
				JSONObject obj = new JSONObject(json);
				if (obj != null) {
					return obj.getString("result").equals("ok");
				}
			} catch(JSONException e) {
			}
		}
		return false;
	}

}
