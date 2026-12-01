package org.universal.model.components.model;

import android.app.Activity;
import android.content.Intent;
import android.content.res.Resources;
import android.view.ContextMenu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.universal.model.R;
import org.universal.model.components.Report;
import org.universal.model.data.AndroidXMLConnector;
import org.universal.model.dialog.EditorFolder;
import org.universal.model.dialog.EditorProperties;
import org.universal.model.dialog.Voice;
import org.universal.model.impl.DiagramExpose;
import org.universal.model.impl.DiagramStore;
import org.universal.model.meta.ResponsiveModel;
import org.universal.model.meta.UniversalDiagram;
import org.universal.model.meta.UniversalModel;
import org.universal.model.meta.UniversalStore;

import java.util.ArrayList;
import java.util.Arrays;

public class DiagramActivityBase extends AppCompatActivity implements ResponsiveModel {

    protected DiagramExpose diagram;

    private static String folder = "temp";
    private static String namespace = "temp.xml";


    public UniversalDiagram diagram() { return diagram; }
    TextView info;
    public void setInfo(String value) { info.setText(value); }

    /**
     * Creates and initializes a UniversalDiagram instance.
     *
     * <p><b>Example usage:</b></p>
     * <pre>
     * UniversalDiagram diagram;
     * protected void onCreate(Bundle savedInstanceState) {
     *     super.onCreate(savedInstanceState);
     *     Voice.setup(getApplicationContext());
     *
     *     DIAGRAM: um_diagram, um_diagram_light, um_diagram_drawer, um_diagram_with_actions
     *     STYLE:   um_view_simple, um_view_with_date, um_view_with_content, um_view_with_content_and_date
     *
     *     View view = getLayoutInflater().inflate( DIAGRAM , null);
     *     setContentView(view);
     *
     *     diagram = createDiagram(view, folder, namespace, version, STYLE );
     * }
     * </pre>
     * 
     * @param view contentView
     * @param set_folder folder or empty
     * @param set_namespace "temp.xml"
     * @param version "*"
     * @param viewModel layout resource id, e.g., R.layout.um_view_simple
     * @return initialized UniversalDiagram
     */
    protected UniversalDiagram createDiagram(View view,
        String set_folder, String set_namespace, String version,
        int viewModel) {

        folder = set_folder;
        namespace = set_namespace;


        diagram = new DiagramExpose(getApplicationContext(), version, view.findViewById(R.id.diagram), view.findViewById(R.id.scroll));

        UniversalStore store = new DiagramStore(new AndroidXMLConnector(version), diagram, namespace);
        diagram.createStore(store, namespace, folder);

        registerActions(view);


        info = view.findViewById(R.id.textView);
        setInfo(getString(R.string.diagram_notice1));


        LinearLayoutManager manager = new LinearLayoutManager(getApplicationContext());
        diagram.getDiagram().setLayoutManager(manager);

        diagram.getDiagram().setAdapter(
                diagram.createModelAdapter(DiagramActivityBase.this, viewModel)
        );

        return diagram();
    }


    public void submitModel(UniversalModel model) {
        if (diagram() != null && diagram().getStore() != null) {
            diagram().getStore().saveModel(diagram());
            diagram().redraw(true);
        }
    }
    public void submitNewModel(UniversalModel model) {
        diagram().getStore().addModel(model);
        diagram().getStore().saveModel(diagram());
        diagram().redraw(true);
        diagram().selectAndFocusModel(model);
    }

    @Override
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

        //mv.itemView.setOnClickListener(openCell());


