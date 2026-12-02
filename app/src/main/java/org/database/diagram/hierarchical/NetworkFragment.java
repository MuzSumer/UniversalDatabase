package org.database.diagram.hierarchical;

import static android.view.View.GONE;

import android.content.Intent;
import android.graphics.Point;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import org.database.diagram.editors.NavigatorActivity;
import org.universal.UniversalDiagramUtil;
import org.universal.database.R;


import org.universal.model.components.NetworkLayout;
import org.universal.model.components.SoftwareDiagram;
import org.universal.model.data.AndroidXMLConnector;
import org.universal.model.dialog.Voice;
import org.universal.model.view.AbstractCell;
import org.universal.model.view.CellNetwork;
import org.universal.model.dialog.EditorCell;
import org.universal.model.impl.DiagramExpose;
import org.universal.model.impl.DiagramStore;
import org.universal.model.meta.UniversalCell;
import org.universal.model.meta.UniversalDiagram;
import org.universal.model.meta.ResponsiveModel;
import org.universal.model.meta.UniversalStore;
import org.universal.model.meta.UniversalModel;

/**
 * NetworkDiagram is a cell oriented view of the model
 * with hierarchy functions
 */
public class NetworkFragment extends Fragment implements ResponsiveModel {


    final static String namespace = "network.xml";

    UniversalDiagram diagram;
    public UniversalDiagram diagram() { return diagram; }


