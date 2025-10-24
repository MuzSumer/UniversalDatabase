package universal.database.report;

import android.content.Context;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.ParcelFileDescriptor;
import android.print.PageRange;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintJob;
import android.print.PrintManager;
import android.view.Menu;
import android.view.MenuItem;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.MenuCompat;

import universal.database.R;

public class ReportBrowser extends AppCompatActivity {

    String  title;
    String content;

    boolean directPrint = false;

    WebView webView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.app_report);

        title = getIntent().getStringExtra("title");
        content = getIntent().getStringExtra("content");

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            //actionBar.setDisplayHomeAsUpEnabled(true);

            actionBar.setTitle(title);
        }



        webView = findViewById(R.id.web_view);

        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setAllowFileAccess(true);

        webSettings.setCacheMode(WebSettings.LOAD_DEFAULT);

        /* depricated
        webSettings.setAppCacheMaxSize(1024 * 1024 * 8); // 8 MB
        webSettings.setAppCacheEnabled(true);
        webSettings.setAppCachePath(getApplicationContext().getCacheDir().getAbsolutePath());
         */

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                view.loadUrl(url);

                return true;
            }
        });

        webView.loadUrl(content);

        if (directPrint) createPrintJob();
    }



    private void createPrintJob() {

        // Get a PrintManager instance
        PrintManager printManager = (PrintManager) this.getSystemService(Context.PRINT_SERVICE);


        String jobName = "Analyse";

        PrintDocumentAdapter printAdapter = webView.createPrintDocumentAdapter(jobName);
        PrintJob printJob = printManager.print(jobName, printAdapter, new PrintAttributes.Builder().build());

        if (printJob.isBlocked() || printJob.isFailed()) {
            Toast.makeText(this, "error", Toast.LENGTH_SHORT).show();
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





    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_report, menu);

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
        if (id == R.id.action_print) {

            createPrintJob();

            return true;
        }




        return super.onOptionsItemSelected(item);
    }//menu
}
