package universal.database.diagram.network;

import static android.view.View.GONE;

import android.content.Intent;
import android.graphics.Point;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import universal.database.R;
import universal.database.Welcome;
import universal.model.meta.ResponsiveModel;
import universal.database.diagram.network.cell.AbstractCell;
import universal.database.diagram.network.cell.CellNetwork;
import universal.model.DiagramUtil;
import universal.model.dialog.EditorCell;
import universal.model.impl.DiagramExpose;
import universal.model.impl.DiagramStore;
import universal.model.meta.Cell;
import universal.model.meta.Diagram;
import universal.model.meta.Store;
import universal.model.meta.UniversalModel;

/**
 * NetworkDiagram is a cell oriented view of the model
 * with hierarchy functions
 */
public class NetworkDiagramFragment extends Fragment implements ResponsiveModel {


    final static String namespace = "network.xml";

    Diagram expo;
    public Diagram expo() { return expo; }


    NetworkLayout network;



    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_3network, container, false);

        createStore();
        registerActions(view);


        network = new NetworkLayout(getContext());


        Point displaySize = new Point();
        getActivity().getWindowManager().getDefaultDisplay().getRealSize(displaySize);



        int w = displaySize.x;
        //w = network.getMeasuredWidth();

        int h = displaySize.y;
        //h = network.getMeasuredHeight();

        //w = 400;
        //h = 700;

        network.setDiagram(expo(), w, h);




        LinearLayout content = view.findViewById(R.id.record_content);
        content.addView(network);



        return view;
    }

    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        setFocus(null, false);
    }

    private void createStore() {
        expo = new DiagramExpose(getContext(), null, null);

        Store store = new DiagramStore(expo(), namespace);
        expo().createStore(store, namespace, "");

        // repair navigation
        if (expo().getStore().size() < 1) {
            UniversalModel root = expo().getStore().createDefaultModel("root", "Root");
            root.setSymbol(DiagramUtil.randomSymbol(1000));

            expo().getStore().saveLocalModel(expo(), expo().getFolder());
        }

    }



    private void registerActions(View view) {

        //FloatingActionButton b = view.findViewById(R.id.record_add);
        //b.setTooltipText("test");

        view.findViewById(R.id.record_add).setOnClickListener(
                v -> {

                    UniversalModel selected = expo().getSelectedModel();
                    if (selected == null) return;

                    UniversalModel model = expo().getStore().createDefaultModel("node", "Node");

                    model.setSymbol(DiagramUtil.randomSymbol(1000));


                    String targets = selected.getTargets();
                    if (targets.isEmpty()) targets = model.getId();
                    else targets += "," + model.getId();

                    selected.setTargets(targets);

                    expo().getStore().saveLocalModel(expo(), expo().getFolder());

                    setFocus(selected.getId(), true);


                    collapseTargets(selected, null);
                    expandTargets(selected);
                }
        );

        view.findViewById(R.id.record_remove).setOnClickListener(
                v -> {


                    UniversalModel model = expo().getSelectedModel();
                    if (model == null) return;

                    Cell cell = findCell(model);

                    collapseTargets(model, null);
                    expo().removeTree(model);

                    if (cell != null) network.removeView(cell.getView());

                    expo().getStore().saveLocalModel(expo(), expo().getFolder());
                    expo().setFocus(null, false);

                    /*
                    AlertDialog.Builder builder = new AlertDialog.Builder(getContext());

                    final TextView notice = new TextView(getContext());

                    String warning = getString(R.string.model_delete_warning);
                    notice.setText(warning);
                    notice.setPadding(24, 24, 24, 24);

                    builder.setView(notice);

                    String okay = getString(R.string.dialog_add_confirm);
                    builder.setPositiveButton(okay, (dialog, id) -> {

                        dialog.dismiss();

                        UniversalModel model = expo().getSelectedModel();
                        if (model == null) return;

                        collapseTargets(model, null);
                        expo().removeTree(model);

                        expo().getStore().saveLocalModel(expo(), expo().getFolder());
                        expo().setFocus(null, false);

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
                     */

                }
        );


        view.findViewById(R.id.record_share).setTooltipText("view model");
        view.findViewById(R.id.record_share).setOnClickListener(
                v -> {


                    Intent intent = new Intent(getActivity(), NetworkNavigatorActivity.class);
                    intent.putExtra("namespace", "network.xml");
                    intent.putExtra("folder", "");
                    intent.putExtra("title", "network");
                    //intent.putExtra("id", id);

                    startActivity(intent);

                }
        );

    }




    public void setFocus(String id, boolean expand) {

        if (id == null) { // initilaize diagram

            String root_id = expo().getStore().getRootId();

            UniversalModel root = expo().getStore().findModel(root_id);
            if (root != null) {

                Cell root_cell = findCell(root);
                if (root_cell == null) {
                    addCell(root);
                }
            }

            redrawCells();

            return;
        }

        expo().setSelected(id);

        UniversalModel model = expo().getStore().findModel(id);
        if (model == null) return;

        Cell cell = findCell(model);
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
            Cell cell = (CellNetwork) network.getChildAt(p);
            cell.redraw();

            UniversalModel model = cell.getModel();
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
    public void submitModel(UniversalModel model) {
        expo().getStore().saveLocalModel(expo(), expo().getFolder());
        //expo().redraw(true);

        redrawCells();
    }

    public void submitNewModel(UniversalModel model) {
        expo().getStore().addModel(model);
        expo().getStore().saveLocalModel(expo(), expo().getFolder());
        //expo().redraw(true);

        redrawCells();
    }

    @Override
    public void customizeModelView(RecyclerView.ViewHolder mv, UniversalModel model) {

    }

    /* --------------------------------windvolt-------------------------------- */


    private void showTargets(Cell source) {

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
                UniversalModel target = expo().getStore().findModel(target_id);

                if (target != null) {
                    Cell tcell = findCell(target);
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

        UniversalModel elder = expo().getStore().getElderSibling(younger);
        if (elder != null) collapseElder(elder);

        collapseTargets(younger, null);

    }

    private void collapseYounger(UniversalModel elder) {
        if (elder == null) return;

        UniversalModel younger = expo().getStore().getYoungerSibling(elder);
        if (younger != null) collapseYounger(younger);

        collapseTargets(elder, null);

    }
    private void collapseSiblings(UniversalModel source) {
        UniversalModel parent = expo().getStore().findSource(source.getId());
        if (parent == null) return;


        UniversalModel elder = expo().getStore().getElderSibling(source);
        collapseElder(elder);

        UniversalModel younger = expo().getStore().getYoungerSibling(source);
        collapseYounger(younger);


        /*
        collapseTargets(parent, source.getId());

        String targets = parent.getTargets();
        String[] list = targets.split(",");

        for (String target_id : list) {
            if (!target_id.isEmpty()) {
                if (!target_id.equals(source.getId())) {
                    UniversalModel target = expo().getStore().findModel(target_id);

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
                UniversalModel target = expo().getStore().findModel(target_id);

                if (target != null) {

                    if (!target_id.equals(exception)) {
                        Cell tcell = findCell(target);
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

    public Cell addCell(UniversalModel model) {
        Cell cell = new CellNetwork(expo(), model, 64, 64);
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

    public Cell findCell(UniversalModel model) {
        Cell found = null;

        String id = model.getId();

        for (int p = 0; p< network.getChildCount(); p++) {
            Cell cell = (AbstractCell) network.getChildAt(p);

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
        Cell cell = findCell(model);

        if (cell != null) {
            network.removeView(cell.getView());
        }
    }

    /* --------------------------------windvolt-------------------------------- */






    private class CellSelect implements View.OnClickListener {

        @Override
        public void onClick(View v) {
            String id = v.getContentDescription().toString();
            UniversalModel model = expo().getStore().findModel(id);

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
            UniversalModel model = expo().getStore().findModel(id);

            Welcome.speak(model.getSubject());

            boolean isFocused = id.equals(expo().getSelected());

            if (!isFocused) {
                expo().setFocus(id, true);
                expo().redraw(true);

                redrawCells();

                return;
            }

            Cell cell = findCell(model);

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
            UniversalModel model = expo().getStore().findModel(id);


            boolean isFocused = id.equals(expo().getSelected());

            if (!isFocused) {

                expo().setFocus(id, true);
                expo().redraw(true);

                redrawCells();

                return;
            }

            EditorCell dialog = new EditorCell(expo(), NetworkDiagramFragment.this, model);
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
