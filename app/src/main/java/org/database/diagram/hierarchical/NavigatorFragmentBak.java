package org.database.diagram.hierarchical;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.res.Resources;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AlertDialog;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.universal.UniversalDiagramUtil;
import org.universal.database.R;
import org.universal.model.components.Report;
import org.universal.model.data.AndroidXMLConnector;
import org.universal.model.dialog.EditorProperties;
import org.universal.model.dialog.Voice;
import org.universal.model.impl.DiagramExpose;
import org.universal.model.impl.DiagramModel;
import org.universal.model.impl.DiagramStore;
import org.universal.model.meta.ResponsiveModel;
import org.universal.model.meta.UniversalDiagram;
import org.universal.model.meta.UniversalModel;
import org.universal.model.meta.UniversalStore;

import java.util.ArrayList;
import java.util.Arrays;


/**
 * NetworkNavigator shows e sectioned list of models
 */
public class NavigatorFragmentBak extends Fragment implements ResponsiveModel {


    final static String namespace = "navigator.xml";

    UniversalDiagram diagram;
    public UniversalDiagram diagram() { return diagram; }


    DiagramExpose master;
    public DiagramExpose master() { return master; }




    @RequiresApi(api = Build.VERSION_CODES.Q)
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {


        View view = getLayoutInflater().inflate(R.layout.um_diagram, null);

        createStore(view.findViewById(R.id.diagram), view.findViewById(R.id.scroll));

        registerActions(view);

        TextView info = view.findViewById(R.id.textView);
        info.setText(getString(R.string.diagram_notice4));

        LinearLayoutManager manager = new LinearLayoutManager(getActivity());
        diagram().getDiagram().setLayoutManager(manager);


        diagram().getDiagram().setAdapter(
                diagram().createModelAdapter(NavigatorFragmentBak.this, R.layout.um_view_with_section)
        );

        return view;
    }


    private void createStore(RecyclerView diagram, NestedScrollView scroll) {
        this.diagram = new DiagramExpose(getContext(), "*", diagram, scroll);

        UniversalStore store = new DiagramStore(new AndroidXMLConnector("*"), diagram(), namespace);

        diagram().createStore(store, namespace, "");

        diagram().getStore().close();



        master = new DiagramExpose(getContext(), "*", null, null);

        UniversalStore store1 = new DiagramStore(new AndroidXMLConnector("*"), master, "network.xml");
        master().createStore(store1, "network.xml", "");

        UniversalModel master = master().getStore().findModel(diagram().getStore().getRootId());

        if (master != null) {
            UniversalModel root = new DiagramModel();

            diagram().getStore().copyModel(master, root);
            root.setId(master.getId());

            diagram().getStore().addModel(root);
        }

        diagram().getStore().saveModel(diagram());
    }

    @Override
    public void submitModel(UniversalModel model) {
        diagram().getStore().saveModel(diagram());
        diagram().redraw(true);

        UniversalModel master = master().getStore().findModel(model.getId());

        if (master != null) {
            diagram().getStore().copyModel(model, master);
            master().getStore().saveModel(master());
        }
    }

    @Override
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

    private String body() {

        String body = "<username>\n\n";

        for (UniversalModel model : diagram().getStore().getModels()) {

            //long restdays = ReportsUtil.restdays(model, expo.getStore().today());

            body = body.concat("\n" + model.getSubject());


        }
        return body;
    }


    private void performAction(String action) {
        switch (action) {

            case "add":

                // dont set id here
                UniversalModel model = new DiagramModel();

                model.setTitle("title");
                model.setSubject("subject");



                model.setSymbol(UniversalDiagramUtil.randomSymbol());

                submitNewModel(model);

                break;

            case "remove":

                AlertDialog.Builder builder = new AlertDialog.Builder(getContext());

                final TextView notice = new TextView(getContext());

                String warning = getString(org.universal.model.R.string.dialog_action_delete);
                notice.setText(warning);
                notice.setPadding(24, 24, 24, 24);

                builder.setView(notice);

                String okay = getString(org.universal.model.R.string.dialog_action_add_confirm);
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

                String cancel = getString(R.string.dialog_action_cancel);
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
                Toast.makeText(getContext(), getString(R.string.report_generation), Toast.LENGTH_SHORT).show();
                Voice.speak(getString(R.string.report_generation));

                Toast.makeText(getContext(), getString(R.string.report_action_data_warning), Toast.LENGTH_LONG).show();
                Voice.say(getString(R.string.report_action_data_warning));

                Intent share = new Intent(getContext(), Report.class);
                share.putExtra("namespace", diagram().getStore().getNamespace());
                share.putExtra("folder", diagram().getFolder());
                share.putExtra("version", diagram().getVersion());
                share.putExtra("title", "Netzerk");
                share.putExtra("name", getString(R.string.app_name));


                startActivity(share);

                break;

            case "search":
                Toast.makeText(getContext(), getString(R.string.report_action_data_warning), Toast.LENGTH_LONG).show();
                Voice.say(getString(R.string.report_action_data_warning));

                Intent search = new Intent(Intent.ACTION_SEND);
                search.setType("text/html");
                //intent.putExtra(Intent.EXTRA_EMAIL, "");
                search.putExtra(Intent.EXTRA_SUBJECT, "Bestand");
                search.putExtra(Intent.EXTRA_TEXT, body());

                startActivity(Intent.createChooser(search, "Send Email"));

                break;
        }
    }

