package universal.database.diagram;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import universal.database.R;
import universal.database.Welcome;
import universal.database.report.ArchiveReport;
import universal.model.dialog.EditorFolder;
import universal.model.dialog.RemoveFolder;
import universal.model.impl.DiagramExpose;
import universal.model.impl.DiagramStore;
import universal.model.meta.Store;
import universal.model.meta.UniversalModel;

public class Archive extends Fragment implements ResponsiveModel {


    final static String namespace = "archive.xml";

    DiagramExpose expo;
    public DiagramExpose expo() { return expo; }





    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.tab1_archive, container, false);


        createStore(view);

        registerActions(view);



        LinearLayoutManager manager = new LinearLayoutManager(getActivity());
        expo().getDiagram().setLayoutManager(manager);

        ModelAdapter adapter = new ModelAdapter();
        expo().getDiagram().setAdapter(adapter);


        return view;
    }


    private void createStore(View view) {
        expo = new DiagramExpose(getContext(), view.findViewById(R.id.diagram), view.findViewById(R.id.scroll));

        Store store = new DiagramStore(expo(), namespace);
        expo().createStore(store, namespace, "");
    }


    public void submitModel(UniversalModel model) {
        expo().getStore().saveLocalModel(expo(), expo().getFolder());
        expo().redraw(true);
    }

    public void submitNewModel(UniversalModel model) {
        expo().getStore().addModel(model);
        expo().getStore().saveLocalModel(expo(), expo().getFolder());
        expo().redraw(true);
        expo().scrollToEnd();
    }

    private String body() {

        String body = "<username>\n\n";

        for (UniversalModel model : expo().getStore().getModels()) {

            //long restdays = ReportsUtil.restdays(model, expo.getStore().today());

            body = body + "\n" + model.getSubject();


        }
        return body;
    }


    private void registerActions(View view) {

        //FloatingActionButton b = view.findViewById(R.id.record_add);
        //b.setTooltipText("test");

        view.findViewById(R.id.record_add).setOnClickListener(
                v -> {

                    UniversalModel model = null;


                    EditorFolder editor = new EditorFolder(expo(), Archive.this, model);
                    editor.show(getChildFragmentManager(), "");

                    
                    /*
                    UniversalModel model = expo().getStore().createDefaultModel("Anwendungsgebiet", "Medikament");
                        //expo().getStore().saveLocalModel(expo(), expo().getFolder());

                        expo().setFocus(model.getId(), false);

                        expo().scrollToEnd();
                     */
                }
        );

        view.findViewById(R.id.record_remove).setOnClickListener(
                v -> {

                    RemoveFolder editor = new RemoveFolder(expo());
                    editor.show(getChildFragmentManager(), "remove");
                }
        );


        view.findViewById(R.id.record_share).setOnClickListener(
                v -> {

                    Toast.makeText(getContext(), getString(R.string.report_generation), Toast.LENGTH_SHORT).show();
                    Welcome.speak(getString(R.string.report_generation));

                    Toast.makeText(getContext(), getString(R.string.action_data_warning), Toast.LENGTH_LONG).show();
                    Welcome.speak(getString(R.string.action_data_warning));

                    Intent intent = new Intent(getContext(), ArchiveReport.class);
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


    public void customizeModelView(DiagramExpose.UniversalModelViewHolder mv, UniversalModel model) {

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
            //mv.getSubject().setOnClickListener(openCell());
        }//subject

        {

            mv.getTags().setTextColor(Color.GRAY);
            //mv.getTags().setTextColor(getColor(getContext(), android.R.color.system_primary_light));

            mv.getTags().setText(model.getContent());
        }//tags




        // model editor
        mv.getImage().setOnClickListener(editCell());
        expo().getStore().loadLocalImage(getContext(), mv.getImage(), model.getSymbol());

        UniversalModel focused = expo().getSelectedModel();

        unregisterForContextMenu(mv.getImage());
        if (focused != null) if (model.getId() == focused.getId()) registerForContextMenu(mv.getImage());


        // stock up
        mv.getDate().setOnClickListener(v -> {

            if (focused == null) {
                expo().setFocus(model.getId(), false);
                expo().redraw(true);

                Welcome.speak(model.getSubject());
                return;
            }

            if (model.getId() != focused.getId()) {
                expo().setFocus(model.getId(), false);
                expo().redraw(true);

                Welcome.speak(model.getSubject());
                return;
            }

            if (model.getId() == focused.getId()) {
                expo().setFocus(model.getId(), false);
                expo().redraw(true);

                Welcome.speak(model.getSubject());
                //StockUpDialog dialog = new StockUpDialog(expo(), model);
                //dialog.show(getChildFragmentManager(), "");
                expo().redraw(true);
            }

        });


    }//custom



    class ModelAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

        int item_layout = R.layout.diagram_item;

        @RequiresApi(api = Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
        @SuppressLint("UseCompatLoadingForDrawables")
        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
            UniversalModel model = expo().getStore().getModelAt(position);
            String id = model.getId();

            DiagramExpose.UniversalModelViewHolder mv = (DiagramExpose.UniversalModelViewHolder) holder;

            expo().writeModelToView(mv, model);

            customizeModelView(mv, model);
        }


        public ModelAdapter() {
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return expo().createViewHolder(
                    LayoutInflater.from(expo().getContext()).inflate(item_layout, parent, false)
            );
        }

        @Override
        public int getItemCount() {
            return expo().getStore().size();
        }


    }//ModelAdapter





    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);

        menu.add(0, v.getId(), 0, getString(R.string.dialog_selected_up));
        menu.add(0, v.getId(), 0, getString(R.string.dialog_selected_down));
    }

    @Override
    public boolean onContextItemSelected(MenuItem item) {

        UniversalModel source = expo.getStore().findModel(expo.getSelected());
        if (source == null) {
            Toast.makeText(getContext(), getString(R.string.report_select_model), Toast.LENGTH_SHORT).show();
            return false;
        }


        int p0 = findPosition(expo.getSelected());


        if (item.getTitle() == getString(R.string.dialog_selected_up)) {

            int p1 = p0 - 1;
            if (p1 < 0) { return false; }

            UniversalModel older = expo.getStore().getModelAt(p1);
            expo.getStore().swapModel(source, older);
            expo.setSelected(older.getId());

            expo.getStore().saveLocalModel(expo, expo.getFolder());

            expo.redraw(true);
            expo.setFocus(expo.getSelected(), false);
        }

        if (item.getTitle() == getString(R.string.dialog_selected_down)) {

            int p1 = p0 + 1;
            if (p1 > expo.getStore().size() - 1) { return false; }


            UniversalModel younger = expo.getStore().getModelAt(p1);
            expo.getStore().swapModel(source, younger);
            expo.setSelected(younger.getId());

            expo.getStore().saveLocalModel(expo, expo.getFolder());

            expo.redraw(true);
            expo.setFocus(expo.getSelected(), false);
        }

        return true;
    }

    public int findPosition(String id) {
        int found = -1;

        int p = 0;
        for (UniversalModel model : expo.getStore().getModels()) {
            if (model.getId().equals(id)) {

                if (found < 0) { // find first
                    found = p;
                }
            }
            p++;
        }

        return found;
    }









    public View.OnClickListener selectCell() { return cellSelect; }


    public View.OnClickListener openCell() { return cellOpen; }


    public View.OnClickListener editCell() { return cellEdit; }


    public void scrollToView(UniversalModel model) {
        for (int p=0; p<expo().getDiagram().getChildCount(); p++) {

            View view = expo().getDiagram().getChildAt(p);
            String id = view.getContentDescription().toString();

            if (id == model.getId()) {
                expo().scrollToView(view);
            }
        }
    }

    private void selectAndFocusCell(UniversalModel model) {

        Welcome.speak(model.getSubject());

        expo().setFocus(model.getId(), false);
        expo().redraw(false);

        scrollToView(model);
    }
    private final View.OnClickListener cellSelect = view -> {
        String id = view.getContentDescription().toString();

        boolean focused = id.equals(expo().getSelected());

        expo().setFocus(id, false);

        if (!focused) {
            UniversalModel m = expo().getStore().findModel(id);
            Welcome.speak(m.getSubject());
        }


    };

    private final View.OnClickListener cellEdit = view -> {
        String id = view.getContentDescription().toString();
        UniversalModel model = expo().getStore().findModel(id);

        Welcome.speak(model.getSubject());



        UniversalModel focused = expo().getSelectedModel();

        if (focused == null) {
            expo().setFocus(model.getId(), false);
            expo().redraw(false);

            return;
        }

        if (model.getId() != focused.getId()) {
            expo().setFocus(model.getId(), false);
            expo().redraw(true);

            return;
        }

        if (model.getId() == focused.getId()) {

            EditorFolder editor = new EditorFolder(expo(), Archive.this, model);
            editor.show(getChildFragmentManager(), "");
        }


    };

    private final View.OnClickListener cellOpen = view -> {
        String id = view.getContentDescription().toString();
        UniversalModel model = expo().getStore().findModel(id);

        if (!expo().getSelected().equals(id)) {

            expo().setFocus(id, false);
            String subject = model.getSubject();

            Welcome.speak(subject);
            return;
        }


        Intent intent = new Intent(getActivity(), UniversalDiagram.class);
        intent.putExtra("namespace", "model.xml");
        intent.putExtra("folder", model.getContent());
        intent.putExtra("title", model.getSubject());
        //intent.putExtra("id", id);

        startActivity(intent);
    };

}