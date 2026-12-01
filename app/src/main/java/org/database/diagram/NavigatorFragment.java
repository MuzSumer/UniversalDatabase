package org.database.diagram;

import android.content.DialogInterface;
import android.content.res.Resources;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import org.universal.model.components.model.DiagramFragmentBase;
import org.universal.UniversalDiagramUtil;
import org.universal.database.R;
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
public class NavigatorFragment extends DiagramFragmentBase {


    final static String folder = "";
    final static String namespace = "navigator.xml";

    final static String version = "*";

    UniversalDiagram diagram;

    DiagramExpose master;
    public DiagramExpose master() { return master; }




    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {


        View view = getLayoutInflater().inflate(R.layout.um_diagram, null);

        diagram = createDiagram(view, folder, namespace, version, R.layout.um_view_with_section);



        master = new DiagramExpose(getContext(), "*", null, null);

        UniversalStore store = new DiagramStore(new AndroidXMLConnector("*"), master(), "network.xml");
        master().createStore(store, "network.xml", "");

        return view;
    }





    public void submitModel(UniversalModel model) {
        super.submitModel(model);

        UniversalModel master = master().getStore().findModel(model.getId());

        if (master != null) {
            diagram().getStore().copyModel(model, master);
            master().getStore().saveModel(master());
        }
    }

    public void submitNewModel(UniversalModel model) {

        //super.submitNewModel(model);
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

                AlertDialog.Builder builder = new AlertDialog.Builder(getContext());

                final TextView notice = new TextView(getContext());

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





    int more = android.R.drawable.ic_media_play;
    int less = android.R.drawable.arrow_down_float;

    public void customizeModelView(RecyclerView.ViewHolder set_mv, UniversalModel model) {

        super.customizeModelView(set_mv, model);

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
    public void restoreLastState() {
        super.restoreLastState();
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



    public void editModel(UniversalModel model) {
        super.editModel(model);

        Resources res = getContext().getResources();

        String[] array_type = res.getStringArray(R.array.types);
        ArrayList<String> types = new ArrayList<>(Arrays.asList(array_type));


        String[] array_state = res.getStringArray(R.array.states);
        ArrayList<String> states = new ArrayList<>(Arrays.asList(array_state));

        EditorProperties editor = new EditorProperties(diagram(), NavigatorFragment.this, model,
                types, states);
        editor.show(getChildFragmentManager(), "");
    }

    public void openModel(UniversalModel model) {
        super.openModel(model);

        UniversalDiagramUtil.openCell(getActivity(), namespace, folder, model.getId());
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


    private final CellNavigate navigateCell = new CellNavigate();

    public View.OnClickListener navigateCell() { return navigateCell; }


}