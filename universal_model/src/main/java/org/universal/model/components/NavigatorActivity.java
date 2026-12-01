package org.universal.model.components;

import android.content.DialogInterface;
import android.content.res.Resources;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.RecyclerView;

import org.universal.UniversalDiagramUtil;
import org.universal.model.R;
import org.universal.model.components.model.DiagramActivityBase;
import org.universal.model.data.AndroidXMLConnector;
import org.universal.model.dialog.EditorProperties;
import org.universal.model.impl.DiagramExpose;
import org.universal.model.impl.DiagramModel;
import org.universal.model.impl.DiagramStore;
import org.universal.model.meta.UniversalDiagram;
import org.universal.model.meta.UniversalModel;
import org.universal.model.meta.UniversalStore;

import java.util.ArrayList;
import java.util.Arrays;

/**
 * NetworkNavigator shows e sectioned list of models
 */
public class NavigatorActivity extends DiagramActivityBase {

    UniversalDiagram diagram;
    public UniversalDiagram diagram() { return diagram; }


    UniversalDiagram master;
    public UniversalDiagram master() { return master; }


    String namespace;
    String folder;

    String title;



    public void submitModel(UniversalModel model) {
        diagram().getStore().saveModel(diagram());
        diagram().redraw(true);

        UniversalModel master = master().getStore().findModel(model.getId());

        if (master != null) {
            diagram().getStore().copyModel(model, master);
            master().getStore().saveModel(master());
        }
    }

    public void submitNewModel(UniversalModel model) {

        UniversalModel home = null;

        model.setId(master().getStore().getNewId());
        diagram().getStore().addModel(model);


        UniversalModel source = diagram().getSelectedModel();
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
        diagram().getStore().copyModel(model, master);
        master().getStore().addModel(master);

        // add new target to source diagram
        if (home != null) {
            String targets = home.getTargets();
            if (targets.isEmpty()) targets = model.getId();
            else targets += "," + model.getId();
            home.setTargets(targets);
        }

        // save changes
        master().getStore().saveModel(master());
        diagram().getStore().saveModel(diagram());

        if (source != null) {
            hideTargets(source);
            showTargets(source);
        }

        diagram().selectAndFocusModel(model);
        diagram().redraw(true);
    }






    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        namespace = getIntent().getStringExtra("namespace");
        folder = getIntent().getStringExtra("folder");
        title = getIntent().getStringExtra("title");

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            //actionBar.setDisplayHomeAsUpEnabled(true);

