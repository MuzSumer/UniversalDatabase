package universal.database.diagram;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.util.Log;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Locale;

import universal.database.R;
import universal.database.report.ReportBrowser;
import universal.model.DiagramUtil;
import universal.model.dialog.EditorProperties;
import universal.model.dialog.RemoveMany;
import universal.model.impl.DiagramExpose;
import universal.model.impl.DiagramModel;
import universal.model.impl.DiagramStore;
import universal.model.meta.Store;
import universal.model.meta.UniversalModel;

public class UniversalNavigator extends AppCompatActivity implements TextToSpeech.OnInitListener {

    DiagramExpose expo;
    public DiagramExpose expo() { return expo; }


    DiagramExpose master;
    public DiagramExpose master() { return master; }


    String namespace;
    String folder;

    String title;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.tab_universal);

        namespace = getIntent().getStringExtra("namespace");
        folder = getIntent().getStringExtra("folder");
        title = getIntent().getStringExtra("title");

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            //actionBar.setDisplayHomeAsUpEnabled(true);

            actionBar.setTitle(title);
        }


        createStore();
        registerActions();

        tts = new TextToSpeech(getApplicationContext(), this);


        LinearLayoutManager manager = new LinearLayoutManager(getApplication());
        expo().getDiagram().setLayoutManager(manager);

        ModelAdapter adapter = new ModelAdapter(expo().getContext());

        // sort adapater ?

        expo().getDiagram().setAdapter(adapter);
    }




    private void createStore() {
        expo = new DiagramExpose(getApplicationContext(), findViewById(R.id.diagram), findViewById(R.id.scroll));

        String ns = "navigator.xml";
        Store store = new DiagramStore(expo(), ns);
        expo().createStore(store, ns, "");

        if (expo().getStore().size() < 0) {
            UniversalModel model = expo().getStore().createDefaultModel("title", "subject");
            expo().getStore().saveLocalModel(expo(), expo().getFolder());
        }

        expo().getStore().close();



        master = new DiagramExpose(getApplicationContext(), null, null);
        store = new DiagramStore(master(), namespace);
        master().createStore(store, namespace, folder);

        UniversalModel model = master().getRootModel();
        UniversalModel m = expo().getStore().createDefaultModel("", "");

        expo().getStore().copyModel(model, m);
        m.setId(model.getId());

        m.setLocation("");
        if (!m.getTargets().isEmpty()) m.setLocation("+");

        expo().getStore().saveLocalModel(expo(), expo().getFolder());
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


                    EditorProperties editor = new EditorProperties(expo(), types, states, model);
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
                    speak(getString(R.string.action_data_warning));

                    Intent intent = new Intent(Intent.ACTION_SEND);
                    intent.setType("text/html");
                    //intent.putExtra(Intent.EXTRA_EMAIL, "");
                    intent.putExtra(Intent.EXTRA_SUBJECT, "Bestand");
                    intent.putExtra(Intent.EXTRA_TEXT, body());

                    startActivity(Intent.createChooser(intent, "Send Email"));
                }
        );
    }

    private String body() {

        String body = "<username>\n\n";

        for (UniversalModel model : expo().getStore().getModels()) {

            //long restdays = ReportsUtil.restdays(model, expo.getStore().today());

            body = body + "\n" + model.getSubject();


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


    private void showTargets(UniversalModel model) {

        int position = 0;

        int i = 0;
        for (UniversalModel im : expo().getStore().getModels()) {
            if (im.getId() == model.getId()) position = i+1;
            i++;
        }

        String targets = model.getTargets();

        String[] list = targets.split(",");

        for (String target_id : list) {
            if (!target_id.isEmpty()) {
                UniversalModel target = master().getStore().findModel(target_id);

                UniversalModel m = new DiagramModel();

                expo().getStore().copyModel(target, m);
                m.setId(target.getId());

                m.setLocation("");
                if (!m.getTargets().isEmpty()) m.setLocation("+");

                expo().getStore().insertModel(position++, m);
            }//empty
        }//list
        model.setLocation("-");
    }

    private void hideTargets(UniversalModel model) {
        String targets = model.getTargets();

        String[] list = targets.split(",");

        for (String target_id : list) {
            if (!target_id.isEmpty()) {


                UniversalModel target = expo().getStore().findModel(target_id);
                hideTargets(target);

                //expo().getStore().removeModel(target_id); removes references
                expo().getStore().getModels().remove(target);

            }//empty
        }//list

        model.setLocation("+");

        expo().getStore().saveLocalModel(expo(), expo().getFolder());
        expo().redraw(true);
    }

    int more = android.R.drawable.arrow_down_float;
    int less = android.R.drawable.arrow_up_float;


    private boolean isExpanded(UniversalModel model) {

        String targets = model.getTargets();

        if (targets.isEmpty()) return false;

        boolean expanded = true;
        String[] list = targets.split(",");

        for (String target_id : list) {
            if (!target_id.isEmpty()) {
                UniversalModel target = expo().getStore().findModel(target_id);

                if (target == null) expanded = false;
            }//empty
        }//list

        return expanded;
    }

    private int modelLevel(UniversalModel model) {
        int level = 0;

        UniversalModel source = expo().getStore().findSource(model.getId());

        while (source != null) {
            level++;
            source = expo().getStore().findSource(source.getId());
        }

        return level;
    }

    public void customViewItem(DiagramExpose.UniversalModelViewHolder mv, UniversalModel model) {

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

        int level = modelLevel(model);

        String space = "·".repeat(level);

        mv.getSpacer().setText(space);
        //mv.getSpacer().setWidth(16*level);


        String targets = model.getTargets();

        if (targets.isEmpty()) {
            mv.getSection().setImageResource(0);
        } else {


            if (isExpanded(model)) mv.getSection().setImageResource(less);
            else mv.getSection().setImageResource(more);

        }

        mv.getSection().setContentDescription(model.getId());
        mv.getSection().setOnClickListener(navigateCell());



        {
            mv.getTitle().setText(model.getTitle());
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

    }//custom

    class ModelAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

        @RequiresApi(api = Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
        @SuppressLint("UseCompatLoadingForDrawables")
        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
            UniversalModel model = expo().getStore().getModelAt(position);
            String id = model.getId();

            DiagramExpose.UniversalModelViewHolder mv = (DiagramExpose.UniversalModelViewHolder) holder;


            mv.itemView.setContentDescription(id);
            mv.itemView.setOnClickListener(openCell());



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
                    mv.itemView.setBackground(AppCompatResources.getDrawable(getApplicationContext(), R.drawable.app_rbox_selected));
                    registerForContextMenu(mv.getImage());
                } else {
                    mv.itemView.setBackground(AppCompatResources.getDrawable(getApplicationContext(), R.drawable.app_rbox_background));
                    unregisterForContextMenu(mv.getImage());
                }
            }// selection


            {
                if (id.equals(expo().getSelected())) {
                    layout.post(() -> {
                        int l = layout.getMeasuredWidth()*3/5;
                        // select
                        Drawable d = getApplicationContext().getDrawable(R.drawable.item_dot_green);
                        int t = 23;
                        DiagramUtil.setDBounds(d, 16, l, t);

                        // edit
                        Drawable e = getApplicationContext().getDrawable(R.drawable.item_dot_blue);
                        t = 77;
                        DiagramUtil.setDBounds(e, 16, l, t);

                        // location
                        Drawable f = getApplicationContext().getDrawable(R.drawable.item_dot_red);
                        t = layout.getMeasuredHeight() - 23;
                        DiagramUtil.setDBounds(f, 16, l, t);


                        // image
                        Drawable g = getApplicationContext().getDrawable(R.drawable.item_dot_white);
                        l = mv.getImage().getMeasuredWidth()/2;
                        t = mv.itemView.getMeasuredHeight()/2;
                        DiagramUtil.setDBounds(g, 32, l, t);



                        layout.getOverlay().clear();
                        layout.getOverlay().add(d);
                        layout.getOverlay().add(e);
                        layout.getOverlay().add(f);
                        //layout.getOverlay().add(g);
                    });
                } else {
                    layout.post(() -> {
                        int l = layout.getMeasuredWidth()*3/5;

                        Drawable d = getApplicationContext().getDrawable(R.drawable.item_dot_yellow);
                        int t = 23;

                        DiagramUtil.setDBounds(d, 16, t, l);


                        layout.getOverlay().clear();
                        layout.getOverlay().add(d);
                        //layout.getOverlay().add(e);
                    });
                }
            }// overlay



            {

                mv.getDate().setText(model.getDate() + " \uD83D\uDCB1");
                mv.getDate().setContentDescription(id);



                try {
                    mv.getType().setText(model.getType());
                    mv.getState().setText(model.getState());
                } catch (Exception e) {
                    mv.getType().setText(model.getType());
                    mv.getState().setText(model.getState());
                }


                mv.getType().setContentDescription(id);
                mv.getState().setContentDescription(id);

                //mv.getType().setOnClickListener(editCell());
                //mv.getState().setOnClickListener(editCell());

            }// date, type, state


            {
                mv.getTitle().setContentDescription(id);
                mv.getTitle().setText(model.getTitle());

                mv.getSubject().setContentDescription(id);
                mv.getSubject().setText(model.getSubject());

            }// title, subject


            {
                mv.getContent().setText(model.getContent());
                mv.getSpecs().setText(model.getSpecs());
                mv.getTags().setText(model.getTags());
            }// content, specs, tags


            {
                mv.getOpenLocation().setContentDescription(id);
                mv.getLocation().setContentDescription(id);

                mv.getLocation().setText(model.getLocation());
            }// location


            {
                mv.getImage().setContentDescription(id);
                //expo().setImage(mv.getImage(), model.getSymbol(), getResources().getInteger(R.integer.cell_size_small));

            }// image


            customViewItem(mv, model);
        }







        Context context;
        public ModelAdapter(Context classContext) {
            context = classContext;
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return expo().createViewHolder(LayoutInflater.from(context).inflate(R.layout.diagram_item_section, parent, false));
        }

        @Override
        public int getItemCount() {
            return expo().getStore().size();
        }



    }//ModelAdapter




    public View.OnClickListener navigateCell() { return navigateCell; }

    public View.OnClickListener selectCell() { return cellSelect; }


    public View.OnClickListener openCell() { return cellOpen; }


    public View.OnClickListener editCell() { return cellEdit; }


    private final View.OnClickListener navigateCell = v -> {

        String id = v.getContentDescription().toString();
        UniversalModel model = expo().getStore().findModel(id);

        UniversalModel focused = expo().getSelectedModel();

        if (focused == null) {
            expo().setFocus(model.getId(), false);
            speak(model.getSubject());

            expo().redraw(false);

            return;
        }

        if (model.getId() != focused.getId()) {
            expo().setFocus(model.getId(), false);

            speak(model.getSubject());
            expo().redraw(true);

            return;
        }


        String targets = model.getTargets();
        if (targets.isEmpty()) return;

        if (isExpanded(model)) hideTargets(model);
        else showTargets(model);

        expo().getStore().saveLocalModel(expo(), expo().getFolder());
        expo().redraw(true);
    };

    private final View.OnClickListener cellSelect = view -> {
        String id = view.getContentDescription().toString();
        UniversalModel model = expo().getStore().findModel(id);

        if (!expo().getSelected().equals(id)) {
            speak(model.getSubject());
        }

        expo().setFocus(id, false);
    };

    private final View.OnClickListener cellEdit = view -> {
        String id = view.getContentDescription().toString();
        UniversalModel model = expo().getStore().findModel(id);


        UniversalModel focused = expo().getSelectedModel();

        if (focused == null) {
            expo().setFocus(model.getId(), false);
            speak(model.getSubject());

            expo().redraw(false);

            return;
        }

        if (model.getId() != focused.getId()) {
            expo().setFocus(model.getId(), false);

            speak(model.getSubject());
            expo().redraw(true);

            return;
        }

        if (model.getId() == focused.getId()) {

            Resources res = getApplicationContext().getResources();

            String[] array_type = res.getStringArray(R.array.type_speak);
            ArrayList<String> types = new ArrayList<>(Arrays.asList(array_type));


            String[] array_state = res.getStringArray(R.array.state);
            ArrayList<String> states = new ArrayList<>(Arrays.asList(array_state));

            EditorProperties editor = new EditorProperties(expo(), types, states, model);
            editor.show(getSupportFragmentManager(), "");
        }


    };

    private final View.OnClickListener cellOpen = view -> {
        String id = view.getContentDescription().toString();
        UniversalModel model = expo().getStore().findModel(id);

        if (!expo().getSelected().equals(id)) {

            speak(model.getSubject());
            expo().setFocus(id, false);
            return;
        }


        String content = model.getContent();
        if (content.isEmpty()) return;

        // open url
        if (isRemote(content)) {
            Toast.makeText(getApplicationContext(), R.string.action_load, Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(getApplicationContext(), ReportBrowser.class);
            intent.putExtra("title", model.getSubject());
            intent.putExtra("content", model.getContent());

            startActivity(intent);

            return;
        }

        // search content
        {
            if (content.isEmpty()) return;

            Toast.makeText(getApplicationContext(), R.string.action_load, Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(getApplicationContext(), ReportBrowser.class);
            intent.putExtra("title", model.getSubject());
            intent.putExtra("content", "https://duckduckgo.com/search?q=" + model.getSubject() + "&rpl=1&ia=web");

            startActivity(intent);
        }//search
    };

    private boolean isRemote(String value) {

        if (value.startsWith("https://")) return true;
        if (value.startsWith("http://")) return true;

        return false;
    }








    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);

        menu.add(0, v.getId(), 0, getString(R.string.dialog_selected_up));
        menu.add(0, v.getId(), 0, getString(R.string.dialog_selected_down));
    }

    @Override
    public boolean onContextItemSelected(MenuItem item) {

        UniversalModel source = expo.getStore().findModel(expo.getSelected());
        if (source == null) {
            Toast.makeText(getApplicationContext(), getString(R.string.report_select_model), Toast.LENGTH_SHORT).show();
            return false;
        }


        int p0 = findPosition(expo.getSelected());


        if (item.getTitle() == getString(R.string.dialog_selected_up)) {

            int p1 = p0 - 1;
            if (p1 < 0) { return false; }

            UniversalModel older = expo.getStore().getModelAt(p1);
            expo.getStore().swapModel(source, older);
            expo.setSelected(older.getId());

            expo.getStore().saveLocalModel(expo, expo.getFolder());

            expo.redraw(true);
            expo.setFocus(expo.getSelected(), false);
        }

        if (item.getTitle() == getString(R.string.dialog_selected_down)) {

            int p1 = p0 + 1;
            if (p1 > expo.getStore().size() - 1) { return false; }


            UniversalModel younger = expo.getStore().getModelAt(p1);
            expo.getStore().swapModel(source, younger);
            expo.setSelected(younger.getId());

            expo.getStore().saveLocalModel(expo, expo.getFolder());

            expo.redraw(true);
            expo.setFocus(expo.getSelected(), false);
        }

        return true;
    }

    public int findPosition(String id) {
        int found = -1;

        int p = 0;
        for (UniversalModel model : expo.getStore().getModels()) {
            if (model.getId().equals(id)) {

                if (found < 0) { // find first
                    found = p;
                }
            }
            p++;
        }

        return found;
    }





    TextToSpeech tts;
    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS) {
            int result = tts.setLanguage(Locale.GERMAN);

            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Toast.makeText(getApplicationContext(), "error tts", Toast.LENGTH_LONG).show();
            }

        }
    }
    private void speak(String subject) {

        tts.speak(subject, TextToSpeech.QUEUE_FLUSH, null, null);
        //Toast.makeText(getContext(), subject, Toast.LENGTH_SHORT).show();

    }
}
