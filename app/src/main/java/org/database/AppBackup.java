package org.database;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import org.universal.model.data.AndroidXMLConnector;
import org.universal.model.impl.DiagramExpose;
import org.universal.model.impl.DiagramStore;
import org.universal.model.meta.UniversalDiagram;
import org.universal.model.meta.UniversalStore;

import org.universal.database.R;

public class AppBackup extends AppCompatActivity {

    String namespace = "pool.xml";

    UniversalDiagram expo;
    public UniversalDiagram expo() { return expo; }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.system_backup);


        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            //actionBar.setDisplayHomeAsUpEnabled(true);

            actionBar.setTitle(getString(R.string.app_backup));
        }





        TextView edit_url = findViewById(R.id.edit_url);
        String url = edit_url.getText().toString();

        TextView edit_pool = findViewById(R.id.edit_pool);
        namespace = edit_pool.getText().toString();

        createStore();

        Button load = findViewById(R.id.action_load);
        load.setOnClickListener(v -> {


            expo().getStore().loadModel(expo());


            expo().getStore().saveModel(expo());

        });


    }


    private void createStore() {
        expo = new DiagramExpose(getApplicationContext(), "*", null, null);

        UniversalStore store = new DiagramStore(new AndroidXMLConnector("*"), expo(), namespace);
        expo().createStore(store, namespace, "");
    }

}
