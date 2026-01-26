package universal.database;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import universal.model.impl.UMDiagramExpose;
import universal.model.impl.UMDiagramStore;
import universal.model.meta.UMDiagram;
import universal.model.meta.UMStore;

public class AppBackup extends AppCompatActivity {

    String namespace = "pool.xml";

    UMDiagram expo;
    public UMDiagram expo() { return expo; }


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


            expo().getStore().loadRemoteModel(expo(), url);


            expo().getStore().saveLocalModel(expo(), expo().getFolder());

        });


    }


    private void createStore() {
        expo = new UMDiagramExpose(getApplicationContext(), null, null);

        UMStore store = new UMDiagramStore(expo(), namespace);
        expo().createStore(store, namespace, "");
    }

}
