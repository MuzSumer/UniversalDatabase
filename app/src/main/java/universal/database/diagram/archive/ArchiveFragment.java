package universal.database.diagram.archive;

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
import androidx.core.widget.NestedScrollView;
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
import universal.model.impl.SoftwareDiagram;
import universal.model.meta.Diagram;
import universal.model.meta.ResponsiveModel;
import universal.model.meta.Store;
import universal.model.meta.UniversalModel;

/**
 * ArchiveFragment manages expose stored in folders
 */
public class ArchiveFragment extends Fragment implements ResponsiveModel {


    final static String namespace = "archive.xml";

    Diagram expo;
    public Diagram expo() { return expo; }





    @RequiresApi(api = Build.VERSION_CODES.Q)
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        //View view = inflater.inflate(R.layout.fragment_2archive, container, false);

        SoftwareDiagram sd = new SoftwareDiagram(getContext());
        View view = sd.creteDiagram();

        //createStore(view.findViewById(R.id.diagram), view.findViewById(R.id.scroll));
        createStore(sd.getDiagram(), sd.getScroll());

        //registerActions(view);
        registerActions(sd);



        LinearLayoutManager manager = new LinearLayoutManager(getActivity());
        expo().getDiagram().setLayoutManager(manager);


        expo().getDiagram().setAdapter(
                expo().createModelAdapter(ArchiveFragment.this, R.layout.view_simple)
        );


        String i = getString(R.string.diagram_notice2);
        sd.getInfo().setText(i);

