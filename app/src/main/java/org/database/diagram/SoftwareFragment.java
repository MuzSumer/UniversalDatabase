package org.database.diagram;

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
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.universal.UniversalDiagramUtil;
import org.universal.database.R;
import org.universal.model.components.Report;
import org.universal.model.components.SoftwareDiagram;
import org.universal.model.data.AndroidXMLConnector;
import org.universal.model.dialog.EditorProperties;
import org.universal.model.dialog.RemoveMany;
import org.universal.model.dialog.Voice;
import org.universal.model.impl.DiagramExpose;
import org.universal.model.impl.DiagramStore;
import org.universal.model.meta.ResponsiveModel;
import org.universal.model.meta.UniversalDiagram;
import org.universal.model.meta.UniversalModel;
import org.universal.model.meta.UniversalStore;

import java.util.ArrayList;
import java.util.Arrays;

/**
 * PoolFragment shows the model pool diagram
 */
public class SoftwareFragment extends Fragment implements ResponsiveModel {


    final static String namespace = "pool.xml";

    final static String folder = "";

    final static String version = "*";

    UniversalDiagram diagram;
    public UniversalDiagram diagram() { return diagram; }







    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        SoftwareDiagram sd = new SoftwareDiagram(this);
        View view = sd.creteDiagram();
        //setContentView(view);

        RecyclerView rv = new RecyclerView(getContext());
        sd.getContent().addView(rv);

        createStore(rv, sd.getScroll());


        sd.addL("share", android.R.drawable.ic_menu_sort_by_size);
        sd.addL("search", android.R.drawable.ic_menu_share);
        sd.addR("remove", android.R.drawable.ic_delete);
        sd.addR("add", android.R.drawable.ic_input_add);

        registerActions(sd);


        TextView info = sd.getInfo();
        info.setText(getString(R.string.diagram_notice1));


        LinearLayoutManager manager = new LinearLayoutManager(getActivity());
        diagram().getDiagram().setLayoutManager(manager);

        diagram().getDiagram().setAdapter(
                diagram().createModelAdapter(SoftwareFragment.this, R.layout.um_view_with_date)
        );

