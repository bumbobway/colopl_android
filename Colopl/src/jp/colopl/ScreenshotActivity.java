package jp.colopl;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.FileInputStream;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.widget.ImageView;

public class ScreenshotActivity extends ColoplActivity {

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		// TODO Auto-generated method stub
		super.onCreate(savedInstanceState);
		
		setContentView(R.layout.screenshot);
		
		ImageView viewBitmap = (ImageView)findViewById(R.id.screenshot);
		
		try {
			FileInputStream fis = openFileInput("screenshot.jpg");
			ByteArrayOutputStream bufStream = new ByteArrayOutputStream();
			DataOutputStream outWriter = new DataOutputStream(bufStream);
	
			int ch;
			while((ch = fis.read()) != -1)
			    outWriter.write(ch);
	
			outWriter.close();
			byte[] data = bufStream.toByteArray();
			bufStream.close();
			fis.close();
	
			Bitmap imageBitmap = BitmapFactory.decodeByteArray(data, 0, data.length);
			viewBitmap.setImageBitmap(imageBitmap);
		} catch(Exception e) {
			
		}
		
	}
	
}
