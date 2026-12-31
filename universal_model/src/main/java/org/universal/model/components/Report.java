package org.universal.model.components;

import android.content.Context;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.ParcelFileDescriptor;
import android.print.PageRange;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintJob;
import android.print.PrintManager;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.webkit.WebView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.MenuCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.universal.UniversalDiagramUtil;
import org.universal.model.R;
import org.universal.model.data.AndroidXMLConnector;
import org.universal.model.dialog.Voice;
import org.universal.model.impl.DiagramExpose;
import org.universal.model.impl.DiagramStore;
import org.universal.model.meta.UniversalDiagram;
import org.universal.model.meta.UniversalModel;
import org.universal.model.meta.UniversalStore;

public class Report extends AppCompatActivity {
    private final String TAG ="Report";


    String name;
    String title;

    String folder;
    String namespace;

    String version = "*";
    UniversalDiagram diagram;
    public UniversalDiagram diagram() { return diagram; }
    WebView web;

    boolean directPrint = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        View view = getLayoutInflater().inflate(R.layout.um_activity_browser, null);
        setContentView(view);

        ViewCompat.setOnApplyWindowInsetsListener(view, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        web = findViewById(R.id.web_view);
        if (web != null) {
            web.getSettings().setAllowFileAccess(true);
        }

        folder = getIntent().getStringExtra("folder");
        namespace = getIntent().getStringExtra("namespace");
        version = getIntent().getStringExtra("version");
        name = getIntent().getStringExtra("name");
        title = getIntent().getStringExtra("title");

        if (folder == null) folder = "";
        if (namespace == null) namespace = "index.xml";
        if (version == null) version = "*";

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(false);
            actionBar.setTitle(title != null && !title.isEmpty() ? title : getString(R.string.report_action_launch));
            
            String f = folder;
            if (f.isEmpty()) f="app";
            
            actionBar.setSubtitle(f + "/" + namespace + ":" + version);
        }

