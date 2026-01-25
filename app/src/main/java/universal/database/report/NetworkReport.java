package universal.database.report;

import android.os.Bundle;


public class NetworkReport extends SoftwareReport {




    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        /*
        setContentView(R.layout.um_activity_browser);


        namespace = getIntent().getStringExtra("namespace");

        expo = new DiagramExpose(getApplicationContext(), null, null);

        Store store = new DiagramStore(expo, namespace);
        expo.createStore(store, namespace, "");


        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            //actionBar.setDisplayHomeAsUpEnabled(true);

            actionBar.setTitle(getString(R.string.action_report));
        }



        web = findViewById(R.id.web_view);
        web.getSettings().setAllowFileAccess(true);


        // >>> expose model
        createBrowser();
         */
    }




    /* --------------------------------ExpoDrive-------------------------------- */


    public String collectModels(String html) {

        html = super.collectModels(html);
        /*
        for (UniversalModel model : expo.getStore().getModels()) {

            boolean qualified = true;

            if (qualified) html = append(html, ltrModel(model));


        }//next model
         */


        return html;
    }
}
