package universal.database.diagram;

import android.content.Intent;
import android.content.res.Resources;
import android.graphics.Color;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Arrays;

import universal.database.R;
import universal.database.Welcome;
import universal.database.report.PoolReport;
import universal.model.DiagramUtil;
import universal.model.dialog.EditorProperties;
import universal.model.dialog.RemoveMany;
import universal.model.impl.DiagramExpose;
import universal.model.impl.DiagramStore;
import universal.model.meta.Diagram;
import universal.model.meta.Store;
import universal.model.meta.UniversalModel;

public class PoolFragment extends Fragment implements ResponsiveModel {


    final static String namespace = "pool.xml";

    Diagram expo;
    public Diagram expo() { return expo; }



    public void submitModel(UniversalModel model) {
        expo().getStore().saveLocalModel(expo(), expo().getFolder());
        expo().redraw(true);
    }

    public void submitNewModel(UniversalModel model) {
        expo().getStore().addModel(model);
        expo().getStore().saveLocalModel(expo(), expo().getFolder());
        expo().redraw(true);
        expo().selectAndFocusModel(model);
    }




    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        //Tab0PoolBinding binding = Tab0PoolBinding.inflate(inflater, container, false);

        View view = inflater.inflate(R.layout.layout_pool, container, false);

        ViewCompat.setOnApplyWindowInsetsListener(view, (v, windowInsets) -> {
            androidx.core.graphics.Insets systemBars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());

            ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) v.getLayoutParams();
            mlp.topMargin = systemBars.top;
            mlp.leftMargin = systemBars.left;
            mlp.rightMargin = systemBars.right;
            mlp.bottomMargin = systemBars.bottom;
            v.setLayoutParams(mlp);