        return view;
    }



    public void submitModel(UniversalModel model) {
        diagram().getStore().saveModel(diagram());
        diagram().redraw(true);
    }

    public void submitNewModel(UniversalModel model) {
        diagram().getStore().addModel(model);
        diagram().getStore().saveModel(diagram());
        diagram().redraw(true);
        diagram().selectAndFocusModel(model);
    }



    private void createStore(RecyclerView diagram, NestedScrollView scroll) {
        this.diagram = new DiagramExpose(getContext(), "*", diagram, scroll);

        UniversalStore Store = new DiagramStore(new AndroidXMLConnector("*"), diagram(), namespace);
        diagram().createStore(Store, namespace, folder);


        if (diagram().getStore().size() < 1) {
            for (int p=0; p<4; p++) {
                String ps = Integer.toString(p+1);

                UniversalModel model = diagram().getStore().createDefaultModel(ps, "Subject " + ps);
                model.setSymbol(UniversalDiagramUtil.randomSymbol());
            }
        }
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
                UniversalModel model = null;

                Resources res = getContext().getResources();

                String[] array_type = res.getStringArray(R.array.types);
                ArrayList<String> types = new ArrayList<>(Arrays.asList(array_type));


                String[] array_state = res.getStringArray(R.array.states);
                ArrayList<String> states = new ArrayList<>(Arrays.asList(array_state));


                EditorProperties properties = new EditorProperties(diagram(), SoftwareFragment.this, model,
                        types, states);
                properties.show(getChildFragmentManager(), "");

                break;

                case "remove":
                    RemoveMany remove = new RemoveMany(diagram(), "");
                    remove.show(getChildFragmentManager(), "remove");

                    break;

                case "share":
                    Toast.makeText(getContext(), getString(R.string.report_generation), Toast.LENGTH_SHORT).show();
                    Voice.speak(getString(R.string.report_generation));

                    Toast.makeText(getContext(), getString(R.string.action_data_warning), Toast.LENGTH_LONG).show();
                    Voice.say(getString(R.string.action_data_warning));

                    Intent share = new Intent(getContext(), Report.class);
                    share.putExtra("namespace", namespace);
                    share.putExtra("folder", "");
                    share.putExtra("title", "Bestand");

                    startActivity(share);

                    break;

                case "search":
                    Toast.makeText(getContext(), getString(R.string.action_data_warning), Toast.LENGTH_LONG).show();
                    Voice.say(getString(R.string.action_data_warning));

                    Intent search = new Intent(Intent.ACTION_SEND);
                    search.setType("text/html");
                    //intent.putExtra(Intent.EXTRA_EMAIL, "");
                    search.putExtra(Intent.EXTRA_SUBJECT, "Bestand");
                    search.putExtra(Intent.EXTRA_TEXT, body());

                    startActivity(Intent.createChooser(search, "Send Email"));

                    break;
        }
    }
    private void registerActions(SoftwareDiagram sd) {
        sd.bindActions(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                try {
                    String action = view.getContentDescription().toString();
                    switch (action) {


                        case "remove":
                            performAction("remove");
                            break;

                        case "share":
                            performAction("share");
                            break;

                        case "search":
                            performAction("search");
                            break;

                        default:
                            performAction("add");
                    }

                } catch (Exception e) {}
            }
        });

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

        mv.itemView.setOnClickListener(openCell());


        {
            String subject = model.getSubject() + " " + model.getContent();
            mv.getSubject().setText(subject);
        }//subject

        {
            Resources res = getContext().getResources();

            String[] array_type = res.getStringArray(R.array.type_speak);
            ArrayList<String> types = new ArrayList<>(Arrays.asList(array_type));

            int index = Integer.parseInt(model.getType());



            mv.getTags().setTextColor(Color.GRAY);
            //mv.getTags().setTextColor(getColor(getContext(), android.R.color.system_primary_light));



            mv.getTags().setText(types.get(index));
        }//tags




        // model editor
        mv.getImage().setOnClickListener(editCell());

        UniversalDiagramUtil.loadSymbolAsset(getContext(), mv.getImage(), model.getSymbol());


        UniversalModel focused = diagram().getSelectedModel();

        unregisterForContextMenu(mv.getImage());
        if (focused != null) if (model.getId().equals(focused.getId())) registerForContextMenu(mv.getImage());

        // stock up
        mv.getDate().setOnClickListener(v -> {

            if (focused == null) {
                diagram().selectAndFocusModel(model);

                return;
            }

            boolean isFocused = model.getId().equals(focused.getId());

            if (!isFocused) {
                diagram().selectAndFocusModel(model);

                return;
            }


            diagram().selectAndFocusModel(model);
            registerForContextMenu(mv.getImage());

        });


    }//custom

    @Override
    public void restoreLastState() {

    }

    @Override
    public void manage() {

    }

    @Override
    public void load(String folder) {

    }

    @Override
    public void save(Intent intent) {

    }


    private class CellSelect implements View.OnClickListener {

        @Override
        public void onClick(View v) {
            String id = v.getContentDescription().toString();
            UniversalModel model = diagram().getStore().findModel(id);

            boolean focused = id.equals(diagram().getSelected());

            if (!focused) {
                diagram.selectAndFocusModel(model);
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
                diagram().selectAndFocusModel(model);

                return;
            }

            boolean isFocused = model.getId().equals(focused.getId());


            if (!isFocused) {
                diagram().selectAndFocusModel(model);

                return;
            }


            Resources res = getResources();

            String[] array_type = res.getStringArray(R.array.types);
            ArrayList<String> types = new ArrayList<>(Arrays.asList(array_type));


            String[] array_state = res.getStringArray(R.array.states);
            ArrayList<String> states = new ArrayList<>(Arrays.asList(array_state));

            EditorProperties editor = new EditorProperties(diagram(), SoftwareFragment.this, model,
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

                diagram().selectAndFocusModel(model);

                return;
            }



            UniversalDiagramUtil.openCell(getActivity(), namespace, "", id);
        }
    }


    private final CellSelect selectCell = new CellSelect();
    private final CellEdit editCell = new CellEdit();
    private final CellOpen openCell = new CellOpen();


    public View.OnClickListener selectCell() { return selectCell; }
    public View.OnClickListener openCell() { return openCell; }
    public View.OnClickListener editCell() { return editCell; }








    @Override
    public void onCreateContextMenu(@NonNull ContextMenu menu, @NonNull View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);

        menu.add(0, v.getId(), 0, getString(R.string.dialog_selected_up));
        menu.add(0, v.getId(), 0, getString(R.string.dialog_selected_down));
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {

        UniversalModel source = diagram().getStore().findModel(diagram().getSelected());
        if (source == null) {
            Toast.makeText(getContext(), getString(R.string.report_select), Toast.LENGTH_SHORT).show();
            return false;
        }


        int p0 = findPosition(diagram().getSelected());


        if (item.getTitle() == getString(R.string.dialog_selected_up)) {

            int p1 = p0 - 1;
            if (p1 < 0) { return false; }

            UniversalModel older = diagram().getStore().getModelAt(p1);
            diagram().getStore().swapModel(source, older);
            diagram().setSelected(older.getId());

            diagram().getStore().saveModel(diagram());

            diagram().redraw(true);
            diagram().setFocus(diagram().getSelected(), false);
        }

        if (item.getTitle() == getString(R.string.dialog_selected_down)) {

            int p1 = p0 + 1;
            if (p1 > diagram().getStore().size() - 1) { return false; }


            UniversalModel younger = diagram().getStore().getModelAt(p1);
            diagram().getStore().swapModel(source, younger);
            diagram().setSelected(younger.getId());

            diagram().getStore().saveModel(diagram());

            diagram().redraw(true);
            diagram().setFocus(diagram.getSelected(), false);
        }

        return true;
    }

    public int findPosition(String id) {
        int found = -1;

        int p = 0;
        for (UniversalModel model : diagram().getStore().getModels()) {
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
