package org.database;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import org.universal.model.data.DataExchange;
import org.universal.model.meta.ResponsiveModel;
import org.universal.model.meta.UniversalModel;

import org.universal.database.R;

public class AppBackup extends AppCompatActivity implements ResponsiveModel {

    DataExchange dataExchange;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.system_backup);

        dataExchange = new DataExchange(this);

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            //actionBar.setDisplayHomeAsUpEnabled(true);

            actionBar.setTitle(getString(R.string.app_backup));
        }





        Button save = findViewById(R.id.action_save);
        save.setOnClickListener(view -> {
            dataExchange.compressFolder("");
        });

        Button load = findViewById(R.id.action_load);
        load.setOnClickListener(v -> {

            openZipLauncher.launch(new String[]{"application/zip"});

        });


    }

    private final ActivityResultLauncher<String[]> openZipLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.OpenDocument(),
                    uri -> {
                        if (uri != null) {
                            // Unpack into the local "cart" folder
                            boolean success = dataExchange.unpackZip(uri, getFilesDir().getAbsolutePath());
                            if (success) {
                                Toast.makeText(getApplicationContext(), "Successfully imported data!", Toast.LENGTH_SHORT).show();


                            } else {
                                Toast.makeText(getApplicationContext(), "Import failed.", Toast.LENGTH_SHORT).show();
                            }
                        }
                    });




    @Override
    public void load(String folder) {
        openZipLauncher.launch(new String[]{"application/zip"});
    }

    @Override
    public void save(Intent intent) {
        startActivity(Intent.createChooser(intent, "Share Data Package"));
    }










    @Override
    public void submitModel(UniversalModel model) {

    }

    @Override
    public void submitNewModel(UniversalModel model) {

    }

    @Override
    public void customizeModelView(RecyclerView.ViewHolder mv, UniversalModel model) {

    }

    @Override
    public void restoreLastState() {

    }

    @Override
    public Activity getActivity() {
        return this;
    }

    @Override
    public void manage() {

    }


}
