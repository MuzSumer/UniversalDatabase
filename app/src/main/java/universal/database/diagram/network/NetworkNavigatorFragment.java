package universal.database.diagram.network;

import android.content.DialogInterface;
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
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AlertDialog;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Arrays;

import universal.database.R;
import universal.database.Welcome;
import universal.database.report.ArchiveReport;
import universal.model.DiagramUtil;
import universal.model.dialog.EditorProperties;
import universal.model.impl.DiagramExpose;
import universal.model.impl.DiagramModel;
import universal.model.impl.DiagramStore;
import universal.model.impl.SoftwareDiagram;
import universal.model.meta.Diagram;
import universal.model.meta.ResponsiveModel;
import universal.model.meta.Store;
import universal.model.meta.UniversalModel;

/**
 * NetworkNavigator shows e sectioned list of models
 */
public class NetworkNavigatorFragment extends Fragment implements ResponsiveModel {


    final static String namespace = "navigator.xml";

    Diagram expo;
    public Diagram expo() { return expo; }


    DiagramExpose master;
    public DiagramExpose master() { return master; }




    @RequiresApi(api = Build.VERSION_CODES.Q)
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        /*
        View view = inflater.inflate(R.layout.fragment_4navigator, container, false);


        createStore(view.findViewById(R.id.diagram), view.findViewById(R.id.scroll));

        registerActions(view);

         */

        SoftwareDiagram sd = new SoftwareDiagram(getContext());
        View view = sd.creteDiagram();

        //createStore(findViewById(R.id.diagram), findViewById(R.id.scroll));
        createStore(sd.getDiagram(), sd.getScroll());

        //setContentView(R.layout.activity_diagram_drawer);
        //setContentView(view);

        String i = getString(R.string.diagram_notice2);
        sd.getInfo().setText(i);


        registerActions(sd);


        LinearLayoutManager manager = new LinearLayoutManager(getActivity());
        expo().getDiagram().setLayoutManager(manager);


        expo().getDiagram().setAdapter(
                expo().createModelAdapter(NetworkNavigatorFragment.this, R.layout.view_with_section)
        );

