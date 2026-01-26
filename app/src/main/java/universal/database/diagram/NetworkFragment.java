package universal.database.diagram;

import static android.view.View.GONE;

import android.content.Intent;
import android.graphics.Point;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import universal.database.R;
import universal.database.Welcome;
import universal.model.UMDiagramUtil;
import universal.model.components.UMNavigatorActivity;
import universal.model.components.UMNetworkLayout;
import universal.model.components.UMSoftwareDiagram;
import universal.model.components.cell.UMAbstractCell;
import universal.model.components.cell.UMCellNetwork;
import universal.model.dialog.UMEditorCell;
import universal.model.impl.UMDiagramExpose;
import universal.model.impl.UMDiagramStore;
import universal.model.meta.UMCell;
import universal.model.meta.UMDiagram;
import universal.model.meta.UMResponsiveModel;
import universal.model.meta.UMStore;
import universal.model.meta.UMUniversalModel;

/**
 * NetworkDiagram is a cell oriented view of the model
 * with hierarchy functions
 */
public class NetworkFragment extends Fragment implements UMResponsiveModel {


    final static String namespace = "network.xml";

    UMDiagram expo;
    public UMDiagram expo() { return expo; }


    UMNetworkLayout network;



    @RequiresApi(api = Build.VERSION_CODES.Q)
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


        network = new UMNetworkLayout(getContext());
        network.setDiagram(expo(), w, h);


        LinearLayout content = view.findViewById(R.id.record_content);
        content.addView(network);

