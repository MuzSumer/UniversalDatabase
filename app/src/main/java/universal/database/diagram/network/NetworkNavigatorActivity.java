package universal.database.diagram.network;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.res.Resources;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.RequiresApi;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Arrays;

import universal.database.R;
import universal.database.Welcome;
import universal.database.report.ArchiveReport;
import universal.model.DiagramUtil;
import universal.model.dialog.EditorProperties;
import universal.model.impl.DiagramExpose;
import universal.model.impl.DiagramModel;
import universal.model.impl.DiagramStore;
import universal.model.impl.SoftwareDiagram;
import universal.model.meta.Diagram;
import universal.model.meta.ResponsiveModel;
import universal.model.meta.Store;
import universal.model.meta.UniversalModel;

/**
 * NetworkNavigator shows e sectioned list of models
 */
public class NetworkNavigatorActivity extends AppCompatActivity implements ResponsiveModel {

    Diagram expo;
    public Diagram expo() { return expo; }


    Diagram master;
    public Diagram master() { return master; }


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

        expo().selectAndFocusModel(model);
        expo().redraw(true);
    }





    @RequiresApi(api = Build.VERSION_CODES.Q)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_diagram_drawer);

        namespace = getIntent().getStringExtra("namespace");
        folder = getIntent().getStringExtra("folder");
        title = getIntent().getStringExtra("title");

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
        //setContentView(view);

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
                expo().createModelAdapter(NetworkNavigatorActivity.this, R.layout.view_with_section)
        );

    }




    private void createStore(RecyclerView diagram, NestedScrollView scroll) {
        expo = new DiagramExpose(getApplicationContext(), diagram, scroll);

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




    private void registerActions() {



        findViewById(R.id.record_add).setOnClickListener(
                v -> {

                    UniversalModel model = new DiagramModel();

                    model.setTitle("title");
                    model.setSubject("subject");

                    model.setSymbol(DiagramUtil.randomSymbol(1000));

                    submitNewModel(model);
                }
        );

        findViewById(R.id.record_remove).setOnClickListener(
                v -> {

                    UniversalModel model = expo().getSelectedModel();
                    if (model == null) return;

                    expo().removeTree(model);

                    model = master().getStore().findModel(model.getId());
                    if (model != null) master().removeTree(model);


                    expo().getStore().saveLocalModel(expo(), expo().getFolder());
                    master().getStore().saveLocalModel(master(), master().getFolder());

                    expo().redraw(true);

                    /* TODO
                    AlertDialog.Builder builder = new AlertDialog.Builder(new ContextThemeWrapper(getApplicationContext(), androidx.appcompat.R.style.Theme_AppCompat_DayNight_Dialog));
                    //builder = new AlertDialog.Builder(getApplicationContext());

                    final TextView notice = new TextView(getApplicationContext());

                    String warning = getString(R.string.model_delete_warning);
                    notice.setText(warning);
                    notice.setPadding(24, 24, 24, 24);

                    builder.setView(notice);

                    String okay = getString(R.string.dialog_add_confirm);
                    builder.setPositiveButton(okay, (dialog, id) -> {

                        dialog.dismiss();

                        UniversalModel model = expo().getSelectedModel();
                        if (model == null) return;

                        expo().removeTree(model);

                        model = master().getStore().findModel(model.getId());
                        if (model != null) master().removeTree(model);


                        expo().getStore().saveLocalModel(expo(), expo().getFolder());
                        master().getStore().saveLocalModel(master(), master().getFolder());

                        expo().redraw(true);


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
                     */
                });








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




    private void registerActions(SoftwareDiagram sd) {


        sd.addL("share", android.R.drawable.ic_input_get);
        sd.addL("search", android.R.drawable.ic_dialog_email);

        sd.addR("remove", android.R.drawable.ic_delete);
        sd.addR("add", android.R.drawable.ic_input_add);

        sd.bindClick(sd_action);
    }
    private View.OnClickListener sd_action = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            String action = v.getContentDescription().toString();


            switch (action) {

                case "add":
                    UniversalModel model = new DiagramModel();

                    model.setTitle("title");
                    model.setSubject("subject");



                    model.setSymbol(DiagramUtil.randomSymbol(1000));

                    submitNewModel(model);

                    break;

                case "remove":

                    AlertDialog.Builder builder = new AlertDialog.Builder(getApplicationContext());

                    final TextView notice = new TextView(getApplicationContext());

                    String warning = getString(R.string.record_delete_warning);
                    notice.setText(warning);
                    notice.setPadding(24, 24, 24, 24);

                    builder.setView(notice);

                    String okay = getString(R.string.dialog_add_confirm);
                    builder.setPositiveButton(okay, (dialog, id) -> {

                        dialog.dismiss();

                        UniversalModel selected = expo().getSelectedModel();
                        if (selected == null) return;

                        expo().removeTree(selected);

                        selected = master().getStore().findModel(selected.getId());
                        if (selected != null) master().removeTree(selected);


                        expo().getStore().saveLocalModel(expo(), expo().getFolder());
                        master().getStore().saveLocalModel(master(), master().getFolder());

                        expo().redraw(true);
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



                case "share":
                    Toast.makeText(getApplicationContext(), getString(R.string.report_generation), Toast.LENGTH_SHORT).show();
                    Welcome.speak(getString(R.string.report_generation));

                    Toast.makeText(getApplicationContext(), getString(R.string.action_data_warning), Toast.LENGTH_LONG).show();
                    Welcome.speak(getString(R.string.action_data_warning));

                    Intent share = new Intent(getApplicationContext(), ArchiveReport.class);
                    share.putExtra("namespace", namespace);

                    getApplicationContext().startActivity(share);

                    break;

                case "search":
                    Toast.makeText(getApplicationContext(), getString(R.string.action_data_warning), Toast.LENGTH_LONG).show();
                    Welcome.speak(getString(R.string.action_data_warning));

                    Intent search = new Intent(Intent.ACTION_SEND);
                    search.setType("text/html");
                    //intent.putExtra(Intent.EXTRA_EMAIL, "");
                    search.putExtra(Intent.EXTRA_SUBJECT, "Bestand");
                    search.putExtra(Intent.EXTRA_TEXT, body());

                    startActivity(Intent.createChooser(search, "Send Email"));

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




    private void showTargets(UniversalModel model) {

        int position = 0;

        // find position
        int i = 0;
        for (UniversalModel im : expo().getStore().getModels()) {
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

                    expo().getStore().copyModel(master, target);
                    target.setId(target_id);

                    expo().getStore().insertModel(position++, target);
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
    int less = android.R.drawable.arrow_down_float;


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







    private class CellNavigate implements View.OnClickListener {

        @Override
        public void onClick(View v) {
            String id = v.getContentDescription().toString();
            UniversalModel model = expo().getStore().findModel(id);

            UniversalModel focused = expo().getSelectedModel();

            if (focused == null) {
                expo().selectAndFocusModel(model);

                return;
            }

            boolean isFocused = model.getId().equals(focused.getId());

            if (!isFocused) {
                expo().selectAndFocusModel(model);
                Welcome.speak(model.getSubject());
                return;
            }


            String targets = model.getTargets();
            if (targets.isEmpty()) return;

            if (isExpanded(model)) hideTargets(model);
            else showTargets(model);

            expo().getStore().saveLocalModel(expo(), expo().getFolder());
            expo().redraw(true);
        }
    }
    private class CellSelect implements View.OnClickListener {

        @Override
        public void onClick(View v) {
            String id = v.getContentDescription().toString();
            UniversalModel model = expo().getStore().findModel(id);

            boolean focused = id.equals(expo().getSelected());


            if (!focused) {

                expo().selectAndFocusModel(model);
                Welcome.speak(model.getSubject());
            }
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

            EditorProperties editor = new EditorProperties(expo(), NetworkNavigatorActivity.this, types, states, model);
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

                return;
            }



            DiagramUtil.openCell(NetworkNavigatorActivity.this, namespace, folder, id);

        }
    }








    private final CellSelect selectCell = new CellSelect();
    private final CellEdit editCell = new CellEdit();
    private final CellOpen openCell = new CellOpen();
    private final CellNavigate navigateCell = new CellNavigate();





    public View.OnClickListener navigateCell() { return navigateCell; }
    public View.OnClickListener selectCell() { return selectCell; }
    public View.OnClickListener openCell() { return openCell; }
    public View.OnClickListener editCell() { return editCell; }



}
