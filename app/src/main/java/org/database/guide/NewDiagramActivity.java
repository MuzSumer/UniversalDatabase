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
import org.universal.model.components.model.ActivitySuperClass;
import org.universal.model.components.ArchiveActivity;
import org.universal.model.dialog.EditorFolder;
import org.universal.model.dialog.EditorProperties;
import org.universal.model.dialog.RemoveFolder;
import org.universal.model.impl.DiagramExpose;
import org.universal.model.meta.UniversalModel;

import java.util.ArrayList;
import java.util.Arrays;

public class NewDiagramActivity extends ActivitySuperClass {

    final static String namespace = "temp.xml";

    final static String folder = "TEMP";

    final static String version = "*";


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(false);
            //actionBar.setTitle(title);
        }


        View view = getLayoutInflater().inflate(R.layout.um_diagram, null);
        ViewCompat.setOnApplyWindowInsetsListener(view, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        createDiagram(view, folder, namespace, version, R.layout.um_view_with_date);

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
        super.editModel(model);
        EditorFolder editor = new EditorFolder(diagram(), NewDiagramActivity.this, model);
        editor.show(getSupportFragmentManager(), "");
    }

    public void selectModel(UniversalModel model) { super.selectModel(model); }


    public void submitModel(UniversalModel model) {
        super.submitModel(model);
    }

    public void submitNewModel(UniversalModel model) {
        super.submitNewModel(model);
    }




    public void performAction(String action) {
        switch (action) {

            case "add":
                UniversalModel model = null;


                if (true) {  // edit folder

                    EditorFolder add = new EditorFolder(diagram(), NewDiagramActivity.this, model);
                    add.show(getSupportFragmentManager(), "");

                } else { // edit model

                    Resources res = getResources();

                    String[] array_type = res.getStringArray(R.array.type_speak);
                    ArrayList<String> types = new ArrayList<>(Arrays.asList(array_type));


                    String[] array_state = res.getStringArray(R.array.rating);
                    ArrayList<String> states = new ArrayList<>(Arrays.asList(array_state));

                    EditorProperties editor = new EditorProperties(diagram(), NewDiagramActivity.this, model,
                            types, states);
                    editor.show(getSupportFragmentManager(), "");
                }
                break;

            case "remove":

                RemoveFolder remove = new RemoveFolder(diagram());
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