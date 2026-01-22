package universal.database.diagram.archive;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.MenuCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;

import universal.database.R;
import universal.database.Welcome;
import universal.model.DiagramUtil;
import universal.model.dialog.EditorProperties;
import universal.model.dialog.RemoveMany;
import universal.model.impl.DiagramExpose;
import universal.model.impl.DiagramStore;
import universal.model.impl.SoftwareDiagram;
import universal.model.meta.Diagram;
import universal.model.meta.ResponsiveModel;
import universal.model.meta.Store;
import universal.model.meta.UniversalModel;

/**
 * UniversalDiagramActivity is launched by another activity or fragment
 * Intent intent = new Intent(this, UniversalDiagramActivity.class);
 * intent.setDataString("namespace", "namespace");
 * intent.setDataString("folder", "folder");
 * intent.setDataString("title", "title");
 * startActivity(intent);
 */
public class ArchiveDiagramEditActivity extends AppCompatActivity implements ResponsiveModel {

    Diagram expo;
    public Diagram expo() { return expo; }

    String namespace;
    String folder;

    String id;

    String title;
    String symbol;


    @RequiresApi(api = Build.VERSION_CODES.Q)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_diagram_drawer);

        namespace = getIntent().getStringExtra("namespace");
        folder = getIntent().getStringExtra("folder");
        title = getIntent().getStringExtra("title");
        symbol = getIntent().getStringExtra("symbol");
        id = getIntent().getStringExtra("id");



        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            //actionBar.setDisplayHomeAsUpEnabled(true);

            actionBar.setTitle(title);
        }


        SoftwareDiagram sd = new SoftwareDiagram(getApplicationContext());
        View view = sd.creteDiagram();

        //createStore(findViewById(R.id.diagram), findViewById(R.id.scroll));
        createStore(sd.getDiagram(), sd.getScroll());

        //setContentView(R.layout.activity_diagram_drawer);
        setContentView(view);

        ViewCompat.setOnApplyWindowInsetsListener(view, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        String i = getString(R.string.diagram_notice2);
        sd.getInfo().setText(i);

        registerActions(sd);

        LinearLayoutManager manager = new LinearLayoutManager(getApplication());
        expo().getDiagram().setLayoutManager(manager);


        expo().getDiagram().setAdapter(
                //expo().createModelAdapter(ArchiveDiagramActivity.this, R.layout.view_with_content)
                new ModelAdapter()
        );


        expo().setFocus(id, false);
    }




    private void createStore(RecyclerView diagram, NestedScrollView scroll) {
        expo = new DiagramExpose(getApplicationContext(), diagram, scroll);

        Store store = new DiagramStore(expo(), namespace);
        expo().createStore(store, namespace, folder);

        if (expo().getStore().size() < 0) {
            UniversalModel model = expo().getStore().createDefaultModel("title", "subject");
            model.setSymbol("1");
            expo().getStore().saveLocalModel(expo(), expo().getFolder());
        }
    }



    public void submitModel(UniversalModel model) {
        expo().getStore().saveLocalModel(expo(), expo().getFolder());
        expo().redraw(true);
    }

    public void submitNewModel(UniversalModel model) {
        expo().getStore().addModel(model);
        expo().getStore().saveLocalModel(expo(), expo().getFolder());
        expo().redraw(true);
        expo().scrollToEnd();
    }

    private void registerActions() {



        findViewById(R.id.record_add).setOnClickListener(
                v -> {

                    UniversalModel model = null;

                    Resources res = getApplicationContext().getResources();

                    String[] array_type = res.getStringArray(R.array.type);
                    ArrayList<String> types = new ArrayList<>(Arrays.asList(array_type));


                    String[] array_state = res.getStringArray(R.array.state);
                    ArrayList<String> states = new ArrayList<>(Arrays.asList(array_state));


                    EditorProperties editor = new EditorProperties(expo(), ArchiveDiagramEditActivity.this, types, states, model);
                    editor.show(getSupportFragmentManager(), "");


                    /*
                    UniversalModel model = expo().getStore().createDefaultModel("Anwendungsgebiet", "Medikament");
                        //expo().getStore().saveLocalModel(expo(), expo().getFolder());

                        expo().setFocus(model.getId(), false);

                        expo().scrollToEnd();
                     */
                }
        );

        findViewById(R.id.record_remove).setOnClickListener(
                v -> {

                    RemoveMany editor = new RemoveMany(expo());
                    editor.show(getSupportFragmentManager(), "remove");
                }
        );


        findViewById(R.id.record_share).setOnClickListener(
                v -> {


                    // sort

                    sortSubject();

                    /*
                    Toast.makeText(getApplicationContext(), getString(R.string.report_generation), Toast.LENGTH_SHORT).show();
                    speak(getString(R.string.report_generation));

                    Toast.makeText(getApplicationContext(), getString(R.string.action_data_warning), Toast.LENGTH_LONG).show();
                    speak(getString(R.string.action_data_warning));

                    Intent intent = new Intent(getApplicationContext(), ArchiveReport.class);
                    intent.putExtra("namespace", namespace);

                    startActivity(intent);
                     */
                }
        );


        //hidden
        findViewById(R.id.record_search).setOnClickListener(
                v -> {

                    Toast.makeText(getApplicationContext(), getString(R.string.action_data_warning), Toast.LENGTH_LONG).show();
                    Welcome.speak(getString(R.string.action_data_warning));

                    Intent intent = new Intent(Intent.ACTION_SEND);
                    intent.setType("text/html");
                    //intent.putExtra(Intent.EXTRA_EMAIL, "");
                    intent.putExtra(Intent.EXTRA_SUBJECT, "Bestand");
                    intent.putExtra(Intent.EXTRA_TEXT, body());

                    startActivity(Intent.createChooser(intent, "Send Email"));
                }
        );
    }







    private void registerActions(SoftwareDiagram sd) {


        //sd.addL("share", android.R.drawable.ic_input_get);
        //sd.addL("search", android.R.drawable.ic_dialog_email);

        sd.addL("remove", android.R.drawable.ic_delete);
        sd.addR("add", android.R.drawable.ic_input_add);

        sd.bindClick(sd_action);
    }
    private View.OnClickListener sd_action = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            String action = v.getContentDescription().toString();

            switch (action) {

                case "add":
                    UniversalModel model = null;

                    Resources res = getApplicationContext().getResources();

                    String[] array_type = res.getStringArray(R.array.type);
                    ArrayList<String> types = new ArrayList<>(Arrays.asList(array_type));


                    String[] array_state = res.getStringArray(R.array.state);
                    ArrayList<String> states = new ArrayList<>(Arrays.asList(array_state));


                    EditorProperties editor = new EditorProperties(expo(), ArchiveDiagramEditActivity.this, types, states, model);
                    editor.show(getSupportFragmentManager(), "");

                    break;

                case "remove":

                    RemoveMany remove = new RemoveMany(expo());
                    remove.show(getSupportFragmentManager(), "remove");

                    break;



                case "share":
                    // sort

                    sortSubject();

                    /*
                    Toast.makeText(getApplicationContext(), getString(R.string.report_generation), Toast.LENGTH_SHORT).show();
                    speak(getString(R.string.report_generation));

                    Toast.makeText(getApplicationContext(), getString(R.string.action_data_warning), Toast.LENGTH_LONG).show();
                    speak(getString(R.string.action_data_warning));

                    Intent intent = new Intent(getApplicationContext(), ArchiveReport.class);
                    intent.putExtra("namespace", namespace);

                    startActivity(intent);
                     */

                    break;

                case "search":
                    Toast.makeText(getApplicationContext(), getString(R.string.action_data_warning), Toast.LENGTH_LONG).show();
                    Welcome.speak(getString(R.string.action_data_warning));

                    Intent intent = new Intent(Intent.ACTION_SEND);
                    intent.setType("text/html");
                    //intent.putExtra(Intent.EXTRA_EMAIL, "");
                    intent.putExtra(Intent.EXTRA_SUBJECT, "Bestand");
                    intent.putExtra(Intent.EXTRA_TEXT, body());

                    startActivity(Intent.createChooser(intent, "Send Email"));

                    break;
            }
        }
    };





    private String body() {

        String body = "<username>\n\n";

        for (UniversalModel model : expo().getStore().getModels()) {

            //long restdays = ReportsUtil.restdays(model, expo.getStore().today());

            body = body.concat("\n" + model.getSubject());


        }
        return body;
    }



    private void sortSubject() {
        Comparator comparator = new Comparator<String>() {
            @Override
            public int compare(String s0, String s1) {
                return s0.compareTo(s1);
            }
        };

        boolean sort = true;

        int loop = 0;
        while (sort && loop<8) {
            loop++;


            boolean sorted = true;

            for (int p=0; p<expo().getStore().size()-1; p++) {

                UniversalModel m0 = expo().getStore().getModelAt(p);
                UniversalModel m1 = expo().getStore().getModelAt(p+1);

                String s0 = expo().getStore().getModelAt(p).getSubject().toUpperCase();
                String s1 = expo().getStore().getModelAt(p+1).getSubject().toUpperCase();

                if (comparator.compare(m0.getSubject(), m1.getSubject()) > 0) {
                    Log.i("sort", s0 + "," + s1);

                    sorted = false;
                    expo().getStore().swapModel(m0, m1);
                }

            }//next


            if (sorted) sort = false;
        }//while



        // rebuid index
        int i = 100;
        for (UniversalModel model : expo().getStore().getModels()) {
            model.setId(Integer.toString(i++));
        }

        expo().getStore().saveLocalModel(expo(), expo().getFolder());
        expo().setFocus(null, false);
    }


    public void customizeModelView(RecyclerView.ViewHolder set_mv, UniversalModel model) {

        ModelAdapter.ModelViewHolder mv = (ModelAdapter.ModelViewHolder) set_mv;
        /*
        mv.getTitle().setOnClickListener(selectCell());
        mv.getSubject().setOnClickListener(selectCell());
        mv.getDate().setOnClickListener(editCell());
        mv.getType().setOnClickListener(editCell());
        mv.getState().setOnClickListener(editCell());
        mv.getOpenLocation().setOnClickListener(openMap());
        mv.getLocation().setOnClickListener(wrongLocation());
        mv.getImage().setOnClickListener(editCell());
         */

        mv.itemView.setOnClickListener(openCell());

        {
            mv.getSubject().setTooltipText(model.getContent());
            mv.getSubject().setOnClickListener(openCell());

        }//subject

        {
            mv.getTags().setTextColor(Color.GRAY);
            //mv.getTags().setTextColor(getColor(getContext(), android.R.color.system_primary_light));

            //mv.getTags().setText(model.getTags());
        }//tags




        // model editor
        mv.getImage().setOnClickListener(editCell());
        expo().getStore().loadLocalImage(getApplicationContext(), mv.getImage(), model.getSymbol());


        UniversalModel focused = expo().getSelectedModel();

        /*
        unregisterForContextMenu(mv.getImage());
        if (focused != null) {
            boolean isFocused = model.getId().equals(focused.getId());
            if (isFocused) registerForContextMenu(mv.getImage());
        }
         */

    }//custom




    /*
    new layout, overlay
     */
    class ModelAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {



        @SuppressLint("UseCompatLoadingForDrawables")
        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
            UniversalModel model = expo().getStore().getModelAt(position);
            String id = model.getId();

            ModelViewHolder mv = (ModelViewHolder) holder;
            View view = mv.itemView;

            view.setContentDescription(id);
            view.setOnClickListener(openCell());



            ConstraintLayout layout = mv.getLayout();
            layout.setContentDescription(id);


            // hovering
            /*
            mv.getLayout().setOnFocusChangeListener(new View.OnFocusChangeListener() {
                @Override
                public void onFocusChange(View v, boolean hasFocus) {
                    String id1 = v.getContentDescription().toString();

                    message(id);
                }
            });

            mv.getLayout().setOnHoverListener((view1, event) -> {

                String id1 = view1.getContentDescription().toString();


                switch (event.getAction()) {
                    case MotionEvent.ACTION_HOVER_ENTER:
                        message("enter " + id1);
                        break;
                    case MotionEvent.ACTION_HOVER_MOVE:
                        message("move " + id1);
                        break;
                    case MotionEvent.ACTION_HOVER_EXIT:
                        message("exit " + id1);
                        break;
                }
                return false;
            });
             */


            {
                if (id.equals(expo().getSelected())) {
                    view.setBackground(AppCompatResources.getDrawable(expo().getContext(), R.drawable.app_rbox_selected));
                } else {
                    view.setBackground(AppCompatResources.getDrawable(expo().getContext(), R.drawable.app_rbox_background));
                }
            }// selection


            {
                if (id.equals(expo().getSelected())) {
                    layout.post(() -> {
                        int l = layout.getMeasuredWidth()*3/5;
                        // select
                        Drawable d = expo().getContext().getDrawable(R.drawable.item_dot_green);
                        int t = 23;
                        setDBounds(d, 16, l, t);

                        // edit
                        Drawable e = expo().getContext().getDrawable(R.drawable.item_dot_blue);
                        t = 77;
                        setDBounds(e, 16, l, t);

                        // location
                        Drawable f = expo().getContext().getDrawable(R.drawable.item_dot_red);
                        t = layout.getMeasuredHeight() - 23;
                        setDBounds(f, 16, l, t);


                        // image
                        Drawable g = expo().getContext().getDrawable(R.drawable.item_dot_white);
                        l = mv.getImage().getMeasuredWidth()/2;
                        t = mv.itemView.getMeasuredHeight()/2;
                        setDBounds(g, 32, l, t);



                        layout.getOverlay().clear();
                        layout.getOverlay().add(d);
                        layout.getOverlay().add(e);
                        layout.getOverlay().add(f);
                        layout.getOverlay().add(g);
                    });
                } else {
                    layout.post(() -> {
                        int l = layout.getMeasuredWidth()*3/5;

                        Drawable d = expo().getContext().getDrawable(R.drawable.item_dot_yellow);
                        int t = 23;
                        d.setBounds(l-16, t-16, l+16, t+16);


                        layout.getOverlay().clear();
                        layout.getOverlay().add(d);
                        //layout.getOverlay().add(e);
                    });
                }
            }// overlay



            // date
            mv.getDate().setText(model.getDate());


            {
                try {
                    mv.getType().setText(model.getType());
                    mv.getState().setText(model.getState());
                } catch (Exception e) {
                    mv.getType().setText(model.getType());
                    mv.getState().setText(model.getState());
                }


                mv.getType().setContentDescription(id);
                mv.getState().setContentDescription(id);

                mv.getType().setOnClickListener(editCell());
                mv.getState().setOnClickListener(editCell());

            }// type, state


            {
                mv.getTitle().setText(model.getTitle());
                mv.getTitle().setContentDescription(id);
                mv.getTitle().setOnClickListener(v -> expo().setFocus(id, false));
                mv.getTitle().addTextChangedListener(new TextWatcher() {

                    @Override
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {
                        String id = mv.getTitle().getContentDescription().toString();
                        UniversalModel edit = expo().getStore().findModel(id);

                        edit.setTitle(trim(mv.getTitle()));
                        expo().getStore().saveLocalModel(expo(), expo().getFolder());
                    }

                    @Override
                    public void afterTextChanged(Editable s) {
                    }
                });


                mv.getSubject().setText(model.getSubject());
                mv.getSubject().setContentDescription(id);
                mv.getSubject().setOnClickListener(v -> expo().setFocus(id, false));
                mv.getSubject().addTextChangedListener(new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {
                        String id = mv.getTitle().getContentDescription().toString();
                        UniversalModel edit = expo().getStore().findModel(id);

                        edit.setSubject(trim(mv.getSubject()));
                        expo().getStore().saveLocalModel(expo(), expo().getFolder());
                    }

                    @Override
                    public void afterTextChanged(Editable s) {
                    }
                });
            }// title, subject


            {
                mv.getContent().setText(model.getContent());
                mv.getSpecs().setText(model.getSpecs());
                mv.getTags().setText(model.getTags());
            }// content, specs, tags


            {
                mv.getOpenLocation().setContentDescription(id);

                mv.getLocation().setText(model.getLocation());
                mv.getLocation().setContentDescription(id);

            }// location


            {
                mv.getImage().setContentDescription(id);

                mv.getImage().setOnClickListener(editCell());


                registerForContextMenu(mv.getImage());

                //setImage(mv.getImage(), model.getSymbol(), 80);

            }// image


            customizeModelView(mv, model);
        }



        private String trim(TextView view) {
            String value = view.getText().toString();

            return trim(value);
        }
        private String trim(String value) {
            String trimmed = value;

            // trim leading spaces
            while (trimmed.startsWith(" ")) {
                trimmed = trimmed.substring(1);
            }

            // trim end spaces
            while (trimmed.endsWith(" ")) {
                trimmed = trimmed.substring(0, trimmed.length() - 1);
            }

            trimmed.replace("  ", " ");
            trimmed.replace("   ", " ");

            return trimmed;
        }

        private void setDBounds(Drawable d, int r, int l, int t) {
            d.setBounds(l-r, t-r, l+r, t+r);
        }

        private void setImage(ImageView image, String image_path, int size) {

            if (image_path.isEmpty()) return;

            File home = new File(expo().getContext().getFilesDir(), expo().getFolder());
            File symbol = new File(home, image_path);

            int iw, ih;

            if (symbol.exists()) {
                try {

                    BitmapDrawable drawable = new BitmapDrawable(symbol.getAbsolutePath());



                    int w = drawable.getIntrinsicWidth();
                    int h = drawable.getIntrinsicHeight();

                    if (w > h) { // landscape
                        ih = size;
                        iw = size * h/w;
                    } else {
                        ih = size;
                        iw = size * w/h;
                    }

                    Bitmap scaled = Bitmap.createScaledBitmap(drawable.getBitmap(), iw, ih, false);

                    image.setMinimumWidth(iw);
                    image.setMaxWidth(iw);
                    image.setMinimumHeight(ih);
                    image.setMaxHeight(ih);

                    image.setImageBitmap(scaled);

                    //getImage().setImageURI();
                } catch (Exception e) {
                    // expected
                }
            }
        }

        @Override
        public int getItemCount() {
            return expo().getStore().size();
        }




        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

            return new ModelViewHolder(LayoutInflater.from(expo().getContext()).inflate(R.layout.item_quick_redact, parent, false));
        }


        class ModelViewHolder extends RecyclerView.ViewHolder {

            ConstraintLayout layout;
            ConstraintLayout getLayout() { return layout; }

            TextView date, type, state;
            TextView getDate() { return date; }
            TextView getType() { return type; }
            TextView getState() { return state; }

            EditText title, subject;
            EditText getTitle() { return title; }
            EditText getSubject() { return subject; }


            TextView content, specs, tags;
            public TextView getContent() { return content; }
            public TextView getSpecs() { return specs; }
            public TextView getTags() { return tags; }


            TextView location;
            public TextView getLocation() { return location; }


            ImageView image;
            ImageView getImage() { return image; }


            ImageView openLocation;
            ImageView getOpenLocation() { return openLocation; }



            public ModelViewHolder(@NonNull View itemView) {
                super(itemView);

                layout = itemView.findViewById(R.id.layout);
                //item = itemView.findViewById(R.id.item);

                image = itemView.findViewById(R.id.item_image);
                openLocation = itemView.findViewById(R.id.open_location);


                date = itemView.findViewById(R.id.item_date);
                type = itemView.findViewById(R.id.item_type);
                state = itemView.findViewById(R.id.item_state);

                title = itemView.findViewById(R.id.quickedit_title);
                subject = itemView.findViewById(R.id.quickedit_subject);

                content = itemView.findViewById(R.id.item_content);
                specs = itemView.findViewById(R.id.item_specs);
                tags = itemView.findViewById(R.id.item_tags);

                location = itemView.findViewById(R.id.item_location);
            }


        }
    }//ModelAdapter




    private class CellSelect implements View.OnClickListener {

        @Override
        public void onClick(View v) {
            String id = v.getContentDescription().toString();
            UniversalModel model = expo().getStore().findModel(id);

            boolean focused = id.equals(expo().getSelected());

            if (!focused) {
                expo.selectAndFocusModel(model);
                Welcome.speak(model.getSubject());
            }

            expo().setFocus(id, false);
        }
    }
    private class CellEdit implements View.OnClickListener {

        @Override
        public void onClick(View v) {
            String id = v.getContentDescription().toString();
            UniversalModel model = expo().getStore().findModel(id);




            UniversalModel focused = expo().getSelectedModel();

            if (focused == null) {
                expo().selectAndFocusModel(model);
                Welcome.speak(model.getSubject());
                return;
            }

            boolean isFocused = model.getId().equals(focused.getId());


            if (!isFocused) {
                expo().selectAndFocusModel(model);
                Welcome.speak(model.getSubject());
                return;
            }


            Resources res = getResources();

            String[] array_type = res.getStringArray(R.array.type_speak);
            ArrayList<String> types = new ArrayList<>(Arrays.asList(array_type));


            String[] array_state = res.getStringArray(R.array.state);
            ArrayList<String> states = new ArrayList<>(Arrays.asList(array_state));

            EditorProperties editor = new EditorProperties(expo(), ArchiveDiagramEditActivity.this, types, states, model);
            editor.show(getSupportFragmentManager(), "");
        }
    }
    private class CellOpen implements View.OnClickListener {

        @Override
        public void onClick(View v) {
            String id = v.getContentDescription().toString();
            UniversalModel model = expo().getStore().findModel(id);

            boolean isFocused = id.equals(expo().getSelected());

            if (!isFocused) {

                expo().selectAndFocusModel(model);
                Welcome.speak(model.getSubject());
                return;
            }


            DiagramUtil.openCell(ArchiveDiagramEditActivity.this, namespace, folder, id);
        }
    }








    private final CellSelect selectCell = new CellSelect();
    private final CellEdit editCell = new CellEdit();
    private final CellOpen openCell = new CellOpen();


    public View.OnClickListener selectCell() { return selectCell; }
    public View.OnClickListener openCell() { return openCell; }
    public View.OnClickListener editCell() { return editCell; }


















    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);

        menu.add(0, v.getId(), 0, getString(R.string.dialog_selected_up));
        menu.add(0, v.getId(), 0, getString(R.string.dialog_selected_down));
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {

        UniversalModel source = expo().getStore().findModel(expo().getSelected());
        if (source == null) {
            Toast.makeText(getApplicationContext(), getString(R.string.report_select), Toast.LENGTH_SHORT).show();
            return false;
        }


        int p0 = findPosition(expo().getSelected());


        if (item.getTitle() == getString(R.string.dialog_selected_up)) {

            int p1 = p0 - 1;
            if (p1 < 0) { return false; }

            UniversalModel older = expo().getStore().getModelAt(p1);
            expo().getStore().swapModel(source, older);
            expo().setSelected(older.getId());

            expo().getStore().saveLocalModel(expo(), expo().getFolder());

            expo().redraw(true);
            expo().setFocus(expo().getSelected(), false);
        }

        if (item.getTitle() == getString(R.string.dialog_selected_down)) {

            int p1 = p0 + 1;
            if (p1 > expo().getStore().size() - 1) { return false; }


            UniversalModel younger = expo().getStore().getModelAt(p1);
            expo().getStore().swapModel(source, younger);
            expo().setSelected(younger.getId());

            expo().getStore().saveLocalModel(expo(), expo().getFolder());

            expo().redraw(true);
            expo().setFocus(expo().getSelected(), false);
        }

        return true;
    }

    public int findPosition(String id) {
        int found = -1;

        int p = 0;
        for (UniversalModel model : expo().getStore().getModels()) {
            if (model.getId().equals(id)) {

                if (found < 0) { // find first
                    found = p;
                }
            }
            p++;
        }

        return found;
    }





    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_switch_view, menu);

        MenuCompat.setGroupDividerEnabled(menu, true);

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();



        // show settings
        if (id == R.id.action_edit) {

            Intent intent = new Intent(this, ArchiveDiagramActivity.class);
            intent.putExtra("namespace", namespace);
            intent.putExtra("folder", folder);
            intent.putExtra("id", expo().getSelected());
            intent.putExtra("title", title);
            intent.putExtra("symbol", symbol);

            startActivity(intent);

            finish();

            return true;
        }




        return super.onOptionsItemSelected(item);
    }//menu
}