        return view;
    }


    private void createStore(RecyclerView diagram, NestedScrollView scroll) {
        expo = new DiagramExpose(getContext(), diagram, scroll);

        Store store = new DiagramStore(expo(), namespace);
        expo().createStore(store, namespace, "");

        expo().getStore().close();



        master = new DiagramExpose(getContext(), null, null);

        store = new DiagramStore(master(), "network.xml");
        master().createStore(store, "network.xml", "");

        UniversalModel master = master().getStore().findModel(expo().getStore().getRootId());

        if (master != null) {
            UniversalModel root = new DiagramModel();

            expo().getStore().copyModel(master, root);
            root.setId(master.getId());

            expo().getStore().addModel(root);
        }

        expo().getStore().saveLocalModel(expo(), expo().getFolder());
    }


    public void submitModel(UniversalModel model) {
        expo().getStore().saveLocalModel(expo(), expo().getFolder());
        expo().redraw(true);

        UniversalModel master = master().getStore().findModel(model.getId());

        if (master != null) {
            expo().getStore().copyModel(model, master);
            master().getStore().saveLocalModel(master(), master().getFolder());
        }
    }

    public void submitNewModel(UniversalModel model) {

        UniversalModel home = null;

        model.setId(master().getStore().getNewId());
        expo().getStore().addModel(model);


        UniversalModel source = expo().getSelectedModel();
        if (source != null) {

            // the source diagram parent
            home = master().getStore().findModel(source.getId());

            // add new target
            String targets = source.getTargets();
            if (targets.isEmpty()) targets = model.getId();
            else targets += "," + model.getId();
            source.setTargets(targets);
        }

        // create a new model for the source diagram
        UniversalModel master = new DiagramModel();
        master.setId(model.getId());

        // copy the new model
        expo().getStore().copyModel(model, master);
        master().getStore().addModel(master);

        // add new target to source diagram
        if (home != null) {
            String targets = home.getTargets();
            if (targets.isEmpty()) targets = model.getId();
            else targets += "," + model.getId();
            home.setTargets(targets);
        }

        // save changes
        master().getStore().saveLocalModel(master(), master().getFolder());
        expo().getStore().saveLocalModel(expo(), expo().getFolder());

        if (source != null) {
            hideTargets(source);
            showTargets(source);
        }

        expo().selectAndFocusModel(model);
        expo().redraw(true);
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

                    UniversalModel model = new DiagramModel();

                    model.setTitle("title");
                    model.setSubject("subject");



                    model.setSymbol(DiagramUtil.randomSymbol(1000));

                    submitNewModel(model);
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

                        UniversalModel model = expo().getSelectedModel();
                        if (model == null) return;

                        expo().removeTree(model);

                        model = master().getStore().findModel(model.getId());
                        if (model != null) master().removeTree(model);


                        expo().getStore().saveLocalModel(expo(), expo().getFolder());
                        master().getStore().saveLocalModel(master(), master().getFolder());

                        expo().redraw(true);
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
        sd.addL("search", android.R.drawable.ic_dialog_email);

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
                    UniversalModel model = new DiagramModel();

                    model.setTitle("title");
                    model.setSubject("subject");



                    model.setSymbol(DiagramUtil.randomSymbol(1000));

                    submitNewModel(model);

                    break;

                case "remove":

                    AlertDialog.Builder builder = new AlertDialog.Builder(getContext());

                    final TextView notice = new TextView(getContext());

                    String warning = getString(R.string.record_delete_warning);
                    notice.setText(warning);
                    notice.setPadding(24, 24, 24, 24);

                    builder.setView(notice);

                    String okay = getString(R.string.dialog_add_confirm);
                    builder.setPositiveButton(okay, (dialog, id) -> {

                        dialog.dismiss();

                        UniversalModel selected = expo().getSelectedModel();
                        if (selected == null) return;

                        expo().removeTree(selected);

                        selected = master().getStore().findModel(selected.getId());
                        if (selected != null) master().removeTree(selected);


                        expo().getStore().saveLocalModel(expo(), expo().getFolder());
                        master().getStore().saveLocalModel(master(), master().getFolder());

                        expo().redraw(true);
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



    int more = android.R.drawable.ic_media_play;
    int less = android.R.drawable.arrow_down_float;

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

        int level = modelLevel(model);

        //String space = "·".repeat(2*level);
        String space = " ".repeat(2*level);

        mv.getSpacer().setText(space);
        //mv.getSpacer().setWidth(16*level);


        String targets = model.getTargets();

        if (targets.isEmpty()) {
            mv.getSection().setImageResource(0);
        } else {


            if (isExpanded(model)) mv.getSection().setImageResource(less);
            else mv.getSection().setImageResource(more);

        }

        mv.getSection().setContentDescription(model.getId());
        mv.getSection().setOnClickListener(navigateCell());


        mv.itemView.setOnClickListener(openCell());


        {
            mv.getTitle().setText(model.getTitle());
            mv.getSubject().setTooltipText(model.getContent());
            mv.getSubject().setOnClickListener(openCell());

            mv.getSubject().setTooltipText(model.getId());

        }//subject

        {
            mv.getTags().setTextColor(Color.GRAY);
            //mv.getTags().setTextColor(getColor(getContext(), android.R.color.system_primary_light));

            //mv.getTags().setText(model.getTags());
        }//tags




        // model editor
        mv.getImage().setOnClickListener(editCell());
        expo().getStore().loadLocalImage(getContext(), mv.getImage(), model.getSymbol());

    }//custom




    @Override
    public void onCreateContextMenu(@NonNull ContextMenu menu, @NonNull View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);

        menu.add(0, v.getId(), 0, getString(R.string.dialog_selected_up));
        menu.add(0, v.getId(), 0, getString(R.string.dialog_selected_down));
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {

        UniversalModel source = expo.getStore().findModel(expo.getSelected());
        if (source == null) {
            Toast.makeText(getContext(), getString(R.string.report_select), Toast.LENGTH_SHORT).show();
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





    private void showTargets(UniversalModel model) {

        int position = 0;

        // find position
        int i = 0;
        for (UniversalModel im : expo().getStore().getModels()) {
            if (im.getId().equals(model.getId())) position = i+1;
            i++;
        }

        // add target
        String targets = model.getTargets();

        String[] list = targets.split(",");

        for (String target_id : list) {
            if (!target_id.isEmpty()) {
                UniversalModel master = master().getStore().findModel(target_id);

                if (master != null) {
                    UniversalModel newmodel = new DiagramModel();

                    expo().getStore().copyModel(master, newmodel);
                    newmodel.setId(target_id);

                    expo().getStore().insertModel(position++, newmodel);
                }

            }//empty
        }//list

    }

    private void hideTargets(UniversalModel model) {
        String targets = model.getTargets();

        String[] list = targets.split(",");

        for (String target_id : list) {
            if (!target_id.isEmpty()) {


                UniversalModel target = expo().getStore().findModel(target_id);
                if (target != null) {
                    hideTargets(target);

                    //expo().getStore().removeModel(target_id); removes references
                    expo().getStore().getModels().remove(target);
                }

            }//empty
        }//list

        expo().getStore().saveLocalModel(expo(), expo().getFolder());
        expo().redraw(true);
    }




    private boolean isExpanded(UniversalModel model) {

        String targets = model.getTargets();

        if (targets.isEmpty()) return false;

        boolean expanded = true;
        String[] list = targets.split(",");

        for (String target_id : list) {
            if (!target_id.isEmpty()) {
                UniversalModel target = expo().getStore().findModel(target_id);

                if (target == null) expanded = false;
            }//empty
        }//list

        return expanded;
    }

    private int modelLevel(UniversalModel model) {
        int level = 0;

        UniversalModel source = expo().getStore().findSource(model.getId());

        while (source != null) {
            level++;
            source = expo().getStore().findSource(source.getId());
        }

        return level;
    }





    private class CellNavigate implements View.OnClickListener {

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


            String targets = model.getTargets();
            if (targets.isEmpty()) return;

            if (isExpanded(model)) hideTargets(model);
            else showTargets(model);

            expo().getStore().saveLocalModel(expo(), expo().getFolder());
            expo().redraw(true);
        }
    }
    private class CellSelect implements View.OnClickListener {

        @Override
        public void onClick(View v) {
            String id = v.getContentDescription().toString();
            UniversalModel model = expo().getStore().findModel(id);


            boolean focused = id.equals(expo().getSelected());

            expo().setFocus(id, false);

            if (!focused) {

                expo().selectAndFocusModel(model);
                Welcome.speak(model.getSubject());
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
                expo().setFocus(model.getId(), false);
                expo().redraw(false);
                Welcome.speak(model.getSubject());
                return;
            }

            boolean isFocused = model.getId().equals(focused.getId());


            if (!isFocused) {
                expo().setFocus(model.getId(), false);
                expo().redraw(true);
                Welcome.speak(model.getSubject());
                return;
            }


            Resources res = getContext().getResources();

            String[] array_type = res.getStringArray(R.array.type_speak);
            ArrayList<String> types = new ArrayList<>(Arrays.asList(array_type));


            String[] array_state = res.getStringArray(R.array.state);
            ArrayList<String> states = new ArrayList<>(Arrays.asList(array_state));

            EditorProperties editor = new EditorProperties(expo(), NetworkNavigatorFragment.this, types, states, model);
            editor.show(getChildFragmentManager(), "");
        }
    }
    private class CellOpen implements View.OnClickListener {

        @Override
        public void onClick(View v) {
            String id = v.getContentDescription().toString();
            UniversalModel model = expo().getStore().findModel(id);

            if (!expo().getSelected().equals(id)) {

                expo().setFocus(id, false);

                Welcome.speak(model.getSubject());
                return;
            }


            DiagramUtil.openCell(getActivity(), namespace, "", id);
        }
    }



    private final CellSelect selectCell = new CellSelect();
    private final CellEdit editCell = new CellEdit();
    private final CellOpen openCell = new CellOpen();
    private final CellNavigate navigateCell = new CellNavigate();

    public View.OnClickListener navigateCell() { return navigateCell; }
    public View.OnClickListener selectCell() { return selectCell; }
    public View.OnClickListener openCell() { return openCell; }
    public View.OnClickListener editCell() { return editCell; }

}