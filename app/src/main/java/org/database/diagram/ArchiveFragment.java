package org.database.diagram;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import org.universal.model.components.model.DiagramFragmentBase;
import org.universal.UniversalDiagramUtil;
import org.universal.database.R;

import org.universal.model.components.ArchiveActivity;
import org.universal.model.dialog.EditorFolder;
import org.universal.model.dialog.RemoveFolder;
import org.universal.model.impl.DiagramExpose;
import org.universal.model.meta.UniversalModel;

/**
 * ArchiveFragment manages expose stored in folders
 */
public class ArchiveFragment extends DiagramFragmentBase {


    final static String namespace = "archive.xml";

    final static String folder = "";

    final static String version = "*";








    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {


        View view = inflater.inflate(R.layout.um_diagram, container, false);
        createDiagram(view, folder, namespace, version, R.layout.um_view_with_date);


        return view;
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
        EditorFolder editor = new EditorFolder(diagram(), ArchiveFragment.this, model);
        editor.show(getChildFragmentManager(), "");
    }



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


                EditorFolder add = new EditorFolder(diagram(), ArchiveFragment.this, model);
                add.show(getChildFragmentManager(), "");

                break;

            case "remove":

                RemoveFolder remove = new RemoveFolder(diagram());
                remove.show(getChildFragmentManager(), "remove");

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
        UniversalDiagramUtil.loadSymbolAsset(getContext(), mv.getImage(), model.getSymbol());


        // date
        mv.getDate().setOnClickListener(v -> {});


    }//custom

    @Override
    public void restoreLastState() {
        super.restoreLastState();
    }

}