package universal.database.ui.network;

import android.graphics.Point;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import java.util.Locale;

import universal.database.R;
import universal.database.ui.ResponsiveModel;
import universal.model.dialog.EditorCell;
import universal.model.impl.DiagramExpose;
import universal.model.impl.DiagramStore;
import universal.model.meta.Cell;
import universal.model.meta.Store;
import universal.model.meta.UniversalModel;

public class TabNetwork extends Fragment implements ResponsiveModel, TextToSpeech.OnInitListener {


    final static String namespace = "network.xml";

    DiagramExpose expo;
    public DiagramExpose expo() { return expo; }


    NetworkLayout network;



    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.tab_network_diagram, container, false);

        createStore(view);
        registerActions(view);

        tts = new TextToSpeech(getContext(), this);


        network = new NetworkLayout(getContext());


        Point displaySize = new Point();
        getActivity().getWindowManager().getDefaultDisplay().getRealSize(displaySize);


        int w = displaySize.x;
        int h = displaySize.y;

        //w = 400;
        //h = 700;

        network.setDiagram(expo(), w, h);



        LinearLayout content = view.findViewById(R.id.network_content);
        content.addView(network);


        return view;
    }

    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {

        UniversalModel model = expo().getRootModel();
        setFocus(null, false);
    }

    private void createStore(View view) {
        expo = new DiagramExpose(getContext(), null, null);

        Store store = new DiagramStore(expo(), namespace);
        expo().createStore(store, namespace, "");

        if (expo().getStore().size() < 1) {

            UniversalModel root = expo().getStore().createDefaultModel("root", "Root");
            root.setSymbol("1");

            if (true) {
                UniversalModel child0 = expo().getStore().createDefaultModel("child0", "Child0");
                child0.setSymbol("2");
                UniversalModel child1 = expo().getStore().createDefaultModel("child1", "Child1");
                child1.setSymbol("3");

                String targets = child0.getId() + "," + child1.getId();
                root.setTargets(targets);
            }

            expo().getStore().saveLocalModel(expo(), expo().getFolder());
        }
    }



    private void registerActions(View view) {

        //FloatingActionButton b = view.findViewById(R.id.record_add);
        //b.setTooltipText("test");

        view.findViewById(R.id.record_add).setOnClickListener(
                v -> {

                }
        );

        view.findViewById(R.id.record_remove).setOnClickListener(
                v -> {

                    expo().getStore().close();
                    expo().getStore().saveLocalModel(expo(), expo().getFolder());
                }
        );


        view.findViewById(R.id.record_share).setOnClickListener(
                v -> {


                }
        );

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

        UniversalModel model = expo().getRootModel();
        setFocus(model.getId(), false);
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
        Cell cell = new NetworkCell(expo(), model, 48, 48);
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

    @Override
    public void refresh() {
        setFocus(null, true);
    }


    public View.OnClickListener selectCell() { return setFocus; }
    private final SetFocus setFocus = new SetFocus();

    private class SetFocus implements View.OnClickListener {

        @Override
        public void onClick(View view) {
            String id = view.getContentDescription().toString();

            setFocus(id, true);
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



            if (model.getId() == focused_id) {

                EditorCell editor = new EditorCell(TabNetwork.this, expo(), model);
                editor.show(getChildFragmentManager(), "");

                return;
            }

            setFocus(id, true);

        }
    }


    /* --------------------------------windvolt-------------------------------- */




    TextToSpeech tts;
    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS) {
            int result = tts.setLanguage(Locale.GERMAN);

            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Toast.makeText(getContext(), "error tts", Toast.LENGTH_LONG).show();
            }

        }
    }
    private void speak(String subject) {

        tts.speak(subject, TextToSpeech.QUEUE_FLUSH, null, null);
        //Toast.makeText(getContext(), subject, Toast.LENGTH_SHORT).show();

    }
}