            actionBar.setTitle(title);
        }


        View view = getLayoutInflater().inflate(R.layout.um_diagram, null);
        ViewCompat.setOnApplyWindowInsetsListener(view, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        setContentView(view);

        createDiagram(view, folder, namespace, "*", R.layout.um_view_with_section);

        /*
        createStore(view.findViewById(R.id.diagram), view.findViewById(R.id.scroll));

        registerActions(view);


        TextView info = view.findViewById(R.id.textView);
        info.setText(getString(R.string.diagram_notice4));





        LinearLayoutManager manager = new LinearLayoutManager(getApplication());
        diagram().getDiagram().setLayoutManager(manager);


        diagram().getDiagram().setAdapter(
                diagram().createModelAdapter(NavigatorActivity.this, R.layout.um_view_with_section)
        );

         */

    }




    private void createXStore(RecyclerView diagram, NestedScrollView scroll) {
        this.diagram = new DiagramExpose(getApplicationContext(), "*", diagram, scroll);

        String ns = "navigator.xml";
        UniversalStore Store = new DiagramStore(
                new AndroidXMLConnector(diagram().getVersion()),
                diagram(), ns);

        diagram().createStore(Store, ns, "");

        if (diagram().getStore().size() < 0) {
            UniversalModel model = diagram().getStore().createDefaultModel("title", "subject");
            model.setSymbol("1");
            diagram().getStore().saveModel(diagram());
        }

        diagram().getStore().close();



        master = new DiagramExpose(getApplicationContext(), "*", null, null);
        Store = new DiagramStore(
                new AndroidXMLConnector("*"),
                master(), namespace);
        master().createStore(Store, namespace, folder);

        UniversalModel model = master().getRootModel();
        UniversalModel m = diagram().getStore().createDefaultModel("", "");

        diagram().getStore().copyModel(model, m);
        m.setId(model.getId());

        m.setLocation("");
        if (!m.getTargets().isEmpty()) m.setLocation("+");

        diagram().getStore().saveModel(diagram());
    }



    public void performAction(String action) {
        super.performAction(action);

        switch (action) {

            case "add":
                UniversalModel model = new DiagramModel();

                model.setTitle("title");
                model.setSubject("subject");



                model.setSymbol(UniversalDiagramUtil.randomSymbol());

                submitNewModel(model);

                break;

            case "remove":

                AlertDialog.Builder builder = new AlertDialog.Builder(NavigatorActivity.this);

                final TextView notice = new TextView(NavigatorActivity.this);

                String warning = getString(R.string.record_delete_warning);
                notice.setText(warning);
                notice.setPadding(24, 24, 24, 24);

                builder.setView(notice);

                String okay = getString(R.string.dialog_add_confirm);
                builder.setPositiveButton(okay, (dialog, id) -> {

                    dialog.dismiss();

                    UniversalModel selected = diagram().getSelectedModel();
                    if (selected == null) return;

                    diagram().removeTree(selected);

                    selected = master().getStore().findModel(selected.getId());
                    if (selected != null) master().removeTree(selected);


                    diagram().getStore().saveModel(diagram());
                    master().getStore().saveModel(master());

                    diagram().redraw(true);
                });

                String cancel = getString(R.string.dialog_cancel);
                builder.setNegativeButton(cancel, (dialog, id) -> {
                    dialog.cancel();
                });


                AlertDialog dialog = builder.create();

                dialog.setOnShowListener(dialog1 -> {
                    Button negativeButton = ((AlertDialog) dialog1).getButton(DialogInterface.BUTTON_NEGATIVE);
                    Button positiveButton = ((AlertDialog) dialog1).getButton(DialogInterface.BUTTON_POSITIVE);

                    negativeButton.setTextColor(Color.RED);
                    positiveButton.setTextColor(Color.GREEN);

                    negativeButton.invalidate();
                    positiveButton.invalidate();
                });

                dialog.show();

                break;

        }
    }





    public String body() {
        return super.body();
    }




    private void showTargets(UniversalModel model) {

        int position = 0;

        // find position
        int i = 0;
        for (UniversalModel im : diagram().getStore().getModels()) {
            if (im.getId().equals(model.getId())) position = i+1;
            i++;
        }

        // add target
        String targets = model.getTargets();

        String[] list = targets.split(",");

        for (String target_id : list) {
            if (!target_id.isEmpty()) {
                UniversalModel master = master().getStore().findModel(target_id);

                if (master != null) {
                    UniversalModel target = new DiagramModel();

                    diagram().getStore().copyModel(master, target);
                    target.setId(target_id);

                    diagram().getStore().insertModel(position++, target);
                }

            }//empty
        }//list

    }

    private void hideTargets(UniversalModel model) {
        String targets = model.getTargets();

        String[] list = targets.split(",");

        for (String target_id : list) {
            if (!target_id.isEmpty()) {


                UniversalModel target = diagram().getStore().findModel(target_id);
                if (target != null) {
                    hideTargets(target);

                    //expo().getStore().removeModel(target_id); removes references
                    diagram().getStore().getModels().remove(target);
                }

            }//empty
        }//list

        diagram().getStore().saveModel(diagram());
        diagram().redraw(true);
    }






    int more = android.R.drawable.ic_media_play;
    int less = android.R.drawable.arrow_down_float;


    private boolean isExpanded(UniversalModel model) {

        String targets = model.getTargets();

        if (targets.isEmpty()) return false;

        boolean expanded = true;
        String[] list = targets.split(",");

        for (String target_id : list) {
            if (!target_id.isEmpty()) {
                UniversalModel target = diagram().getStore().findModel(target_id);

                if (target == null) expanded = false;
            }//empty
        }//list

        return expanded;
    }

    private int modelLevel(UniversalModel model) {
        int level = 0;

        UniversalModel source = diagram().getStore().findSource(model.getId());

        while (source != null) {
            level++;
            source = diagram().getStore().findSource(source.getId());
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
        UniversalDiagramUtil.loadSymbolAsset(getApplicationContext(), mv.getImage(), model.getSymbol());


    }//custom


    public void editModel(UniversalModel model) {
        Resources res = getResources();

        String[] array_type = res.getStringArray(R.array.states);
        ArrayList<String> types = new ArrayList<>(Arrays.asList(array_type));


        String[] array_state = res.getStringArray(R.array.types);
        ArrayList<String> states = new ArrayList<>(Arrays.asList(array_state));

        EditorProperties editor = new EditorProperties(diagram(), NavigatorActivity.this, model,
                types, states);
        editor.show(getSupportFragmentManager(), "");
    }

    public void openModel(UniversalModel model) {
        super.openModel(model);
        UniversalDiagramUtil.openCell(NavigatorActivity.this, namespace, folder, model.getId());
    }


    private class CellNavigate implements View.OnClickListener {

        @Override
        public void onClick(View v) {
            String id = v.getContentDescription().toString();
            UniversalModel model = diagram().getStore().findModel(id);

            UniversalModel focused = diagram().getSelectedModel();

            if (focused == null) {
                diagram().selectAndFocusModel(model);

                return;
            }

            boolean isFocused = model.getId().equals(focused.getId());

            if (!isFocused) {
                diagram().selectAndFocusModel(model);
                //Welcome.speak(model.getSubject());
                return;
            }


            String targets = model.getTargets();
            if (targets.isEmpty()) return;

            if (isExpanded(model)) hideTargets(model);
            else showTargets(model);

            diagram().getStore().saveModel(diagram());
            diagram().redraw(true);
        }
    }










    private final CellNavigate navigateCell = new CellNavigate();





    public View.OnClickListener navigateCell() { return navigateCell; }




}