    NetworkLayout network;



    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.um_diagram_light, container, false);

        createStore(null, null);


        registerActions(view);

        TextView info = view.findViewById(R.id.textView);
        info.setText(getString(R.string.diagram_notice3));




        Point displaySize = new Point();
        getActivity().getWindowManager().getDefaultDisplay().getRealSize(displaySize);

        int w = displaySize.x;
        int h = displaySize.y;


        network = new NetworkLayout(getContext());
        network.setDiagram(diagram(), w, h);


        LinearLayout content = view.findViewById(R.id.record_content);
        content.addView(network);

        return view;
    }

    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        setFocus(null, false);
    }

    private void createStore(RecyclerView diagram, NestedScrollView scroll) {
        this.diagram = new DiagramExpose(getContext(), "*", diagram, scroll);

        UniversalStore store = new DiagramStore(new AndroidXMLConnector("*"), diagram(), namespace);

        diagram().createStore(store, namespace, "");

        // repair navigation
        if (diagram().getStore().size() < 1) {
            UniversalModel root = diagram().getStore().createDefaultModel("root", "Root");
            root.setSymbol(UniversalDiagramUtil.randomSymbol());

            diagram().getStore().saveModel(diagram());
        }

    }


    private void performAction(String action) {
        switch (action) {

            case "add":
                UniversalModel selected = diagram().getSelectedModel();
                if (selected == null) return;

                UniversalModel model = diagram().getStore().createDefaultModel("node", "Node");

                model.setSymbol(UniversalDiagramUtil.randomSymbol());


                String targets = selected.getTargets();
                if (targets.isEmpty()) targets = model.getId();
                else targets += "," + model.getId();

                selected.setTargets(targets);

                diagram().getStore().saveModel(diagram());

                setFocus(selected.getId(), true);


                collapseTargets(selected, null);
                expandTargets(selected);

                break;

            case "remove":
                UniversalModel remove = diagram().getSelectedModel();
                if (remove == null) return;

                UniversalCell cell = findCell(remove);

                collapseTargets(remove, null);
                diagram().removeTree(remove);

                if (cell != null) network.removeView(cell.getView());

                diagram().getStore().saveModel(diagram());
                diagram().setFocus(null, false);

                break;



            case "share":
                Toast.makeText(getContext(), getString(R.string.report_generation), Toast.LENGTH_SHORT).show();
                Voice.speak(getString(R.string.report_generation));

                Toast.makeText(getContext(), getString(R.string.action_data_warning), Toast.LENGTH_LONG).show();
                Voice.say(getString(R.string.action_data_warning));

                Intent share = new Intent(getContext(), NetworkReport.class);
                share.putExtra("namespace", namespace);
                share.putExtra("folder", "");
                share.putExtra("title", "Bestand");

                startActivity(share);


                break;

            case "search":
                Intent intent = new Intent(getActivity(), NavigatorActivity.class);
                intent.putExtra("namespace", "network.xml");
                intent.putExtra("folder", "");
                intent.putExtra("title", "network");
                //intent.putExtra("id", id);

                startActivity(intent);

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

    private void registerActions(SoftwareDiagram sd) {


        sd.addL("share", android.R.drawable.ic_menu_sort_by_size);
        sd.addL("search", android.R.drawable.ic_menu_share);


        sd.addR("remove", android.R.drawable.ic_delete);
        sd.addR("add", android.R.drawable.ic_input_add);

        sd.bindActions(sd_action);
    }
    private View.OnClickListener sd_action = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            String action = v.getContentDescription().toString();

            performAction(action);
        }
    };






    public void setFocus(String id, boolean expand) {

        if (id == null) { // initilaize diagram

            String root_id = diagram().getStore().getRootId();

            UniversalModel root = diagram().getStore().findModel(root_id);
            if (root != null) {

                UniversalCell root_cell = findCell(root);
                if (root_cell == null) {
                    addCell(root);
                }
            }

            redrawCells();

            return;
        }

        diagram().setSelected(id);

        UniversalModel model = diagram().getStore().findModel(id);
        if (model == null) return;

        UniversalCell cell = findCell(model);
        if (cell == null) {
            cell = addCell(model);
        }



        if (expand) {
            showTargets(cell);
        }


        redrawCells();
    }




    private void redrawCells() {

        // refresh cells
        for (int p = 0; p< network.getChildCount(); p++) {
            UniversalCell cell = (CellNetwork) network.getChildAt(p);
            cell.redraw();

            UniversalModel model = cell.getModel();
            String id = model.getId();


            // app_rbox edge
            boolean isSelected = id.equals(diagram().getSelected());
            cell.setSelected(isSelected);


            /*
            // add markers
            boolean noTargets = model.getTargets().isEmpty();
            if (!noTargets) {
                cell.getView().post(() -> {
                    // blue dot
                    Drawable blue = getContext().getDrawable(R.drawable.item_dot_blue);
                    int t = 23;
                    int il = cell.getView().getWidth() - 23;

                    DiagramUtil.setDBounds(blue, 11, il, t);

                    cell.getView().getOverlay().add(blue);
                });
            }
             */





        }//next
    }
    public void submitModel(UniversalModel model) {
        diagram().getStore().saveModel(diagram());
        //expo().redraw(true);

        redrawCells();
    }

    public void submitNewModel(UniversalModel model) {
        diagram().getStore().addModel(model);
        diagram().getStore().saveModel(diagram());
        //expo().redraw(true);

        redrawCells();
    }

    @Override
    public void customizeModelView(RecyclerView.ViewHolder mv, UniversalModel model) {

    }


    @Override
    public void restoreLastState() {

    }

    @Override
    public void manage() {

    }


    /* --------------------------------windvolt-------------------------------- */


    private void showTargets(UniversalCell source) {

        switch (source.getTargetState()) {

            case 0:
                expandTargets(source.getModel());
                source.setTargetState(1);
                break;

            case 1:
                collapseTargets(source.getModel(), null);
                source.setTargetState(0);

            default:
                break;

        }

    }

    private void expandTargets(UniversalModel source) {

        collapseSiblings(source);

        String targets = source.getTargets();
        String[] list = targets.split(",");

        for (String target_id : list) {
            if (!target_id.isEmpty()) {
                UniversalModel target = diagram().getStore().findModel(target_id);

                if (target != null) {
                    UniversalCell tcell = findCell(target);
                    if (tcell == null) {
                        addCell(target);
                    }
                }//target
            }//empty
        }//list


        setFocus(source.getId(), false);
        redrawCells();
    }


    private void collapseElder(UniversalModel younger) {
        if (younger == null) return;

        UniversalModel elder = diagram().getStore().getElderSibling(younger);
        if (elder != null) collapseElder(elder);

        collapseTargets(younger, null);

    }

    private void collapseYounger(UniversalModel elder) {
        if (elder == null) return;

        UniversalModel younger = diagram().getStore().getYoungerSibling(elder);
        if (younger != null) collapseYounger(younger);

        collapseTargets(elder, null);

    }
    private void collapseSiblings(UniversalModel source) {
        UniversalModel parent = diagram().getStore().findSource(source.getId());
        if (parent == null) return;


        UniversalModel elder = diagram().getStore().getElderSibling(source);
        collapseElder(elder);

        UniversalModel younger = diagram().getStore().getYoungerSibling(source);
        collapseYounger(younger);


        /*
        collapseTargets(parent, source.getId());

        String targets = parent.getTargets();
        String[] list = targets.split(",");

        for (String target_id : list) {
            if (!target_id.isEmpty()) {
                if (!target_id.equals(source.getId())) {
                    UMUniversalModel target = expo().getStore().findModel(target_id);

                    if (target != null) {
                        collapseTargets(target, null);
                    }//target
                }
            }//empty
        }//list
         */
    }

    private void collapseTargets(UniversalModel source, String exception) {
        String targets = source.getTargets();
        String[] list = targets.split(",");

        for (String target_id : list) {
            if (!target_id.isEmpty()) {
                UniversalModel target = diagram().getStore().findModel(target_id);

                if (target != null) {

                    if (!target_id.equals(exception)) {
                        UniversalCell tcell = findCell(target);
                        if (tcell != null) {

                            collapseTargets(target, exception);

                            removeCell(target);
                        }//cell
                    }//exception
                }//target
            }//empty
        }//list

        redrawCells();
    }


    /* --------------------------------windvolt-------------------------------- */

    public UniversalCell addCell(UniversalModel model) {
        UniversalCell cell = new CellNetwork(diagram(), model, 80, 80);
        network.addView(cell.getView());

        cell.getTitle().setContentDescription(model.getId());
        cell.getTitle().setOnClickListener(editCell());
        cell.getTitle().setVisibility(GONE);

        cell.getSubject().setContentDescription(model.getId());
        cell.getSubject().setOnClickListener(editCell());

        cell.getImage().setContentDescription(model.getId());
        cell.getImage().setOnClickListener(navigateCell());

        return cell;
    }

    public UniversalCell findCell(UniversalModel model) {
        UniversalCell found = null;

        String id = model.getId();

        for (int p = 0; p< network.getChildCount(); p++) {
            UniversalCell cell = (AbstractCell) network.getChildAt(p);

            if (id.equals(cell.getModel().getId())) {

                if (found == null) { // first hit
                    found = cell;

                } else {
                    // id not unique detected

                    found = cell;
                }
            }

        }//next

        return found;
    }

    public void removeCell(UniversalModel model) {
        UniversalCell cell = findCell(model);

        if (cell != null) {
            network.removeView(cell.getView());
        }
    }

    /* --------------------------------windvolt-------------------------------- */






    private class CellSelect implements View.OnClickListener {

        @Override
        public void onClick(View v) {
            String id = v.getContentDescription().toString();
            UniversalModel model = diagram().getStore().findModel(id);

            boolean isFocused = id.equals(diagram().getSelected());

            if (!isFocused) {
                diagram().setFocus(id, true);
                diagram().redraw(true);

                redrawCells();
            }

        }
    }//CellSelect
    private class CellNavigate implements View.OnClickListener {

        @Override
        public void onClick(View view) {
            String id = view.getContentDescription().toString();
            UniversalModel model = diagram().getStore().findModel(id);

            Voice.speak(model.getSubject());

            boolean isFocused = id.equals(diagram().getSelected());

            if (!isFocused) {
                diagram().setFocus(id, true);
                diagram().redraw(true);

                redrawCells();

                return;
            }

            UniversalCell cell = findCell(model);

            if (cell.getTargetState() == 0) { // hidden
                expandTargets(model);
                cell.setTargetState(1);
            } else {
                collapseTargets(model, null);
                cell.setTargetState(0);
            }
        }
    }//SetFocus
    private class CellEdit implements View.OnClickListener {

        @Override
        public void onClick(View view) {
            String id = view.getContentDescription().toString();
            UniversalModel model = diagram().getStore().findModel(id);


            boolean isFocused = id.equals(diagram().getSelected());

            if (!isFocused) {

                diagram().setFocus(id, true);
                diagram().redraw(true);

                redrawCells();

                return;
            }

            EditorCell dialog = new EditorCell(diagram(), NetworkFragment.this, model);
            dialog.show(getChildFragmentManager(), "cell");

        }
    }//cellEdit




    public View.OnClickListener navigateCell() { return navigateCell; }
    public View.OnClickListener selectCell() { return selectCell; }
    public View.OnClickListener editCell() { return editCell; }

    private final CellSelect selectCell = new CellSelect();
    private final CellNavigate navigateCell = new CellNavigate();
    private final CellEdit editCell = new CellEdit();

    /* --------------------------------windvolt-------------------------------- */



}
