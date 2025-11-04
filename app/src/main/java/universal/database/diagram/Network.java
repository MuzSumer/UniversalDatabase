package universal.database.diagram;

import android.content.Intent;
import android.graphics.Point;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import universal.database.R;
import universal.database.Welcome;
import universal.database.diagram.network.AbstractCell;
import universal.database.diagram.network.NetworkCell;
import universal.database.diagram.network.NetworkLayout;
import universal.model.dialog.EditorCell;
import universal.model.impl.DiagramExpose;
import universal.model.impl.DiagramStore;
import universal.model.meta.Cell;
import universal.model.meta.Store;
import universal.model.meta.UniversalModel;

public class Network extends Fragment implements ResponsiveModel {


    final static String namespace = "network.xml";

    DiagramExpose expo;
    public DiagramExpose expo() { return expo; }


    NetworkLayout network;



    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.tab2_network, container, false);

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




        LinearLayout content = view.findViewById(R.id.network_content);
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

        //expo().getStore().close();

        if (expo().getStore().size() < 1) {

            UniversalModel root = expo().getStore().createDefaultModel("root", "Root");
            root.setSymbol("1");

            expo().getStore().saveLocalModel(expo(), expo().getFolder());
        }
    }



    private void registerActions(View view) {

        //FloatingActionButton b = view.findViewById(R.id.record_add);
        //b.setTooltipText("test");

        view.findViewById(R.id.record_add).setOnClickListener(
                v -> {

                    if (focused_id == "") return;
                    UniversalModel focused = expo().getStore().findModel(focused_id);
                    if (focused == null) return;

                    UniversalModel model = expo().getStore().createDefaultModel("node", "Node");
                    model.setSymbol("1");

                    String targets = focused.getTargets();
                    if (targets.isEmpty()) targets = model.getId();
                    else targets = targets + "," + model.getId();

                    focused.setTargets(targets);

                    expo().getStore().saveLocalModel(expo(), expo().getFolder());

                    setFocus(focused_id, true);
                    collapseTargets(focused, null);
                    expandTargets(focused);
                }
        );

        view.findViewById(R.id.record_remove).setOnClickListener(
                v -> {


                    AlertDialog.Builder builder = new AlertDialog.Builder(getContext());

                    final TextView notice = new TextView(getContext());

                    String warning = getString(R.string.record_delete_warning);
                    notice.setText(warning);
                    notice.setPadding(24, 24, 24, 24);

                    builder.setView(notice);

                    String okay = getString(R.string.dialog_add_confirm);
                    builder.setPositiveButton(okay, (dialog, id) -> {

                        dialog.dismiss();

                        UniversalModel selected = expo().getStore().findModel(focused_id);

                        if (selected != null) {
                            collapseTargets(selected, null);

                            /*
                            TODO entwurf
                             */
                            removeChildren(selected);
                        }
                    });

                    builder.show();
                }
        );


        view.findViewById(R.id.record_share).setTooltipText("view model");
        view.findViewById(R.id.record_share).setOnClickListener(
                v -> {


                    Intent intent = new Intent(getActivity(), UniversalNavigator.class);
                    intent.putExtra("namespace", "network.xml");
                    intent.putExtra("folder", "");
                    intent.putExtra("title", "network");
                    //intent.putExtra("id", id);

                    startActivity(intent);

                }
        );

    }

    private void removeChildren(UniversalModel model) {

        String targets = model.getTargets();
        model.setTargets("");


        String[] list = targets.split(",");

        for (String target_id : list) {
            if (!target_id.isEmpty()) {

                UniversalModel target = expo().getStore().findModel(target_id);
                removeChildren(target);


                expo().getStore().removeModel(target_id);
            }//empty
        }//list

        //UniversalModel source = expo().getStore().findSource(model.getId());
        //if (source != null) source.setTargets("");

    }



    public void setFocus(String id, boolean expand) {


        if (id == null) { // initilaize diagram

            root_id = expo().getStore().getRootId();

            UniversalModel root = expo().getStore().findModel(root_id);
            if (root != null) {

                Cell root_cell = findCell(root);
                if (root_cell == null) {
                    addCell(root);
                }
            }

            id = root_id;
        }

        boolean has_focus = id.equals(focused_id);
        focused_id = id;

        UniversalModel model = expo().getStore().findModel(id);
        if (model == null) return;

        Cell cell = findCell(model);
        if (cell == null) {
            cell = addCell(model);
        }



        if (has_focus) {
            if (expand) {
                showTargets(cell);
            }
        }


        network.invalidate();


        // refresh cells
        for (int p = 0; p< network.getChildCount(); p++) {
            Cell c = (AbstractCell) network.getChildAt(p);

            c.redraw();

            c.setSelected(c.getModel().getId() == focused_id);
        }
    }




    public void submitModel(UniversalModel model) {
        expo().getStore().saveLocalModel(expo(), expo().getFolder());
        //expo().redraw(true);

        for (int p=0; p<network.getChildCount(); p++) {
            Cell cell = (Cell) network.getChildAt(p);

            cell.redraw();
        }
    }

    public void submitNewModel(UniversalModel model) {
        expo().getStore().addModel(model);
        expo().getStore().saveLocalModel(expo(), expo().getFolder());
        //expo().redraw(true);

        for (int p=0; p<network.getChildCount(); p++) {
            Cell cell = (Cell) network.getChildAt(p);

            cell.redraw();
        }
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
                collapseTargets(source.getModel(), root_id);
                source.setTargetState(0);

            default:
                break;

        }

    }

    private void expandTargets(UniversalModel source) {
        String[] list = source.getTargets().split(",");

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
    }

    private void collapseTargets(UniversalModel source, String exception) {
        String[] list = source.getTargets().split(",");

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
    }


    /* --------------------------------windvolt-------------------------------- */

    public Cell addCell(UniversalModel model) {
        Cell cell = new NetworkCell(expo(), model, 64, 64);
        network.addView(cell.getView());


        cell.getTitle().setContentDescription(model.getId());
        cell.getTitle().setOnClickListener(editCell());

        cell.getSubject().setContentDescription(model.getId());
        cell.getSubject().setOnClickListener(editCell());

        cell.getImage().setContentDescription(model.getId());
        cell.getImage().setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String id = v.getContentDescription().toString();

                if (id != focused_id) {
                    setFocus(id, true);

                    UniversalModel model = expo().getStore().findModel(id);
                    if (model != null) Welcome.speak(model.getSubject());

                    return;
                }


                UniversalModel model = expo().getStore().findModel(id);
                if (model == null) return;

                Cell cell = findCell(model);

                if (cell.getTargetState() == 0) { // hidden
                    expandTargets(model);
                    cell.setTargetState(1);
                } else {
                    collapseTargets(model, null);
                    cell.setTargetState(0);
                }
            }
        });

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

    private String root_id;
    private String focused_id;



    /* --------------------------------windvolt-------------------------------- */


    public View.OnClickListener selectCell() { return setFocus; }
    private final SetFocus setFocus = new SetFocus();

    private class SetFocus implements View.OnClickListener {

        @Override
        public void onClick(View view) {
            String id = view.getContentDescription().toString();
            UniversalModel model = expo().getStore().findModel(id);

            Welcome.speak(model.getSubject());

            expo().setFocus(model.getId(), false);
            expo().redraw(false);
        }
    }//SetFocus

    public View.OnClickListener editCell() { return editContent; }
    private final EditContent editContent = new EditContent();
    private class EditContent implements View.OnClickListener {

        @Override
        public void onClick(View view) {
            String id = view.getContentDescription().toString();

            UniversalModel model = expo().getStore().findModel(id);
            if (model == null) return;

            if (model.getId() != focused_id) {

                Welcome.speak(model.getSubject());

                expo().setFocus(model.getId(), false);
                expo().redraw(false);

                return;
            }

            EditorCell dialog = new EditorCell(expo(), Network.this, model);
            dialog.show(getChildFragmentManager(), "cell");

        }
    }


    /* --------------------------------windvolt-------------------------------- */



}
