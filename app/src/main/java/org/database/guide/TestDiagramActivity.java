package org.database.guide;

import android.content.Intent;
import android.content.res.Resources;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.ActionBar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.RecyclerView;

import org.universal.UniversalDiagramUtil;
import org.universal.database.R;
import org.universal.model.components.model.DiagramActivityBase;
import org.universal.model.components.ArchiveActivity;
import org.universal.model.dialog.RemoveMany;
import org.universal.model.dialog.Voice;
import org.universal.model.impl.DiagramExpose;
import org.universal.model.meta.UniversalDiagram;
import org.universal.model.meta.UniversalModel;

public class TestDiagramActivity extends DiagramActivityBase {

    final static String namespace = "temp.xml";

    final static String folder = "TEMP";

    final static String version = "*";

    UniversalDiagram diagram;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Voice.setup(getApplicationContext());

        Voice.shake(getApplicationContext());


        View view = getLayoutInflater().inflate(R.layout.um_diagram_drawer, null);
        // um_diagram, um_diagram_light, um_diagram_drawer um_diagram_with_actions


        if (false) { // not for drawer
            ViewCompat.setOnApplyWindowInsetsListener(view, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });
        }

        setContentView(view);

        diagram = createDiagram(view, folder, namespace, version, R.layout.um_view_with_content_and_date);
        // um_view_simple, um_view_with_date, um_view_with_content
        // um_view_with_content_and_date, um_view_with_section


        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(false);

            actionBar.setSubtitle(folder + "/" + namespace + ", v: " + diagram().getVersion());
        }

        UniversalModel model = diagram().getStore().createDefaultModel("title", "subject");
        model.setSymbol("3");
        model.setContent("every time you test, a new model is created");

        diagram().getStore().saveModel(diagram);
        diagram().redraw(false);

        Voice.shutterClick();
    }


    public void openModel(UniversalModel model) {
        super.openModel(model);

        Intent open = new Intent(getActivity(), ArchiveActivity.class);
        open.putExtra("namespace", "model.xml");
        open.putExtra("folder", model.getContent());
        open.putExtra("title", model.getSubject());
        open.putExtra("symbol", model.getSymbol());
        //intent.putExtra("id", id);

        startActivity(open);
    }

    public void editModel(UniversalModel model) {

        Resources res = getResources();
        String[] array_types = res.getStringArray(R.array.first);
        String[] array_states = res.getStringArray(R.array.second);

        editModelDialog(model, array_types, array_states);
    }




    public void performAction(String action) {
        super.performAction(action); // sharing

        switch (action) {

            case "add":
                UniversalModel model = diagram().getSelectedModel();


                Resources res = getResources();
                String[] array_types = res.getStringArray(R.array.first);
                String[] array_states = res.getStringArray(R.array.second);

                editModelDialog(model, array_types, array_states);
                //editFolderDialog(model);

                break;

            case "remove":

                RemoveMany remove = new RemoveMany(diagram(), folder);
                remove.show(getSupportFragmentManager(), "remove");

                break;

        }
    }



    public void customizeModelView(RecyclerView.ViewHolder set_mv, UniversalModel model) {

        super.customizeModelView(set_mv, model);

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

        // model editor
        mv.getImage().setOnClickListener(editCell());
        UniversalDiagramUtil.loadSymbolAsset(getApplicationContext(), mv.getImage(), model.getSymbol());

    }//custom

    @Override
    public void restoreLastState() {
        super.restoreLastState();
    }

}