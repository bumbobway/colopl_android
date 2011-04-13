package jp.colopl.overlay;

import java.util.ArrayList;
import java.util.List;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Point;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.util.Log;

import com.google.android.maps.GeoPoint;
import com.google.android.maps.ItemizedOverlay;
import com.google.android.maps.MapController;
import com.google.android.maps.MapView;
import com.google.android.maps.OverlayItem;
import com.google.android.maps.Projection;

public class PinItemizedOverlay extends ItemizedOverlay<OverlayItemWithAccuracy> {

	// 誤差半径の描画閾値(m)
	public static final int ACCURACY_THRESHOLD = 10;
	// ズームレベルの閾値
	private static final int ZOOMELEVEL_THRESHOLD = 18;
	// 誤差半径塗りつぶし円の透明度
	private static final int ACCURACY_BACKGROUND_TRANSPARENT = 36;
	private static final int NOT_GEOPOINT = -1;
	   
	private ArrayList<OverlayItemWithAccuracy> items = new ArrayList<OverlayItemWithAccuracy>();
	private boolean itemOne = true;
	private Paint mRadiusPen;
	private Paint mRadiusBackground;
	   
	public PinItemizedOverlay(Drawable defaultMarker) {
		super(boundCenterBottom(defaultMarker));

		// Accuracy Radius Pen
		mRadiusPen = new Paint();
		mRadiusPen.setStyle(Paint.Style.STROKE);
		mRadiusPen.setColor(Color.BLUE);
		mRadiusPen.setAntiAlias(true);
		mRadiusPen.setStrokeWidth(1);
		// Accuracy Radius Background Red Opaque
		mRadiusBackground = new Paint();
		mRadiusBackground.setStyle(Paint.Style.FILL);
		mRadiusBackground.setColor(Color.BLUE);
		mRadiusBackground.setAlpha(ACCURACY_BACKGROUND_TRANSPARENT);
		mRadiusBackground.setAntiAlias(true);
	      
	}
	
	@Override
	protected OverlayItemWithAccuracy createItem(int i) {
		return items.get(i);
	}

	@Override
	public int size() {
		return items.size();
	}
	
	public void setItemOne(boolean itemOne) {
		this.itemOne = itemOne;
	}
	
	public boolean isItemOne() {
		return itemOne;
	}
	
	public void add(GeoPoint point, String title, String snippet, int accuracyRadius) {
		if (getIndexGeoPoint(point) == NOT_GEOPOINT) {
			if (itemOne) {
				// オーバレイが常に１つならリストをクリア
				items.clear();
			}
			// 新規マーカー
			items.add(new OverlayItemWithAccuracy(point, title, snippet, accuracyRadius));
			populate();
		}
	}
	
	// 位置が一致するか (一致しない場合は NOT_GEOPOINTを返却)
	private int getIndexGeoPoint(GeoPoint newPoint) {
		int result = NOT_GEOPOINT;
		int size = items.size();
		for (int i = 0; i < size; i++) {
			OverlayItem item = items.get(i);
			GeoPoint point = item.getPoint();
			if (point.equals(newPoint)) {
				result = i;
				break;
			}
		}
		return result;
	}
	   
	@Override
	public void draw(Canvas canvas, MapView mapView, boolean shadow) {

		if( size() == 0 ){
			super.draw(canvas, mapView, shadow);
			return;
		}
		
		OverlayItemWithAccuracy item = createItem(0);
		
		// 精度の円を描画
		Point outCenter = new Point();
		float pxRadius = (float) getCenterPointAndPixelsRadius(mapView, item, outCenter);
		RectF oval = new RectF(
				outCenter.x - pxRadius,
				outCenter.y - pxRadius,
				outCenter.x + pxRadius,
				outCenter.y + pxRadius
		);
		canvas.drawOval(oval, mRadiusBackground);
		canvas.drawOval(oval, mRadiusPen);
        
		super.draw(canvas, mapView, shadow);

	}

	public double getCenterPointAndPixelsRadius(MapView mapView, OverlayItemWithAccuracy item, Point outCenter){
		int accuracyRadius = item.getAccuracyRadius();
		
		// 精度の円を描画
		GeoPoint geoPoint = item.getPoint();
		Projection projection = mapView.getProjection();
		projection.toPixels(geoPoint, outCenter);
		double latitude = geoPoint.getLatitudeE6() / 1E6;
		// メルカトル図法の補正：赤道上での経度方向の距離1kmの地図上の長さを 1 としたとき、緯度φでの経度方向の 1km の長さは 1/cosφ になる。
		//                  緯度方向の距離は別の補正計算になるが、ここでは無視する
		// ref: http://www004.upp.so-net.ne.jp/s_honma/figure/mercator.htm
		// 		http://www.anddev.org/viewtopic.php?p=16075
		double pxRadius = (mapView.getProjection().metersToEquatorPixels(accuracyRadius) * (1/ Math.cos(Math.toRadians(latitude))));
		return pxRadius;
	}
	
	// ピンの誤差の円全体が mapView に収まるようにズームレベルを調整する
	public void setSuitableZoomLevelForAccuracyRadius(MapView mapView){
		OverlayItemWithAccuracy item = createItem(0);
		Point outCenter = new Point();
		double pxRadius = getCenterPointAndPixelsRadius(mapView, item, outCenter);
		Projection projection = mapView.getProjection();
		GeoPoint northWestBound = projection.fromPixels( (int)(outCenter.x - pxRadius * 1.5), (int)(outCenter.y - pxRadius * 1.5) ); 
		GeoPoint southEastBound = projection.fromPixels( (int)(outCenter.x + pxRadius * 1.5), (int)(outCenter.y + pxRadius * 1.5) );
		MapController controller = mapView.getController();
		controller.zoomToSpan(
				Math.abs(northWestBound.getLatitudeE6() - southEastBound.getLatitudeE6()),
				Math.abs(northWestBound.getLongitudeE6() - southEastBound.getLongitudeE6())
		);
		if( mapView.getZoomLevel() > ZOOMELEVEL_THRESHOLD ){ // ズームしすぎると周囲が分からなくなるのでズームの上限を設定している
			controller.setZoom(ZOOMELEVEL_THRESHOLD);
        }
	}

}