        try {
            diagram = new DiagramExpose(getApplicationContext(), null);

            UniversalStore store = new DiagramStore(diagram,
                    new AndroidXMLConnector(version), folder, namespace);
            diagram.from(store);

            // >>> expose model
            createBrowser();

            if (directPrint) createPrintJob();

        } catch (Exception e) {
            Log.i(TAG, "Report Error. parms: " + folder + "/" + namespace, e);
            Toast.makeText(getApplicationContext(), "Report error. parms: " + folder + ", " + namespace, Toast.LENGTH_LONG).show();
        }

        


    }




    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.um_menu_report, menu);

        MenuCompat.setGroupDividerEnabled(menu, true);

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();


        // show settings
        if (id == R.id.menu_action_report_print) {

            createPrintJob();

            return true;
        }


        // voice on/off
        if (id == R.id.menu_action_voice_switch) {
            Voice.toggleAloud(getApplicationContext());
        }

        return super.onOptionsItemSelected(item);
    }//menu




    public String createHeader() {

        /*
        SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(getApplicationContext());

        // medical records
        String firstname = preferences.getString("FirstName", "FirstName");
        String lastname = preferences.getString("LastName", "LastName");
        String birthdate = preferences.getString("BirthDate", "BirthDate");
         */


        // >>> header
        String html = "<head><center>" + name + "</center></head><body>";

        // >>> subject
        html += "<br>";
        html += "<H0 style='color:darkblue'; 'ul'><center><u>" + title + "</u></center></H0>";
        html += "<br>";


        html += "<table width='100%' border='0'>";



        // *** name, birth ***
        /*
        html += "<tr>";
        html += "<th colspan='1' style='text-align:left;font-size:13'>" + firstname + " " + lastname + "</th>";
        //html += "<th colspan='2' style='text-align:right;font-size:13'>" + birthdate + "</th>";
        html += "</tr>";
         */

        return html;
    }



    /* --------------------------------ExpoDrive-------------------------------- */



    private void createBrowser() {
        String base = "file://" + getFilesDir().getAbsolutePath() + "/";


        String html = ltrPage();


        web.loadDataWithBaseURL(base, html, "text/html", "UTF-8", null);

        if (directPrint) createPrintJob();
    }


    public String collectModels(String html) {

        int size = diagram().getStore().size();

        for (UniversalModel model : diagram.getStore().getModels()) {

            boolean qualified = true;

            if (qualified) html = append(html, ltrModel(model));


        }//next model

        return html;
    }

    private String ltrPage() {

        // >>> header
        String html = createHeader();


        html = collectModels(html);


        // >>> end
        html += "</table></body>";


        return html;
    }

    public String ltrModel(UniversalModel model) {
        String html = "";

        {// outline table
            html += "<table width='100%' border='1'><tr><td>";


            {// inner table
                html += "<table width='100%' border='0' valign='top'><tr>";


                // *** image ***
                html += "<th rowspan='2' width='20%'>";
                //html += "<img src='./" + folder + "/" + model.getSymbol() + "'" + " width='" + width + "'>";
                String img = model.getSymbol();


                final String isize = "120";
                // symbol or asset
                if (img.isEmpty()) {
                    html += "<img src='./" + folder + "/" + model.getId() + ".png'" + " width='" + isize + "'>";

                } else {
                    //while (img.length() < 3) img = "0" + img;

                    html += "<img src='" + UniversalDiagramUtil.getSymbolPath() + img + ".png' width='" + isize + "px'>";
                }

                html += "</th>";
                /*

                 */



                {// text table
                    html += "<th style='padding:2px' valign='top'>";
                    html += "<table width='100%' border='0'>";


                    // *** title, date ***

                    html += "<tr>";
                    html += "<th style='text-align:left'>" + model.getTitle() + "</th>";
                    html += "<th style='text-align:right;font-size:9'>" + model.getDate() + "</th>";
                    html += "</tr>";




                    // *** type ***


                    //html += "<tr>";
                    //html += "<th colspan='2' style='text-align:right;font-size:9'>" + model.getSubject() + "</th>";
                    //html += "</tr>";

                    // *** state ***

                    //html += "<tr>";
                    //html += "<th colspan='2' style='text-align:right;font-size:9'>" + model.getState() + "</th>";
                    //html += "</tr>";




                    // *** title ***

                    //html += "<tr>";
                    //html += "<th colspan='2' style='text-align:left;font-size:17;color:darkgreen'><br>" + model.getTitle() + "</th>";
                    //html += "</tr>";

                    // *** subject ***
                    html += "<tr>";
                    html += "<th colspan='2' style='text-align:left;font-size:19'><br>" + model.getSubject() + "</th>";
                    html += "</tr>";




                    // *** content ***
                    html += "<tr>";
                    html += "<th colspan='2' style='text-align:left'><br><br>" + model.getContent() + "</th>";
                    html += "</tr>";

                    // *** specs ***
                    html += "<tr>";
                    html += "<th colspan='2' style='text-align:left'>" + model.getSpecs() + "</th>";
                    html += "</tr>";

                    // *** tags ***
                    html += "<tr>";
                    html += "<th colspan='2' style='text-align:left;color:darkblue'>" + model.getTags() + "</th>";
                    html += "</tr>";


                    html += "</table>";
                }//text table



                // *** bottom ***

                html += "<tr>";
                html += "<th style='text-align:right;vertical-align:bottom'>" + model.getTags() + "</th>";
                html += "</tr>";

                html += "</table>";
            }// inner table


            html += "</td></tr></table>";
        }// outline table



        return html;
    }












    public String append(String source, String text) {

        return source.concat(text);
    }













    private void createPrintJob() {

        // Get a PrintManager instance
        PrintManager printManager = (PrintManager) this.getSystemService(Context.PRINT_SERVICE);


        String jobName = title;

        PrintDocumentAdapter printAdapter = web.createPrintDocumentAdapter(jobName);
        PrintJob printJob = printManager.print(jobName, printAdapter, new PrintAttributes.Builder().build());

        if (printJob.isBlocked() || printJob.isFailed()) {
            Toast.makeText(this, "printer error", Toast.LENGTH_SHORT).show();
        }
    }

    class ExposePrinter extends PrintDocumentAdapter {

        @Override
        public void onLayout(PrintAttributes oldAttributes,
                             PrintAttributes newAttributes,
                             CancellationSignal cancellationSignal,
                             LayoutResultCallback callback,
                             Bundle extras) {
        }

        @Override
        public void onWrite(PageRange[] pages,
                            ParcelFileDescriptor destination,
                            CancellationSignal cancellationSignal,
                            WriteResultCallback callback) {
        }

        @Override
        public void onFinish() {
            finish();
        }

    }

}