        return view;
    }


    private void createStore(RecyclerView diagram, NestedScrollView scroll) {
        expo = new DiagramExpose(getContext(), diagram, scroll);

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


                    EditorFolder editor = new EditorFolder(expo(), ArchiveFragment.this, model);
                    editor.show(getChildFragmentManager(), "");

                    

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






    private void registerActions(SoftwareDiagram sd) {


        sd.addL("share", android.R.drawable.ic_input_get);
        //sd.addL("search", android.R.drawable.ic_dialog_email);

        sd.addR("remove", android.R.drawable.ic_delete);
        sd.addR("add", android.R.drawable.ic_input_add);

        sd.bindActions(sd_action);
    }
    private View.OnClickListener sd_action = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            String action = v.getContentDescription().toString();

            switch (action) {

                case "add":
                    UniversalModel model = null;


                    EditorFolder add = new EditorFolder(expo(), ArchiveFragment.this, model);
                    add.show(getChildFragmentManager(), "");

                    break;

                case "remove":

                    RemoveFolder remove = new RemoveFolder(expo());
                    remove.show(getChildFragmentManager(), "remove");

                    break;



                case "share":
                    Toast.makeText(getContext(), getString(R.string.report_generation), Toast.LENGTH_SHORT).show();
                    Welcome.speak(getString(R.string.report_generation));

                    Toast.makeText(getContext(), getString(R.string.action_data_warning), Toast.LENGTH_LONG).show();
                    Welcome.speak(getString(R.string.action_data_warning));

                    Intent share = new Intent(getContext(), ArchiveReport.class);
                    share.putExtra("namespace", namespace);

                    getContext().startActivity(share);

                    break;

                case "search":
                    Toast.makeText(getContext(), getString(R.string.action_data_warning), Toast.LENGTH_LONG).show();
                    Welcome.speak(getString(R.string.action_data_warning));

                    Intent search = new Intent(Intent.ACTION_SEND);
                    search.setType("text/html");
                    //intent.putExtra(Intent.EXTRA_EMAIL, "");
                    search.putExtra(Intent.EXTRA_SUBJECT, "Bestand");
                    search.putExtra(Intent.EXTRA_TEXT, body());

                    startActivity(Intent.createChooser(search, "Send Email"));

                    break;
            }
        }
    };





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

            //StockUpDialog dialog = new StockUpDialog(expo(), model);
            //dialog.show(getChildFragmentManager(), "");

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
                Welcome.speak(model.getSubject());
            }
        }
    }
    private class CellEdit implements View.OnClickListener {

        @Override
        public void onClick(View v) {
            String id = v.getContentDescription().toString();
            UniversalModel model = expo().getStore().findModel(id);

            Welcome.speak(model.getSubject());



            UniversalModel focused = expo().getSelectedModel();

            if (focused == null) {
                expo().selectAndFocusModel(model);
                Welcome.speak(model.getSubject());
                return;
            }

            boolean isFocused = model.getId().equals(focused.getId());


            if (!isFocused) {
                expo().selectAndFocusModel(model);
                Welcome.speak(model.getSubject());
                return;
            }


            EditorFolder editor = new EditorFolder(expo(), ArchiveFragment.this, model);
            editor.show(getChildFragmentManager(), "");
        }
    }
    private class CellOpen implements View.OnClickListener {

        @Override
        public void onClick(View v) {
            String id = v.getContentDescription().toString();
            UniversalModel model = expo().getStore().findModel(id);

            boolean isFocused = id.equals(expo().getSelected());

            if (!isFocused) {

                expo().selectAndFocusModel(model);
                Welcome.speak(model.getSubject());
                return;
            }


            Intent open = new Intent(getActivity(), ArchiveDiagramActivity.class);
            open.putExtra("namespace", "model.xml");
            open.putExtra("folder", model.getContent());
            open.putExtra("title", model.getSubject());
            open.putExtra("symbol", model.getSymbol());
            //intent.putExtra("id", id);

            startActivity(open);
            Welcome.speak(model.getSubject());

            /*
            // ask for edit mode
            AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
            Dialog dialog = null;

            {
                //builder.setTitle(model.getSubject());
                //builder.setMessage(model.getContent());

                LinearLayout layout = new LinearLayout(getActivity());
                layout.setOrientation(LinearLayout.VERTICAL);

                Button option1 = new Button(getContext());
                option1.setText("View");

                Button option2 = new Button(getContext());
                option2.setText("Edit");

                layout.addView(option1);
                layout.addView(option2);


                option1.setOnClickListener(
                        v1 -> {

                            Intent intent = new Intent(getActivity(), ArchiveDiagramActivity.class);
                            intent.putExtra("namespace", "model.xml");
                            intent.putExtra("folder", model.getContent());
                            intent.putExtra("title", model.getSubject());
                            intent.putExtra("symbol", model.getSymbol());
                            //intent.putExtra("id", id);

                            startActivity(intent);
                        }
                );



                option2.setOnClickListener(
                        v2 -> {

                            Intent intent = new Intent(getActivity(), ArchiveDiagramEditActivity.class);
                            intent.putExtra("namespace", "model.xml");
                            intent.putExtra("folder", model.getContent());
                            intent.putExtra("title", model.getSubject());
                            intent.putExtra("symbol", model.getSymbol());
                            //intent.putExtra("id", id);

                            startActivity(intent);
                        }
                );


                builder.setView(layout);
            }




            dialog = builder.create();
            dialog.show();
             *///view/edit dialog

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

        UniversalModel source = expo().getStore().findModel(expo().getSelected());
        if (source == null) {
            Toast.makeText(getContext(), getString(R.string.report_select), Toast.LENGTH_SHORT).show();
            return false;
        }


        int p0 = findPosition(expo().getSelected());


        if (item.getTitle() == getString(R.string.dialog_selected_up)) {

            int p1 = p0 - 1;
            if (p1 < 0) { return false; }

            UniversalModel older = expo().getStore().getModelAt(p1);
            expo().getStore().swapModel(source, older);
            expo().setSelected(older.getId());

            expo().getStore().saveLocalModel(expo(), expo().getFolder());

            expo().redraw(true);
            expo().setFocus(expo().getSelected(), false);
        }

        if (item.getTitle() == getString(R.string.dialog_selected_down)) {

            int p1 = p0 + 1;
            if (p1 > expo().getStore().size() - 1) { return false; }


            UniversalModel younger = expo().getStore().getModelAt(p1);
            expo().getStore().swapModel(source, younger);
            expo().setSelected(younger.getId());

            expo().getStore().saveLocalModel(expo(), expo().getFolder());

            expo().redraw(true);
            expo().setFocus(expo().getSelected(), false);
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