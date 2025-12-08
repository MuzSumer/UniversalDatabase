package universal.database.app;

import android.net.Uri;
import android.os.Bundle;
import android.widget.MediaController;
import android.widget.VideoView;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import universal.database.R;

public class AppGuideWithVideo extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.system_guide_video);


        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            //actionBar.setDisplayHomeAsUpEnabled(true);

            actionBar.setTitle(getString(R.string.app_guide));
        }


        VideoView vv = findViewById(R.id.video);

        vv.setMediaController(new MediaController(AppGuideWithVideo.this));
        vv.setVideoURI(Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.guide));

        vv.start();
    }
}
