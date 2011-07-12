package jp.colopl.api.docomo;

import java.io.IOException;
import java.io.InputStream;
import java.util.Date;

import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

import android.sax.Element;
import android.sax.EndTextElementListener;
import android.sax.RootElement;
import android.sax.StartElementListener;
import android.util.Log;
import android.util.Xml;

public class DoCoMoLocationInfoHandler extends DefaultHandler {
	private static String TAG = "LocationInfoHandler";
	
	private DoCoMoLocationInfo result = null;
	private ResultInfo resultInfo = null;
	private Feature feature = null;

	public DoCoMoLocationInfo parse(InputStream is) {
		
	    RootElement root = new RootElement("DDF");
	    Element resultInfoEl = root.getChild("ResultInfo");
	    Element totalCountEl = resultInfoEl.getChild("TotalCount");
	    Element resultCodeEl = resultInfoEl.getChild("ResultCode");
	    Element errorEl = resultInfoEl.getChild("Error");
	    Element messageEl = errorEl.getChild("Message");

	    Element featureEl = root.getChild("Feature");
	    Element geometryEl = featureEl.getChild("Geometry");
	    Element latEl = geometryEl.getChild("Lat");
	    Element lonEl = geometryEl.getChild("Lon");
	    Element timeEl = geometryEl.getChild("Time");
	    Element optionPropertyEl = featureEl.getChild("OptionProperty");
	    Element areaCodeEl = optionPropertyEl.getChild("AreaCode");
	    Element areaNameEl = optionPropertyEl.getChild("AreaName");
	    Element adrEl = optionPropertyEl.getChild("Adr");
	    Element adrCodeEl = optionPropertyEl.getChild("AdrCode");
	    Element postCodeEl = optionPropertyEl.getChild("PostCode");

	    root.setStartElementListener(new StartElementListener(){
			@Override
			public void start(Attributes attributes) {
				result = new DoCoMoLocationInfo();
			}	    	
	    });
	    resultInfoEl.setStartElementListener(new StartElementListener(){
			@Override
			public void start(Attributes attributes) {
				resultInfo = result.getResultInfo();
			}
	    });
	    totalCountEl.setEndTextElementListener(new EndTextElementListener(){
			@Override
			public void end(String body) {
				resultInfo.setTotalCount( Integer.parseInt(body) );				
			}
	    });
	    resultCodeEl.setEndTextElementListener(new EndTextElementListener(){
			@Override
			public void end(String body) {
				resultInfo.setResultCode( Integer.parseInt(body) );				
			}
	    });
	    messageEl.setEndTextElementListener(new EndTextElementListener(){
			@Override
			public void end(String body) {
				resultInfo.setErrorMessage( body );				
			}
	    });
	    featureEl.setStartElementListener(new StartElementListener(){
			@Override
			public void start(Attributes attributes) {
				feature = new Feature();
				result.getFeatureList().add(feature);
			}
	    });
	    latEl.setEndTextElementListener(new EndTextElementListener(){
			@Override
			public void end(String body) {
				int sign = 1;
				if( body.charAt(0) == 'S' ){
					sign = -1;
				}
				String latAbs = body.substring(1);
				double lat = sign * Double.parseDouble(latAbs);
				feature.setLatitude(lat);
			}
	    });
	    lonEl.setEndTextElementListener(new EndTextElementListener(){
			@Override
			public void end(String body) {
				int sign = 1;
				if( body.charAt(0) == 'W' ){
					sign = -1;
				}
				String lonAbs = body.substring(1);
				double lon = sign * Double.parseDouble(lonAbs);
				feature.setLongitude(lon);
			}
	    });
	    timeEl.setEndTextElementListener(new EndTextElementListener(){
			@Override
			public void end(String body) {
				long time = 0;
				try{
					int year = Integer.parseInt(body.substring(0, 4));
					int month = Integer.parseInt(body.substring(5, 7));
					int day = Integer.parseInt(body.substring(8, 10));
					int hour = Integer.parseInt(body.substring(11, 13));
					int min = Integer.parseInt(body.substring(14, 16));
					int sec = Integer.parseInt(body.substring(17, 19));
					Date date = new Date(year-1900, month-1, day, hour, min, sec);
					time = date.getTime();
				} catch (NumberFormatException e){
					throw e;
				}
				feature.setTime(time);
				feature.setTimeStr(body);
			}
	    });
	    areaCodeEl.setEndTextElementListener(new EndTextElementListener(){
			@Override
			public void end(String body) {
				feature.setAreaCode( body );				
			}
	    });
	    areaNameEl.setEndTextElementListener(new EndTextElementListener(){
			@Override
			public void end(String body) {
				feature.setAreaName( body );				
			}
	    });
	    adrEl.setEndTextElementListener(new EndTextElementListener(){
			@Override
			public void end(String body) {
				feature.setAddress( body );				
			}
	    });
	    adrCodeEl.setEndTextElementListener(new EndTextElementListener(){
			@Override
			public void end(String body) {
				feature.setAdrCode( body );				
			}
	    });
	    postCodeEl.setEndTextElementListener(new EndTextElementListener(){
			@Override
			public void end(String body) {
				feature.setPostCode( body );				
			}
	    });
	    
        // here we actually parse the InputStream and return the resulting
        // Channel object.
        try {
            Xml.parse(is, Xml.Encoding.UTF_8, root.getContentHandler());
            return result;
        } catch (SAXException e) {
        	Log.d(TAG, e.toString() );
        } catch (NumberFormatException e) { // ここに来る時は恐らく timeEl のハンドラが日付文字列のパースで例外を吐いたとき
        	Log.d(TAG, e.toString() );
        } catch (IOException e) {
        	Log.d(TAG, e.toString() );
        } catch (AssertionError e){  // Xml.parse の内部で IOException が発生すると ここに来る
        	Log.d(TAG, e.toString() );
        } catch (Exception e ) {
        	Log.d(TAG, e.toString() );
        }
        return null;
        
	}
	
}