    private void registerActions(View view) {


        view.findViewById(R.id.record_add).setOnClickListener(
                v -> { performAction("add"); }
        );

        view.findViewById(R.id.record_remove).setOnClickListener(
                v -> { performAction("remove"); }
        );


        view.findViewById(R.id.record_share).setOnClickListener(
                v -> { performAction("share"); }
        );


        view.findViewById(R.id.record_search).setOnClickListener(
                v -> { performAction("search");}
        );
    }

    private View.OnClickListener sd_action = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            String action = v.getContentDescription().toString();

            performAction(action);
        }
    };



    int more = android.R.drawable.ic_media_play;
    int less = android.R.drawable.arrow_down_float;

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

            mv.getSubject().setTooltipText(model.getId());

        }//subject

        {
            mv.getTags().setTextColor(Color.GRAY);
            //mv.getTags().setTextColor(getColor(getContext(), android.R.color.system_primary_light));

            //mv.getTags().setText(model.getTags());
        }//tags




        // model editor
        mv.getImage().setOnClickListener(editCell());
        UniversalDiagramUtil.loadSymbolAsset(getContext(), mv.getImage(), model.getSymbol());

    }//custom




    @Override
    public void onCreateContextMenu(@NonNull ContextMenu menu, @NonNull View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);

        menu.add(0, v.getId(), 0, getString(org.universal.model.R.string.diagram_selected_up));
        menu.add(0, v.getId(), 0, getString(org.universal.model.R.string.diagram_selected_up));
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {

        UniversalModel source = diagram.getStore().findModel(diagram.getSelected());
        if (source == null) {
            Toast.makeText(getContext(), getString(org.universal.model.R.string.diagram_select_one), Toast.LENGTH_SHORT).show();
            return false;
        }


        int p0 = findPosition(diagram.getSelected());


        if (item.getTitle() == getString(org.universal.model.R.string.diagram_selected_up)) {

            int p1 = p0 - 1;
            if (p1 < 0) { return false; }

            UniversalModel older = diagram.getStore().getModelAt(p1);
            diagram.getStore().swapModel(source, older);
            diagram.setSelected(older.getId());

            diagram.getStore().saveModel(diagram);

            diagram.redraw(true);
            diagram.setFocus(diagram.getSelected(), false);
        }

        if (item.getTitle() == getString(org.universal.model.R.string.diagram_selected_down)) {

            int p1 = p0 + 1;
            if (p1 > diagram.getStore().size() - 1) { return false; }


            UniversalModel younger = diagram.getStore().getModelAt(p1);
            diagram.getStore().swapModel(source, younger);
            diagram.setSelected(younger.getId());

            diagram.getStore().saveModel(diagram);

            diagram.redraw(true);
            diagram.setFocus(diagram.getSelected(), false);
        }

        return true;
    }

    public int findPosition(String id) {
        int found = -1;

        int p = 0;
        for (UniversalModel model : diagram.getStore().getModels()) {
            if (model.getId().equals(id)) {

                if (found < 0) { // find first
                    found = p;
                }
            }
            p++;
        }

        return found;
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
                    UniversalModel newmodel = new DiagramModel();

                    diagram().getStore().copyModel(master, newmodel);
                    newmodel.setId(target_id);

                    diagram().getStore().insertModel(position++, newmodel);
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




    @Override
    public void restoreLastState() {

    }

    @Override
    public void manage() {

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
    private class CellSelect implements View.OnClickListener {

        @Override
        public void onClick(View v) {
            String id = v.getContentDescription().toString();
            UniversalModel model = diagram().getStore().findModel(id);


            boolean focused = id.equals(diagram().getSelected());

            diagram().setFocus(id, false);

            if (!focused) {

                diagram().selectAndFocusModel(model);
                Voice.speak(model.getSubject());
            }
        }
    }
    private class CellEdit implements View.OnClickListener {

        @Override
        public void onClick(View v) {
            String id = v.getContentDescription().toString();
            UniversalModel model = diagram().getStore().findModel(id);



            UniversalModel focused = diagram().getSelectedModel();

            if (focused == null) {
                diagram().setFocus(model.getId(), false);
                diagram().redraw(false);
                Voice.speak(model.getSubject());
                return;
            }

            boolean isFocused = model.getId().equals(focused.getId());


            if (!isFocused) {
                diagram().setFocus(model.getId(), false);
                diagram().redraw(true);
                Voice.speak(model.getSubject());
                return;
            }


            Resources res = getContext().getResources();

            String[] array_type = res.getStringArray(R.array.app_types);
            ArrayList<String> types = new ArrayList<>(Arrays.asList(array_type));


            String[] array_state = res.getStringArray(R.array.app_states);
            ArrayList<String> states = new ArrayList<>(Arrays.asList(array_state));

            EditorProperties editor = new EditorProperties(diagram(), NavigatorFragmentBak.this, model,
                    types, states);
            editor.show(getChildFragmentManager(), "");
        }
    }
    private class CellOpen implements View.OnClickListener {

        @Override
        public void onClick(View v) {
            String id = v.getContentDescription().toString();
            UniversalModel model = diagram().getStore().findModel(id);

            if (!diagram().getSelected().equals(id)) {

                diagram().setFocus(id, false);

                Voice.speak(model.getSubject());
                return;
            }


            //super.openModel(model);
            UniversalDiagramUtil.openCell(getActivity(), "", namespace, "*", id);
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