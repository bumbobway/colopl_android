package jp.colopl.view;

import java.util.List;

import com.github.droidfu.imageloader.ImageLoader;

import jp.colopl.ColoplApp;
import jp.colopl.R;
import jp.colopl.StartActivity;
import jp.colopl.util.StringUtil;
import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewGroup.LayoutParams;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;

public class AppPicker extends FrameLayout implements HorizontalScrollViewListener {

	private ImageView backArrow;
	private ImageView forwardArrow;
	private ObservableHorizontalScrollView scrollView;
	private int appCount = 0;
	
	public AppPicker(Context context, AttributeSet attrs) {
		super(context, attrs);
	}
	
	protected void onFinishInflate(){
		backArrow = (ImageView) findViewById(R.id.app_back);
		forwardArrow = (ImageView) findViewById(R.id.app_fwd);
		scrollView = (ObservableHorizontalScrollView) findViewById(R.id.app_picker_hscroll);
		scrollView.setHorizontalScrollViewListener(this);
	}

	private void setArrowView(int x) {
        if( backArrow != null ){
        	backArrow.setVisibility( scrollView.isLeftEnd() ? View.INVISIBLE : View.VISIBLE );
        }
        if( forwardArrow != null ){
        	forwardArrow.setVisibility( (scrollView.isRightEnd(x - getPaddingRight())
        									|| appCount <= ObservableHorizontalScrollView.MAX_SHOW)
        										? View.INVISIBLE
        										: View.VISIBLE );
        }
	}

	@Override
	public void onScrollChanged(ObservableHorizontalScrollView scrollView, int x, int y, int oldx, int oldy, boolean scrolledToEnd) {
		setArrowView(x);
	}

	@Override
	public void onSizeChanged(ObservableHorizontalScrollView scrollView, int w, int h, int oldw, int oldh) {
    	setArrowView(scrollView.getScrollX());
	}

	public void populateApps(Activity activity, LinearLayout root, View.OnClickListener listener, List<ColoplApp> apps, String nowUrl) {
		
		int displayWidth = root.getWidth() - scrollView.getPaddingLeft() - scrollView.getPaddingRight();
		LinearLayout appPickerContainer = scrollView.getAppPickerContainer();
		int width = displayWidth / ObservableHorizontalScrollView.MAX_SHOW;
		
		int nowAppCount = 0;
		for (int i = 0; i < apps.size(); i++) {
			ColoplApp app = apps.get(i);

			String appName = app.getName();
			String appIconUrl = app.getIconUrl();
			String appTargetUrl = app.getUrl();
			
			int appId = FooterButtonContainer.NO_APP_ICON;
			try{
				appId = Integer.valueOf(app.getId());
			} catch (NumberFormatException e) {
			}

			// special case: if image times out, then remove the button and start again
			FooterButtonContainer button = scrollView.getFooterButtonContainer(i);
			Bitmap bmp = ImageLoader.getImageCache().getBitmap(appIconUrl);
			if (button != null && bmp == null) {
				appPickerContainer.removeView(button);
				button = null;
			}
				
			if (button == null) {
				button = new FooterButtonContainer(activity, appName, appIconUrl, appTargetUrl, appId);
				button.setClickable(true);
				FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(width, LayoutParams.FILL_PARENT);
				button.setLayoutParams(lp);
				button.setVisibility(View.VISIBLE);
				button.setOnFooterButtonClickListener(listener);
				activity.registerForContextMenu(button);
				button.setOnFooterButtonLongClickListener(new View.OnLongClickListener() {
					@Override
					public boolean onLongClick(View v) {
						// FooterButtonContainer の長押し(=context menu)を動作させるために、
						// 子ビューであるところの FooterButton の long click をスルーさせる必要がある
						return false;
					}
				});
				appPickerContainer.addView(button, i);
			} else {					
				button = scrollView.getFooterButtonContainer(i);
				button.updateButton(appName, appIconUrl, appTargetUrl, appId);
				ViewGroup.LayoutParams params = button.getLayoutParams();
				params.height = LayoutParams.FILL_PARENT;
				params.width = width;
				button.setLayoutParams(params);
				button.setVisibility(View.VISIBLE);
			}

			if (button != null && StringUtil.isSameHost(appTargetUrl, nowUrl)) {
				button.setActiveAppIndicatorEnabled(true);
				nowAppCount = i;
			} else {
				button.setActiveAppIndicatorEnabled(false);
			}

		}

		// Hide remaining app buttons
		for (int i = apps.size(); i < appPickerContainer.getChildCount(); ++i) {
			FooterButtonContainer button = scrollView.getFooterButtonContainer(i);
			if (button != null) {
				ViewGroup.LayoutParams params = button.getLayoutParams();
				params.height = 0;
				params.width = 0;
				button.setLayoutParams(params);
				button.setVisibility(View.GONE);
			}
		}
		
		// Scroll To the icon of game playing now
		if( nowAppCount != 0 ){
			scrollView.setScroll(nowAppCount, apps.size());
		}
		
		appCount = apps.size();
		setArrowView(scrollView.getScrollX());

	}

}