            return windowInsets;
        });




        createStore(view);

        registerActions(view);


        LinearLayoutManager manager = new LinearLayoutManager(getActivity());
        expo().getDiagram().setLayoutManager(manager);

        expo().getDiagram().setAdapter(
                expo().createModelAdapter(PoolFragment.this, R.layout.view_with_date)
        );

        return view;
    }


    private void createStore(View view) {
        expo = new DiagramExpose(getContext(), view.findViewById(R.id.diagram), view.findViewById(R.id.scroll));

        Store store = new DiagramStore(expo(), namespace);
        expo().createStore(store, namespace, "");


        if (expo().getStore().size() < 1) {
            for (int p=0; p<4; p++) {
                String ps = Integer.toString(p+1);

                UniversalModel model = expo().getStore().createDefaultModel(ps, "Subject " + ps);
                model.setSymbol(DiagramUtil.randomSymbol(1000));
            }
        }
    }




    private String body() {

        String body = "<username>\n\n";

        for (UniversalModel model : expo().getStore().getModels()) {

            //long restdays = ReportsUtil.restdays(model, expo.getStore().today());

            body = body.concat("\n" + model.getSubject());


        }
        return body;
    }


    private void registerActions(View view) {

        //FloatingActionButton b = view.findViewById(R.id.record_add);
        //b.setTooltipText("test");

        view.findViewById(R.id.record_add).setOnClickListener(
                v -> {

                    UniversalModel model = null;

                    Resources res = getContext().getResources();

                    String[] array_type = res.getStringArray(R.array.type);
                    ArrayList<String> types = new ArrayList<>(Arrays.asList(array_type));


                    String[] array_state = res.getStringArray(R.array.state);
                    ArrayList<String> states = new ArrayList<>(Arrays.asList(array_state));


                    EditorProperties editor = new EditorProperties(expo(), PoolFragment.this, types, states, model);
                    editor.show(getChildFragmentManager(), "");

                }
        );

        view.findViewById(R.id.record_remove).setOnClickListener(
                v -> {

                    RemoveMany editor = new RemoveMany(expo());
                    editor.show(getChildFragmentManager(), "remove");
                }
        );


        view.findViewById(R.id.record_share).setOnClickListener(
                v -> {

                    Toast.makeText(getContext(), getString(R.string.report_generation), Toast.LENGTH_SHORT).show();
                    Welcome.speak(getString(R.string.report_generation));

                    Toast.makeText(getContext(), getString(R.string.action_data_warning), Toast.LENGTH_LONG).show();
                    Welcome.speak(getString(R.string.action_data_warning));

                    Intent intent = new Intent(getContext(), PoolReport.class);
                    intent.putExtra("namespace", namespace);

                    view.getContext().startActivity(intent);

                }
        );


        view.findViewById(R.id.record_search).setOnClickListener(
                v -> {

                    Toast.makeText(getContext(), getString(R.string.action_data_warning), Toast.LENGTH_LONG).show();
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
        expo().getStore().loadLocalImage(getContext(), mv.getImage(), model.getSymbol());

        UniversalModel focused = expo().getSelectedModel();

        unregisterForContextMenu(mv.getImage());
        if (focused != null) if (model.getId().equals(focused.getId())) registerForContextMenu(mv.getImage());

        // stock up
        mv.getDate().setOnClickListener(v -> {

            if (focused == null) {
                expo().selectAndFocusModel(model);

                return;
            }

            boolean isFocused = model.getId().equals(focused.getId());

            if (!isFocused) {
                expo().selectAndFocusModel(model);

                return;
            }


            expo().selectAndFocusModel(model);
            registerForContextMenu(mv.getImage());

        });


    }//custom






    private class CellSelect implements View.OnClickListener {

        @Override
        public void onClick(View v) {
            String id = v.getContentDescription().toString();
            UniversalModel model = expo().getStore().findModel(id);

            boolean focused = id.equals(expo().getSelected());

            if (!focused) {
                expo.selectAndFocusModel(model);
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

                return;
            }

            boolean isFocused = model.getId().equals(focused.getId());


            if (!isFocused) {
                expo().selectAndFocusModel(model);

                return;
            }


            Resources res = getResources();

            String[] array_type = res.getStringArray(R.array.type_speak);
            ArrayList<String> types = new ArrayList<>(Arrays.asList(array_type));


            String[] array_state = res.getStringArray(R.array.state);
            ArrayList<String> states = new ArrayList<>(Arrays.asList(array_state));

            EditorProperties editor = new EditorProperties(expo(), PoolFragment.this, types, states, model);
            editor.show(getChildFragmentManager(), "");
        }
    }
    private class CellOpen implements View.OnClickListener {

        @Override
        public void onClick(View v) {
            String id = v.getContentDescription().toString();
            UniversalModel model = expo().getStore().findModel(id);

            if (!expo().getSelected().equals(id)) {

                expo().selectAndFocusModel(model);

                return;
            }


            expo().openCell(getActivity(), id);
        }
    }


    private final CellSelect selectCell = new CellSelect();
    private final CellEdit editCell = new CellEdit();
    private final CellOpen openCell = new CellOpen();


    public View.OnClickListener selectCell() { return selectCell; }
    public View.OnClickListener openCell() { return openCell; }
    public View.OnClickListener editCell() { return editCell; }








    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);

        menu.add(0, v.getId(), 0, getString(R.string.dialog_selected_up));
        menu.add(0, v.getId(), 0, getString(R.string.dialog_selected_down));
    }

    @Override
    public boolean onContextItemSelected(MenuItem item) {

        UniversalModel source = expo().getStore().findModel(expo().getSelected());
        if (source == null) {
            Toast.makeText(getContext(), getString(R.string.report_select_model), Toast.LENGTH_SHORT).show();
            return false;
        }


        int p0 = findPosition(expo().getSelected());


        if (item.getTitle() == getString(R.string.dialog_selected_up)) {

            int p1 = p0 - 1;
            if (p1 < 0) { return false; }

            UniversalModel older = expo().getStore().getModelAt(p1);
            expo().getStore().swapModel(source, older);
            expo().setSelected(older.getId());

            expo().getStore().saveLocalModel(expo, expo.getFolder());

            expo().redraw(true);
            expo().setFocus(expo().getSelected(), false);
        }

        if (item.getTitle() == getString(R.string.dialog_selected_down)) {

            int p1 = p0 + 1;
            if (p1 > expo().getStore().size() - 1) { return false; }


            UniversalModel younger = expo().getStore().getModelAt(p1);
            expo().getStore().swapModel(source, younger);
            expo().setSelected(younger.getId());

            expo().getStore().saveLocalModel(expo, expo.getFolder());

            expo().redraw(true);
            expo().setFocus(expo.getSelected(), false);
        }

        return true;
    }

    public int findPosition(String id) {
        int found = -1;

        int p = 0;
        for (UniversalModel model : expo().getStore().getModels()) {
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
