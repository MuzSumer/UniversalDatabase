package org.universal.model.components;

import static android.webkit.WebSettings.LOAD_DEFAULT;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Point;
import android.net.http.SslError;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.speech.RecognizerIntent;
import android.util.Log;
import android.view.Display;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.webkit.CookieManager;
import android.webkit.SslErrorHandler;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.AdapterView;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.universal.model.R;
import org.universal.model.data.AndroidXMLConnector;
import org.universal.model.impl.DiagramExpose;
import org.universal.model.impl.DiagramStore;
import org.universal.model.meta.UniversalDiagram;
import org.universal.model.meta.UniversalModel;
import org.universal.model.meta.UniversalStore;

import java.net.URLEncoder;
import java.util.ArrayList;

public class AssistedSearch extends AppCompatActivity {

    private final static String TAG = "AssistedSearch";
    String folder, namespace, version;
    String id;

    WebView webView;
    EditText searchPhrase;
    LinearLayout filter;
    Spinner sources;
    static final String DEFAULT_SEARCH = "https://duckduckgo.de/search?q=";

    SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        preferences = PreferenceManager.getDefaultSharedPreferences(this);

        View view = getLayoutInflater().inflate(R.layout.activity_search, null);
        setContentView(view);
        ViewCompat.setOnApplyWindowInsetsListener(view, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(false);

            // Show Logo in ActionBar
            actionBar.setDisplayShowHomeEnabled(true);
            actionBar.setDisplayUseLogoEnabled(true);
            actionBar.setLogo(R.drawable.ic_icon_small);

            String title = getString(R.string.assisted_search_title);
            actionBar.setTitle("  " + title);


            //actionBar.setIcon(R.drawable.ic_logo_small);
        }



        folder = getIntent().getStringExtra("folder");
        namespace = getIntent().getStringExtra("namespace");
        version = getIntent().getStringExtra("version");
        id = getIntent().getStringExtra("id");

        if (folder == null) folder = "";
        if (namespace == null) namespace = "index.xml";
        if (version == null) version = "*";

        UniversalDiagram diagram = new DiagramExpose(this, version, null, null);
        UniversalStore store = new DiagramStore(
                new AndroidXMLConnector(diagram.getVersion()),
                diagram, namespace);
        diagram.createStore(store, namespace, folder);

