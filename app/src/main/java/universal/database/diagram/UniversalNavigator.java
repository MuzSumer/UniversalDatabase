package universal.database.diagram;

import android.content.Intent;
import android.content.res.Resources;
import android.graphics.Color;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Arrays;

import universal.database.R;
import universal.database.Welcome;
import universal.database.report.ReportBrowser;
import universal.model.DiagramUtil;
import universal.model.dialog.EditorProperties;
import universal.model.impl.DiagramExpose;
import universal.model.impl.DiagramModel;
import universal.model.impl.DiagramStore;
import universal.model.meta.Store;
import universal.model.meta.UniversalModel;

public class UniversalNavigator extends AppCompatActivity implements ResponsiveModel {

    DiagramExpose expo;
    public DiagramExpose expo() { return expo; }


    DiagramExpose master;
    public DiagramExpose master() { return master; }


    String namespace;
    String folder;

    String title;



    public void submitModel(UniversalModel model) {
        expo().getStore().saveLocalModel(expo(), expo().getFolder());
        expo().redraw(true);

        UniversalModel master = master().getStore().findModel(model.getId());

        if (master != null) {
            expo().getStore().copyModel(model, master);
            master().getStore().saveLocalModel(master(), master().getFolder());
        }
    }

    public void submitNewModel(UniversalModel model) {

        UniversalModel home = null;

        model.setId(master().getStore().getNewId());
        expo().getStore().addModel(model);


        UniversalModel source = expo().getSelectedModel();
        if (source != null) {

            // the source diagram parent
            home = master().getStore().findModel(source.getId());

            // add new target
            String targets = source.getTargets();
            if (targets.isEmpty()) targets = model.getId();
            else targets += "," + model.getId();
            source.setTargets(targets);
        }

        // create a new model for the source diagram
        UniversalModel master = new DiagramModel();
        master.setId(model.getId());

        // copy the new model
        expo().getStore().copyModel(model, master);
        master().getStore().addModel(master);

        // add new target to source diagram
        if (home != null) {
            String targets = home.getTargets();
            if (targets.isEmpty()) targets = model.getId();
            else targets += "," + model.getId();
            home.setTargets(targets);
        }

        // save changes
        master().getStore().saveLocalModel(master(), master().getFolder());
        expo().getStore().saveLocalModel(expo(), expo().getFolder());

        if (source != null) {
            hideTargets(source);
            showTargets(source);
        }

        selectAndFocusCell(model);
        expo().redraw(true);
    }





    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.tab3_navigator_action);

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

        DiagramExpose.UniversalModelAdapter adapter = expo().createAdapter(UniversalNavigator.this, R.layout.diagram_item_section);
        expo().getDiagram().setAdapter(adapter);

    }




    private void createStore() {
        expo = new DiagramExpose(getApplicationContext(), findViewById(R.id.diagram), findViewById(R.id.scroll));

        String ns = "navigator.xml";
        Store store = new DiagramStore(expo(), ns);
        expo().createStore(store, ns, "");

        if (expo().getStore().size() < 0) {
            UniversalModel model = expo().getStore().createDefaultModel("title", "subject");
            model.setSymbol("1");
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





    private void removeChildren(UniversalModel model) {

        String targets = model.getTargets();
        model.setTargets("");


        String[] list = targets.split(",");

        for (String target_id : list) {
            if (!target_id.isEmpty()) {

                UniversalModel target = expo().getStore().findModel(target_id);
                removeChildren(target);


                UniversalModel master = master().getStore().findModel(target_id);

                if (master != null) {
                    master().getStore().removeModel(target_id);
                }

                expo().getStore().removeModel(target_id);
            }//empty
        }//list

        //UniversalModel source = expo().getStore().findSource(model.getId());
        //if (source != null) source.setTargets("");

    }


    private void registerActions() {



        findViewById(R.id.record_add).setOnClickListener(
                v -> {

                    UniversalModel model = new DiagramModel();
                    model.setSymbol("1");
                    model.setTitle("title");
                    model.setSubject("subject");

                    submitNewModel(model);

                    /*
                    Resources res = getApplicationContext().getResources();

                    String[] array_type = res.getStringArray(R.array.type);
                    ArrayList<String> types = new ArrayList<>(Arrays.asList(array_type));


                    String[] array_state = res.getStringArray(R.array.state);
                    ArrayList<String> states = new ArrayList<>(Arrays.asList(array_state));


                    EditorProperties editor = new EditorProperties(expo(), UniversalNavigator.this, types, states, model);
                    editor.show(getSupportFragmentManager(), "");



                    UniversalModel model = expo().getStore().createDefaultModel("Anwendungsgebiet", "Medikament");
                        //expo().getStore().saveLocalModel(expo(), expo().getFolder());

                        expo().setFocus(model.getId(), false);

                        expo().scrollToEnd();
                     */
                }
        );

        findViewById(R.id.record_remove).setOnClickListener(
                v -> {

                    UniversalModel model = expo().getSelectedModel();
                    if (model == null) return;


                    removeChildren(model);

                    UniversalModel source = expo().getStore().findSource(model.getId());
                    if (source != null) {
                        String targets = source.getTargets();

                        String[] list = targets.split(",");
                        targets = "";

                        for (String target_id : list) {
                            if (!target_id.isEmpty()) {
                                if (target_id.equals(model.getId())) {
                                    if (targets.isEmpty()) targets = target_id;
                                    else targets += "," + target_id;
                                }
                            }//empty
                        }//list

                        source.setTargets(targets);

                        UniversalModel master = master().getStore().findModel(source.getId());
                        if (master != null) master.setTargets(targets);
                    }
                    if (!model.getId().equals(expo().getStore().getRootId())) {
                        expo().getStore().removeModel(model.getId());
                        master().getStore().removeModel(model.getId());
                    }




                    expo().getStore().saveLocalModel(expo(), expo().getFolder());
                    master().getStore().saveLocalModel(master(), master().getFolder());

                    expo().redraw(true);

                }
        );


        findViewById(R.id.record_share).setOnClickListener(
                v -> {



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




    private void showTargets(UniversalModel model) {

        int position = 0;

        // find position
        int i = 0;
        for (UniversalModel im : expo().getStore().getModels()) {
            if (im.getId() == model.getId()) position = i+1;
            i++;
        }

        // add target
        String targets = model.getTargets();

        String[] list = targets.split(",");

        for (String target_id : list) {
            if (!target_id.isEmpty()) {
                UniversalModel master = master().getStore().findModel(target_id);

                if (master != null) {
                    UniversalModel newmodel = new DiagramModel();

                    expo().getStore().copyModel(master, newmodel);
                    newmodel.setId(target_id);

                    expo().getStore().insertModel(position++, newmodel);
                }

            }//empty
        }//list

    }

    private void hideTargets(UniversalModel model) {
        String targets = model.getTargets();

        String[] list = targets.split(",");

        for (String target_id : list) {
            if (!target_id.isEmpty()) {


                UniversalModel target = expo().getStore().findModel(target_id);
                if (target != null) {
                    hideTargets(target);

                    //expo().getStore().removeModel(target_id); removes references
                    expo().getStore().getModels().remove(target);
                }

            }//empty
        }//list

        expo().getStore().saveLocalModel(expo(), expo().getFolder());
        expo().redraw(true);
    }






    int more = android.R.drawable.ic_media_play;
    int less = android.R.drawable.ic_media_previous;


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

    public void customizeModelView(RecyclerView.ViewHolder set_mv, UniversalModel model) {

        DiagramExpose.UniversalModelViewHolder mv = (DiagramExpose.UniversalModelViewHolder) set_mv;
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

        //String space = "·".repeat(2*level);
        String space = " ".repeat(2*level);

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


        mv.itemView.setOnClickListener(openCell());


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



    public View.OnClickListener navigateCell() { return cellNavigate; }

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
        //speak(model.getSubject());

        expo().setFocus(model.getId(), false);
        expo().redraw(false);

        scrollToView(model);
    }




    private final View.OnClickListener cellNavigate = v -> {

        String id = v.getContentDescription().toString();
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
            Welcome.speak(model.getSubject());
        }

        expo().setFocus(id, false);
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

            EditorProperties editor = new EditorProperties(expo(), UniversalNavigator.this, types, states, model);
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


        int p0 = findModelPosition(expo.getSelected());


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

    private int findModelPosition(String id) {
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
