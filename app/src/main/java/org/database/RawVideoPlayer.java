package org.database;

import android.net.Uri;
import android.os.Bundle;
import android.widget.MediaController;
import android.widget.VideoView;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import org.universal.database.R;

public class RawVideoPlayer extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.system_guide_video);


        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            //actionBar.setDisplayHomeAsUpEnabled(true);

            actionBar.setTitle(getString(R.string.app_guide));
        }


        VideoView videoView = findViewById(R.id.video);
        videoView.setMediaController(new MediaController(getApplicationContext()));

        String topic = getIntent().getStringExtra("topic");
        if (topic == null) topic = "";

        // load from res/raw
        int topic_madia = 0; //R.raw.guide;

        videoView.setVideoURI(Uri.parse("android.resource://" + getPackageName() + "/" + topic_madia));
        videoView.start();
    }
}
