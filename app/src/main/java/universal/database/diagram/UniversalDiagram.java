package universal.database.diagram;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.res.Resources;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;

import universal.database.R;
import universal.database.Welcome;
import universal.database.report.ReportBrowser;
import universal.model.DiagramUtil;
import universal.model.dialog.EditorProperties;
import universal.model.dialog.RemoveMany;
import universal.model.impl.DiagramExpose;
import universal.model.impl.DiagramStore;
import universal.model.meta.Store;
import universal.model.meta.UniversalModel;

public class UniversalDiagram extends AppCompatActivity implements ResponsiveModel {

    DiagramExpose expo;
    public DiagramExpose expo() { return expo; }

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

        LinearLayoutManager manager = new LinearLayoutManager(getApplication());
        expo().getDiagram().setLayoutManager(manager);

        ModelAdapter adapter = new ModelAdapter();

        // sort adapater ?

        expo().getDiagram().setAdapter(adapter);
    }




    private void createStore() {
        expo = new DiagramExpose(getApplicationContext(), findViewById(R.id.diagram), findViewById(R.id.scroll));

        Store store = new DiagramStore(expo(), namespace);
        expo().createStore(store, namespace, folder);

        if (expo().getStore().size() < 0) {
            UniversalModel model = expo().getStore().createDefaultModel("title", "subject");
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


                    EditorProperties editor = new EditorProperties(expo(), UniversalDiagram.this, types, states, model);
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


    public void customizeModelView(DiagramExpose.UniversalModelViewHolder mv, UniversalModel model) {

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

        unregisterForContextMenu(mv.getImage());
        if (focused != null) if (model.getId() == focused.getId()) registerForContextMenu(mv.getImage());

    }//custom



    class ModelAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

        int item_layout = R.layout.diagram_item_content;

        @RequiresApi(api = Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
        @SuppressLint("UseCompatLoadingForDrawables")
        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
            UniversalModel model = expo().getStore().getModelAt(position);
            String id = model.getId();

            DiagramExpose.UniversalModelViewHolder mv = (DiagramExpose.UniversalModelViewHolder) holder;

            expo().writeModelToView(mv, model);

            customizeModelView(mv, model);
        }


        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return expo().createViewHolder(
                    LayoutInflater.from(expo().getContext()).inflate(item_layout, parent, false)
            );
        }

        @Override
        public int getItemCount() {
            return expo().getStore().size();
        }



    }//ModelAdapter






    public View.OnClickListener selectCell() { return cellSelect; }


    public View.OnClickListener openCell() { return cellOpen; }


    public View.OnClickListener editCell() { return cellEdit; }




    public void scrollToView(UniversalModel model) {
        for (int p=0; p<expo().getDiagram().getChildCount(); p++) {

            View view = expo().getDiagram().getChildAt(p);
            String id = view.getContentDescription().toString();

            if (id == model.getId()) {
                expo().scrollToView(view);
            }
        }
    }

    private void selectAndFocusCell(UniversalModel model) {

        Welcome.speak(model.getSubject());

        expo().setFocus(model.getId(), false);
        expo().redraw(false);

        scrollToView(model);
    }




    private final View.OnClickListener cellSelect = view -> {
        String id = view.getContentDescription().toString();
        UniversalModel model = expo().getStore().findModel(id);

        if (!expo().getSelected().equals(id)) {
            selectAndFocusCell(model);
        }

    };

    private final View.OnClickListener cellEdit = view -> {
        String id = view.getContentDescription().toString();
        UniversalModel model = expo().getStore().findModel(id);


        UniversalModel focused = expo().getSelectedModel();

        if (focused == null) {
            selectAndFocusCell(model);

            return;
        }

        if (model.getId() != focused.getId()) {
            selectAndFocusCell(model);

            return;
        }

        if (model.getId() == focused.getId()) {

            Resources res = getApplicationContext().getResources();

            String[] array_type = res.getStringArray(R.array.type_speak);
            ArrayList<String> types = new ArrayList<>(Arrays.asList(array_type));


            String[] array_state = res.getStringArray(R.array.state);
            ArrayList<String> states = new ArrayList<>(Arrays.asList(array_state));

            EditorProperties editor = new EditorProperties(expo(), UniversalDiagram.this, types, states, model);
            editor.show(getSupportFragmentManager(), "");
        }


    };

    private final View.OnClickListener cellOpen = view -> {
        String id = view.getContentDescription().toString();
        UniversalModel model = expo().getStore().findModel(id);

        if (!expo().getSelected().equals(id)) {

            selectAndFocusCell(model);

            return;
        }


        String content = model.getContent();
        if (content.isEmpty()) return;

        // open url
        if (DiagramUtil.isRemote(content)) {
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


}
