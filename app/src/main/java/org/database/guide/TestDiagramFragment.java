package org.database.guide;

import android.content.Intent;
import android.content.res.Resources;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import org.universal.UniversalDiagramUtil;
import org.universal.database.R;
import org.universal.model.components.ArchiveActivity;
import org.universal.model.components.model.DiagramFragmentBase;
import org.universal.model.dialog.RemoveFolder;
import org.universal.model.impl.DiagramExpose;
import org.universal.model.meta.UniversalModel;

public class TestDiagramFragment extends DiagramFragmentBase {

    final static String namespace = "temp.xml";

    final static String folder = "TEMP";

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
        Resources res = getResources();
        String[] array_types = res.getStringArray(R.array.first);
        String[] array_states = res.getStringArray(R.array.second);

        editModelDialog(model, array_types, array_states);
        //editFolderDialog(model);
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

                Resources res = getResources();
                String[] array_types = res.getStringArray(R.array.first);
                String[] array_states = res.getStringArray(R.array.second);

                editModelDialog(model, array_types, array_states);
                //editFolderDialog(model);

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

    }//custom

    @Override
    public void restoreLastState() {
        super.restoreLastState();
    }


}