        return view;
    }

    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        setFocus(null, false);
    }

    private void createStore(RecyclerView diagram, NestedScrollView scroll) {
        expo = new UMDiagramExpose(getContext(), diagram, scroll);

        UMStore UMStore = new UMDiagramStore(expo(), namespace);

        expo().createStore(UMStore, namespace, "");

        // repair navigation
        if (expo().getStore().size() < 1) {
            UMUniversalModel root = expo().getStore().createDefaultModel("root", "Root");
            root.setSymbol(UMDiagramUtil.randomSymbol());

            expo().getStore().saveLocalModel(expo(), expo().getFolder());
        }

    }


    private void performAction(String action) {
        switch (action) {

            case "add":
                UMUniversalModel selected = expo().getSelectedModel();
                if (selected == null) return;

                UMUniversalModel model = expo().getStore().createDefaultModel("node", "Node");

                model.setSymbol(UMDiagramUtil.randomSymbol());


                String targets = selected.getTargets();
                if (targets.isEmpty()) targets = model.getId();
                else targets += "," + model.getId();

                selected.setTargets(targets);

                expo().getStore().saveLocalModel(expo(), expo().getFolder());

                setFocus(selected.getId(), true);


                collapseTargets(selected, null);
                expandTargets(selected);

                break;

            case "remove":
                UMUniversalModel remove = expo().getSelectedModel();
                if (remove == null) return;

                UMCell cell = findCell(remove);

                collapseTargets(remove, null);
                expo().removeTree(remove);

                if (cell != null) network.removeView(cell.getView());

                expo().getStore().saveLocalModel(expo(), expo().getFolder());
                expo().setFocus(null, false);

                break;



            case "share":
                Toast.makeText(getContext(), getString(R.string.report_generation), Toast.LENGTH_SHORT).show();
                Welcome.speak(getString(R.string.report_generation));

                Toast.makeText(getContext(), getString(R.string.action_data_warning), Toast.LENGTH_LONG).show();
                Welcome.say(getString(R.string.action_data_warning));

                Intent share = new Intent(getContext(), NetworkReport.class);
                share.putExtra("namespace", namespace);
                share.putExtra("folder", "");
                share.putExtra("title", "Bestand");

                startActivity(share);


                break;

            case "search":
                Intent intent = new Intent(getActivity(), UMNavigatorActivity.class);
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

    private void registerActions(UMSoftwareDiagram sd) {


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

            String root_id = expo().getStore().getRootId();

            UMUniversalModel root = expo().getStore().findModel(root_id);
            if (root != null) {

                UMCell root_cell = findCell(root);
                if (root_cell == null) {
                    addCell(root);
                }
            }

            redrawCells();

            return;
        }

        expo().setSelected(id);

        UMUniversalModel model = expo().getStore().findModel(id);
        if (model == null) return;

        UMCell cell = findCell(model);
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
            UMCell cell = (UMCellNetwork) network.getChildAt(p);
            cell.redraw();

            UMUniversalModel model = cell.getModel();
            String id = model.getId();


            // app_rbox edge
            boolean isSelected = id.equals(expo().getSelected());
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
    public void submitModel(UMUniversalModel model) {
        expo().getStore().saveLocalModel(expo(), expo().getFolder());
        //expo().redraw(true);

        redrawCells();
    }

    public void submitNewModel(UMUniversalModel model) {
        expo().getStore().addModel(model);
        expo().getStore().saveLocalModel(expo(), expo().getFolder());
        //expo().redraw(true);

        redrawCells();
    }

    @Override
    public void customizeModelView(RecyclerView.ViewHolder mv, UMUniversalModel model) {

    }

    /* --------------------------------windvolt-------------------------------- */


    private void showTargets(UMCell source) {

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

    private void expandTargets(UMUniversalModel source) {

        collapseSiblings(source);

        String targets = source.getTargets();
        String[] list = targets.split(",");

        for (String target_id : list) {
            if (!target_id.isEmpty()) {
                UMUniversalModel target = expo().getStore().findModel(target_id);

                if (target != null) {
                    UMCell tcell = findCell(target);
                    if (tcell == null) {
                        addCell(target);
                    }
                }//target
            }//empty
        }//list


        setFocus(source.getId(), false);
        redrawCells();
    }


    private void collapseElder(UMUniversalModel younger) {
        if (younger == null) return;

        UMUniversalModel elder = expo().getStore().getElderSibling(younger);
        if (elder != null) collapseElder(elder);

        collapseTargets(younger, null);

    }

    private void collapseYounger(UMUniversalModel elder) {
        if (elder == null) return;

        UMUniversalModel younger = expo().getStore().getYoungerSibling(elder);
        if (younger != null) collapseYounger(younger);

        collapseTargets(elder, null);

    }
    private void collapseSiblings(UMUniversalModel source) {
        UMUniversalModel parent = expo().getStore().findSource(source.getId());
        if (parent == null) return;


        UMUniversalModel elder = expo().getStore().getElderSibling(source);
        collapseElder(elder);

        UMUniversalModel younger = expo().getStore().getYoungerSibling(source);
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

    private void collapseTargets(UMUniversalModel source, String exception) {
        String targets = source.getTargets();
        String[] list = targets.split(",");

        for (String target_id : list) {
            if (!target_id.isEmpty()) {
                UMUniversalModel target = expo().getStore().findModel(target_id);

                if (target != null) {

                    if (!target_id.equals(exception)) {
                        UMCell tcell = findCell(target);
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

    public UMCell addCell(UMUniversalModel model) {
        UMCell cell = new UMCellNetwork(expo(), model, 64, 64);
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

    public UMCell findCell(UMUniversalModel model) {
        UMCell found = null;

        String id = model.getId();

        for (int p = 0; p< network.getChildCount(); p++) {
            UMCell cell = (UMAbstractCell) network.getChildAt(p);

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

    public void removeCell(UMUniversalModel model) {
        UMCell cell = findCell(model);

        if (cell != null) {
            network.removeView(cell.getView());
        }
    }

    /* --------------------------------windvolt-------------------------------- */






    private class CellSelect implements View.OnClickListener {

        @Override
        public void onClick(View v) {
            String id = v.getContentDescription().toString();
            UMUniversalModel model = expo().getStore().findModel(id);

            boolean isFocused = id.equals(expo().getSelected());

            if (!isFocused) {
                expo().setFocus(id, true);
                expo().redraw(true);

                redrawCells();
            }

        }
    }//CellSelect
    private class CellNavigate implements View.OnClickListener {

        @Override
        public void onClick(View view) {
            String id = view.getContentDescription().toString();
            UMUniversalModel model = expo().getStore().findModel(id);

            Welcome.speak(model.getSubject());

            boolean isFocused = id.equals(expo().getSelected());

            if (!isFocused) {
                expo().setFocus(id, true);
                expo().redraw(true);

                redrawCells();

                return;
            }

            UMCell cell = findCell(model);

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
            UMUniversalModel model = expo().getStore().findModel(id);


            boolean isFocused = id.equals(expo().getSelected());

            if (!isFocused) {

                expo().setFocus(id, true);
                expo().redraw(true);

                redrawCells();

                return;
            }

            UMEditorCell dialog = new UMEditorCell(expo(), NetworkFragment.this, model);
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