        if (id == null) {
            Log.d(TAG, "model id is null");
            Toast.makeText(this, "No model specified for search", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        UniversalModel model = diagram.getStore().findModel(id);

        if (model == null) {
            Log.d(TAG, "model unavailable: " + id);
            Toast.makeText(this, "Model unavailable: " + id, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        filter = findViewById(R.id.filter);
        webView = findViewById(R.id.web_view);

        WebViewClient webViewClient = new WebViewClient() {

            //ProgressDialog pd = null;

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                view.loadUrl(url);
                view.scrollTo(0, 0);
                return true;
            }

            @Override
            public void onPageStarted(WebView view, String url, android.graphics.Bitmap favicon) {
                /*
                try {
                    pd = ProgressDialog.show(AssistedSearch.this, "", "Loading...", true);
                } catch (Exception e) {
                    Log.e(TAG, "Error showing progress dialog", e);
                }
                 */
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                /*
                if (pd != null && pd.isShowing()) {
                    try {
                        pd.dismiss();
                    } catch (Exception e) {
                        Log.e(TAG, "Error dismissing progress dialog", e);
                    }
                }
                 */
            }

            @Override
            public void onReceivedSslError(WebView view, final SslErrorHandler handler, SslError error) {
                final AlertDialog.Builder builder = new AlertDialog.Builder(AssistedSearch.this);
                builder.setMessage("SSL error");

                builder.setPositiveButton("okay", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        handler.proceed();
                    }
                });

                builder.setNegativeButton("cancel", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        handler.cancel();
                    }
                });

                builder.show();
            }

        };
        if (webView != null) {
            webView.setWebViewClient(webViewClient);
            setupWebView();

            // Enable cookies for WebView (required for some flows)
            CookieManager.getInstance().setAcceptCookie(true);
            CookieManager.getInstance().setAcceptThirdPartyCookies(webView, false);


            webView.getSettings().setUserAgentString("Android");

            // prepare webview
            webView.loadUrl("https://duckduckgo.de/");
            webView.loadUrl("about:blank");
        }

        String title = model.getTitle() != null ? model.getTitle() : "";
        String subject = model.getSubject() != null ? model.getSubject() : "";
        String content = model.getContent() != null ? model.getContent() : "";
        String text = (title + " " + subject + " " + content).trim();

        // fill keywords
        fillKeywords(text);

        // load presets and controls
        loadPresets();

        // additional search phrase
        searchPhrase = findViewById(R.id.search_phrase);

        // create url according to selected source, task, keywords and search phrase
        ImageView searchButton = findViewById(R.id.search_action);
        if (searchButton != null) {
            searchButton.setOnClickListener(
                    v -> {
                        closeKeyboard(view);
                        visitUrl();
                    });
        }
    }

    private void visitUrl() {
        if (webView == null || searchPhrase == null) return;

        String site_url;
        String search_url;

        int selectedPosition = (sources != null) ? sources.getSelectedItemPosition() : 0;

        // configure source
        switch (selectedPosition) {
            case 1:
                site_url = "https://www.duckduckgo.com/";
                search_url = "search?q=";
                break;
            case 2:
                site_url = "https://www.startpage.com/";
                search_url = "sp/search?query=";
                break;
            case 3:
                site_url = "https://www.google.com/";
                search_url = "search?q=";
                break;

            default: // custom
                site_url = preferences.getString("custom_url", DEFAULT_SEARCH);
                search_url = DEFAULT_SEARCH;
                break;
        }

        // create task
        String task = "";
        LinearLayout tasks = findViewById(R.id.tasks);
        if (tasks != null) {
            for (View cb : tasks.getTouchables()) {
                if (cb instanceof CheckBox) {
                    CheckBox checkBox = (CheckBox) cb;
                    if (checkBox.isChecked()) {
                        task = checkBox.getText().toString().trim();
                        break;
                    }
                }
            }
        }

        // create keywords
        String keywords = createKeywords();
        String query = searchPhrase.getText().toString();

        try {
            webView.clearHistory();
            String result = "";

            if (!task.isEmpty()) result = task;
            if (!query.isEmpty()) {
                if (result.isEmpty()) result = query;
                else result += "+ " + query;
            }
            if (!keywords.isEmpty()) {
                if (result.isEmpty()) result = keywords;
                else result += "+ " + keywords;
            }

            String url = site_url + search_url + URLEncoder.encode(result, "UTF-8");
            webView.loadUrl(url);
            webView.scrollTo(0, 0);

        } catch (Exception e) {
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private String createKeywords() {
        if (filter == null) return "";
        String keywords = "";

        for (int p = 0; p < filter.getChildCount(); p++) {
            View child = filter.getChildAt(p);
            if (child instanceof LinearLayout) {
                LinearLayout line = (LinearLayout) child;
                for (int q = 0; q < line.getChildCount(); q += 2) {
                    View c1 = line.getChildAt(q);
                    View c2 = (q + 1 < line.getChildCount()) ? line.getChildAt(q + 1) : null;
                    if (c1 instanceof CheckBox && c2 instanceof EditText) {
                        CheckBox checkBox = (CheckBox) c1;
                        EditText editText = (EditText) c2;
                        if (checkBox.isChecked()) {
                            String text = editText.getText().toString().trim();
                            if (!text.isEmpty()) {
                                if (keywords.isEmpty()) keywords = text;
                                else keywords += "+" + text;
                            }
                        }
                    }
                }
            }
        }

        return keywords;
    }

    private void fillKeywords(String text) {
        if (filter == null || text == null || text.isEmpty()) return;

        String[] elements = text.split(" ");
        LinearLayout.LayoutParams wrapper = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                0
        );

        LinearLayout line = newLine();
        int widthsum = 0;

        Display display = getWindowManager().getDefaultDisplay();
        Point size = new Point();
        display.getSize(size);
        int maxWidth = size.x - 440;

        for (String element : elements) {
            if (!element.isEmpty()) {
                CheckBox checkBox = new CheckBox(this);
                checkBox.setChecked(true);
                checkBox.setLayoutParams(wrapper);
                checkBox.measure(0, 0);

                EditText editText = new EditText(this);
                editText.setText(element);
                editText.setLayoutParams(wrapper);
                editText.measure(0, 0);

                int width = checkBox.getMeasuredWidth() + editText.getMeasuredWidth();
                widthsum += width;

                line.addView(checkBox, wrapper);
                line.addView(editText, wrapper);

                if (widthsum > maxWidth) {
                    line = newLine();
                    widthsum = 0;
                }
            }
        }
    }

    private void loadPresets() {
        TextView custom = findViewById(R.id.custom);
        if (custom != null) {
            custom.setOnClickListener(v -> {
                String url = preferences.getString("custom_url", DEFAULT_SEARCH);

                AlertDialog.Builder builder = new AlertDialog.Builder(AssistedSearch.this);

                LinearLayout layout = new LinearLayout(AssistedSearch.this);
                layout.setPadding(4, 4, 4, 4);
                layout.setGravity(Gravity.CENTER);

                EditText editText = new EditText(AssistedSearch.this);
                editText.setText(url);
                editText.setTextColor(Color.RED);

                layout.addView(editText);

                builder.setMessage("URL bearbeiten");
                builder.setView(layout);

                builder.setPositiveButton("okay", (dialog, which) -> {
                    SharedPreferences.Editor editor = preferences.edit();
                    editor.putString("custom_url", editText.getText().toString().trim());
                    editor.apply();
                });

                builder.setNegativeButton("cancel", (dialog, which) -> {});

                builder.show();
            });
        }

        CheckBox check_content = findViewById(R.id.check_content);
        CheckBox check_availability = findViewById(R.id.check_availability);
        CheckBox check_price = findViewById(R.id.check_price);
        CheckBox check_rating = findViewById(R.id.check_rating);

        CompoundButton.OnCheckedChangeListener listener = (buttonView, isChecked) -> {
            String text = buttonView.getText().toString();
            if (check_content != null) check_content.setChecked(false);
            if (check_availability != null) check_availability.setChecked(false);
            if (check_price != null) check_price.setChecked(false);
            if (check_rating != null) check_rating.setChecked(false);

            LinearLayout tasks = findViewById(R.id.tasks);
            if (tasks != null) {
                for (View cb : tasks.getTouchables()) {
                    if (cb instanceof CheckBox) {
                        CheckBox checkBox = (CheckBox) cb;
                        if (checkBox.getText().toString().equals(text)) {
                            checkBox.setChecked(isChecked);
                        }
                    }
                }
            }
        };

        if (check_content != null) check_content.setOnCheckedChangeListener(listener);
        if (check_availability != null) check_availability.setOnCheckedChangeListener(listener);
        if (check_price != null) check_price.setOnCheckedChangeListener(listener);
        if (check_rating != null) check_rating.setOnCheckedChangeListener(listener);

        sources = findViewById(R.id.source);
        if (sources != null) {
            int source = preferences.getInt("source", 1);
            if (source < sources.getCount()) {
                sources.setSelection(source);
            }
            sources.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    SharedPreferences.Editor editor = preferences.edit();
                    editor.putInt("source", position);
                    editor.apply();
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {}
            });
        }

        ImageButton addtocart = findViewById(R.id.action_to_cart);
        if (addtocart != null) {
            addtocart.setOnClickListener(v -> {
                String result = createKeywords().replace("+", " ");
            });
        }

        ImageButton speak = findViewById(R.id.speak);
        if (speak != null) {
            speak.setOnClickListener(v -> {
                requestInput(findViewById(R.id.search_phrase), "Ich höre");
            });
        }

        TextView all_or_none = findViewById(R.id.all_or_none);
        if (all_or_none != null && filter != null) {
            all_or_none.setOnClickListener(v -> {
                boolean all_off = true;

                for (int p = 0; p < filter.getChildCount(); p++) {
                    View child = filter.getChildAt(p);
                    if (child instanceof LinearLayout) {
                        LinearLayout line = (LinearLayout) child;
                        for (int q = 0; q < line.getChildCount(); q += 2) {
                            View c1 = line.getChildAt(q);
                            if (c1 instanceof CheckBox && ((CheckBox) c1).isChecked()) {
                                all_off = false;
                                break;
                            }
                        }
                    }
                }

                boolean newCheckedState = all_off;
                for (int p = 0; p < filter.getChildCount(); p++) {
                    View child = filter.getChildAt(p);
                    if (child instanceof LinearLayout) {
                        LinearLayout line = (LinearLayout) child;
                        for (int q = 0; q < line.getChildCount(); q += 2) {
                            View c1 = line.getChildAt(q);
                            if (c1 instanceof CheckBox) {
                                ((CheckBox) c1).setChecked(newCheckedState);
                            }
                        }
                    }
                }
            });
        }

        TextView move_left = findViewById(R.id.move_left);
        if (move_left != null) {
            move_left.setOnClickListener(v -> {
                createWords();
                int size = checkedWords.size();
                if (size < 2) return;

                for (int w = 0; w < size - 1; w++) {
                    TextView v0 = checkedWords.get(w);
                    TextView v1 = checkedWords.get(w + 1);

                    String w0 = v0.getText().toString().trim();
                    String w1 = v1.getText().toString().trim();

                    v0.setText(w1);
                    v1.setText(w0);
                }
            });
        }

        TextView move_right = findViewById(R.id.move_right);
        if (move_right != null) {
            move_right.setOnClickListener(v -> {
                createWords();
                int size = checkedWords.size();
                if (size < 2) return;

                for (int w = 0; w < size - 1; w++) {
                    TextView v0 = checkedWords.get(w);
                    TextView v1 = checkedWords.get(w + 1);

                    String w0 = v0.getText().toString().trim();
                    String w1 = v1.getText().toString().trim();

                    v0.setText(w1);
                    v1.setText(w0);
                }
            });
        }
    }

    ArrayList<TextView> checkedWords = new ArrayList<>();
    private void createWords() {
        checkedWords.clear();
        if (filter == null) return;

        for (int p = 0; p < filter.getChildCount(); p++) {
            View child = filter.getChildAt(p);
            if (child instanceof LinearLayout) {
                LinearLayout line = (LinearLayout) child;
                for (int q = 0; q < line.getChildCount(); q += 2) {
                    View c1 = line.getChildAt(q);
                    View c2 = (q + 1 < line.getChildCount()) ? line.getChildAt(q + 1) : null;

                    if (c1 instanceof CheckBox && c2 instanceof EditText) {
                        if (((CheckBox) c1).isChecked()) {
                            checkedWords.add((EditText) c2);
                        }
                    }
                }
            }
        }
    }

    private void setupWebView() {
        if (webView == null) return;
        webView.getSettings().setCacheMode(LOAD_DEFAULT);
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setAllowFileAccess(true);
        webView.getSettings().setAllowContentAccess(true);
        webView.getSettings().setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        webView.getSettings().setDomStorageEnabled(true);
        webView.getSettings().setDatabaseEnabled(true);
    }

    private LinearLayout newLine() {
        LinearLayout line = new LinearLayout(this);
        line.setOrientation(LinearLayout.HORIZONTAL);
        line.setGravity(Gravity.START);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );

        if (filter != null) {
            filter.addView(line);
        }
        return line;
    }



    private void closeKeyboard(View view) {
        if (view != null) {
            InputMethodManager manager = (InputMethodManager) this.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (manager != null) {
                manager.hideSoftInputFromWindow(view.getWindowToken(), 0);
            }
        }
    }

    private static final int REQUEST_INPUT = 1;
    private String requestName = "?";
    private TextView requestView = null;

    private void requestInput(TextView view, String name) {
        requestView = view;
        requestName = name;

        Intent inputIntent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        inputIntent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
        );
        inputIntent.putExtra(RecognizerIntent.EXTRA_PROMPT,
                requestName
        );

        try {
            startActivityForResult(inputIntent, REQUEST_INPUT);
        } catch (Exception e) {
            Toast.makeText(this, "Speech recognition not supported", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (resultCode != RESULT_OK) {
            Toast.makeText(this, "cancelled", Toast.LENGTH_SHORT).show();
            super.onActivityResult(requestCode, resultCode, data);
            return;
        }

        if (requestCode == REQUEST_INPUT && data != null) {
            ArrayList<String> results = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (results != null && !results.isEmpty()) {
                String textForVoiceInput = results.get(0);
                if (requestView != null) {
                    requestView.setText(textForVoiceInput);
                }
            }
        }

        super.onActivityResult(requestCode, resultCode, data);
    }
}
