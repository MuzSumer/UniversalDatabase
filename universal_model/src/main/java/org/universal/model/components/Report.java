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
import android.widget.Button;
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
import org.universal.model.impl.DiagramExpose;
import org.universal.model.impl.DiagramStore;
import org.universal.model.meta.UniversalDiagram;
import org.universal.model.meta.UniversalModel;
import org.universal.model.meta.UniversalStore;

public class Report extends AppCompatActivity {
    private final String TAG ="Report";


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


        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(false);


            actionBar.setTitle(title != null && !title.isEmpty() ? title : getString(R.string.action_report));

            if (folder != null && !folder.isEmpty()) {
                actionBar.setSubtitle("folder: " + folder);
            }
        }

        try {
            namespace = getIntent().getStringExtra("namespace");
            folder = getIntent().getStringExtra("folder");
            title = getIntent().getStringExtra("title");

            diagram = new DiagramExpose(getApplicationContext(), version, null, null);

            UniversalStore store = new DiagramStore(
                    new AndroidXMLConnector(version),
                    diagram, namespace);
            diagram.createStore(store, namespace, folder);



            if (directPrint) createPrintJob();

        } catch (Exception e) {
            Log.i(TAG, "Report Error. parms: " + folder + "/" + namespace, e);
            Toast.makeText(getApplicationContext(), "Report error. parms: " + folder + ", " + namespace, Toast.LENGTH_LONG).show();
        }








        Button print = findViewById(R.id.print);
        print.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                createPrintJob();
            }
        });

        web = findViewById(R.id.web_view);
        web.getSettings().setAllowFileAccess(true);

        // >>> expose model
        createBrowser();


    }









    public String createHeader(String title) {

        /*
        SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(getApplicationContext());

        // medical records
        String firstname = preferences.getString("FirstName", "FirstName");
        String lastname = preferences.getString("LastName", "LastName");
        String birthdate = preferences.getString("BirthDate", "BirthDate");
         */


        // >>> header
        String html = "<head><center>" + getString(R.string.app_name) + "</center></head><body>";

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

        for (UniversalModel model : diagram().getStore().getModels()) {

            boolean qualified = true;

            if (qualified) html = append(html, ltrModel(model));


        }//next model

        return html;
    }

    private String ltrPage() {

        // >>> header
        String html = createHeader(title);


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




    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.um_menu_report, menu);

        MenuCompat.setGroupDividerEnabled(menu, true);
        /*

        MenuItem mode = menu.findItem(R.id.mode_switch);
        if (mode != null) {

            mode.setChecked(true);
            if (mode.isChecked()) message("on");
            else message("off");
        }

        mode.setOnMenuItemClickListener(new MenuItem.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(@NonNull MenuItem item) {
                beep();
                return false;
            }
        });
         */
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();


        // show settings
        if (id == R.string.action_print) {

            createPrintJob();

            return true;
        }




        return super.onOptionsItemSelected(item);
    }//menu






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
        public void onLayout(PrintAttributes oldAttributes, PrintAttributes newAttributes, CancellationSignal cancellationSignal, LayoutResultCallback callback, Bundle extras) {
        }

        @Override
        public void onWrite(PageRange[] pages, ParcelFileDescriptor destination, CancellationSignal cancellationSignal, WriteResultCallback callback) {
        }

        @Override
        public void onFinish() {
            finish();
        }

    }

}