        // move model
        unregisterForContextMenu(mv.getImage());
        UniversalModel focused = diagram().getSelectedModel();
        if (focused != null) if (model.getId().equals(focused.getId())) registerForContextMenu(mv.getImage());
    }


    protected String body() {
        String body = "<username>\n\n";
        if (diagram() != null && diagram().getStore() != null) {
            for (UniversalModel model : diagram().getStore().getModels()) {
                body = body.concat("\n" + model.getSubject());
            }
        }
        return body;
    }


    /**
     * opens a dialog with your types and states
     * <pre>
     *     Resources res = getResources();
     *     String[] my_types = res.getStringArray(R.array.my_types);
     *     String[] my_states = res.getStringArray(R.array.my_states);
     *
     *     editModelDialog(model, array_types, array_states);
     * </pre>
     *
     * @param model
     * @param array_types
     * @param array_states
     */
    public void editModelDialog(UniversalModel model, String[] array_types, String[] array_states) {

        ArrayList<String> types = new ArrayList<>(Arrays.asList(array_types));
        ArrayList<String> states = new ArrayList<>(Arrays.asList(array_states));

        EditorProperties editor = new EditorProperties(diagram(), DiagramActivityBase.this, model,
                types, states);
        editor.show(getSupportFragmentManager(), "");
    }

    /**
     * opens the implemented Model Editor
     * you should always override editModel(UniversalModel model)
     * @param model
     */
    public void editModelInternalDialog(UniversalModel model) {

        Resources res = getResources();

        String[] array_type = res.getStringArray(R.array.types);
        ArrayList<String> types = new ArrayList<>(Arrays.asList(array_type));


        String[] array_state = res.getStringArray(R.array.states);
        ArrayList<String> states = new ArrayList<>(Arrays.asList(array_state));

        EditorProperties editor = new EditorProperties(diagram(), DiagramActivityBase.this, model,
                types, states);
        editor.show(getSupportFragmentManager(), "");

    }

    /**
     * An Editor for the Archive Folder
     * @param model
     */
    public void editFolderDialog(UniversalModel model) {
        EditorFolder add = new EditorFolder(diagram(), DiagramActivityBase.this, model);
        add.show(getSupportFragmentManager(), "");
    }
    @Override
    public void restoreLastState() {
    }

    @Override
    public Activity getActivity() { return this; }

    @Override
    public void manage() {}

    @Override
    public void load(String folder) {}

    @Override
    public void save(Intent intent) {}




    public void performAction(String action) {

        switch (action) {

            case "share":
                Toast.makeText(getApplicationContext(), getString(R.string.report_generation), Toast.LENGTH_SHORT).show();
                Voice.speak(getString(R.string.report_generation));

                Toast.makeText(getApplicationContext(), getString(R.string.action_data_warning), Toast.LENGTH_LONG).show();
                Voice.say(getString(R.string.action_data_warning));

                Intent share = new Intent(getApplicationContext(), Report.class);
                share.putExtra("namespace", namespace);
                share.putExtra("folder", folder);
                share.putExtra("title", "Report");

                startActivity(share);

                break;

            case "search":
                Toast.makeText(getApplicationContext(), getString(R.string.action_data_warning), Toast.LENGTH_LONG).show();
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


    public void selectModel(UniversalModel model) {

    }

    public void openModel(UniversalModel model) {}

    public void editModel(UniversalModel model) {
        editModelInternalDialog(model);
    }




    private class CellSelect implements View.OnClickListener {

        @Override
        public void onClick(View v) {
            String id = v.getContentDescription().toString();
            UniversalModel model = diagram().getStore().findModel(id);

            boolean focused = id.equals(diagram().getSelected());

            if (!focused) {
                diagram().selectAndFocusModel(model);
            }

            selectModel(model);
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


            editModel(model);
        }
    }
    private class CellOpen implements View.OnClickListener {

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



            openModel(model);
        }
    }


    private final CellSelect selectCell = new CellSelect();
    private final CellEdit editCell = new CellEdit();
    private final CellOpen openCell = new CellOpen();


    public View.OnClickListener selectCell() { return selectCell; }
    public View.OnClickListener openCell() { return openCell; }
    public View.OnClickListener editCell() { return editCell; }



    public int findPosition(String id) {
        int found = -1;
        if (diagram() == null || diagram().getStore() == null) return found;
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


    @Override
    public void onCreateContextMenu(@NonNull ContextMenu menu, @NonNull View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        menu.add(0, v.getId(), 0, getString(R.string.dialog_selected_up));
        menu.add(0, v.getId(), 0, getString(R.string.dialog_selected_down));
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        if (diagram() == null || diagram().getStore() == null) return false;
        UniversalModel source = diagram().getStore().findModel(diagram().getSelected());
        if (source == null) {
            Toast.makeText(getApplicationContext(), getString(R.string.report_select), Toast.LENGTH_SHORT).show();
            return false;
        }

        int p0 = findPosition(diagram().getSelected());

        CharSequence title = item.getTitle();
        if (title != null && title.equals(getString(R.string.dialog_selected_up))) {
            int p1 = p0 - 1;
            if (p1 < 0) { return false; }

            UniversalModel older = diagram().getStore().getModelAt(p1);
            diagram().getStore().swapModel(source, older);
            diagram().setSelected(older.getId());

            diagram().getStore().saveModel(diagram());

            diagram().redraw(true);
            diagram().setFocus(diagram().getSelected(), false);
            return true;
        }

        if (title != null && title.equals(getString(R.string.dialog_selected_down))) {
            int p1 = p0 + 1;
            if (p1 > diagram().getStore().size() - 1) { return false; }

            UniversalModel younger = diagram().getStore().getModelAt(p1);
            diagram().getStore().swapModel(source, younger);
            diagram().setSelected(younger.getId());

            diagram().getStore().saveModel(diagram());

            diagram().redraw(true);
            diagram().setFocus(diagram().getSelected(), false);
            return true;
        }

        return super.onContextItemSelected(item);
    }
}
