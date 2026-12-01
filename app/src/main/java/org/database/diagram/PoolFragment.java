package org.database.diagram;

import android.content.res.Resources;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;


import org.universal.model.components.model.DiagramFragmentBase;
import org.universal.UniversalDiagramUtil;
import org.universal.database.R;

import org.universal.model.dialog.RemoveMany;
import org.universal.model.impl.DiagramExpose;
import org.universal.model.meta.UniversalDiagram;
import org.universal.model.meta.UniversalModel;

/**
 * PoolFragment shows the model pool diagram
 */
public class PoolFragment extends DiagramFragmentBase {

    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.um_diagram, container, false);

        UniversalDiagram diagram = createDiagram(view, "", "pool.xml", "*", R.layout.um_view_with_date);

        if (diagram().getStore().size() < 1) {
            for (int p=0; p<4; p++) {
                String ps = Integer.toString(p+1);

                UniversalModel model = diagram().getStore().createDefaultModel(ps, "Subject " + ps);
                model.setSymbol(UniversalDiagramUtil.randomSymbol());
            }
        }

        return view;
    }




    public void editModel(UniversalModel model) {
        super.editModel(model);

        Resources res = getResources();

        String[] array_type = res.getStringArray(R.array.types);
        String[] array_state = res.getStringArray(R.array.states);

        editModelDialog(model, array_type, array_state);
    }

    public void performAction(String action) {
        super.performAction(action);

        switch (action) {
            case "add":

                UniversalModel model = null;

                Resources res = getContext().getResources();

                String[] array_type = res.getStringArray(R.array.types);
                String[] array_state = res.getStringArray(R.array.states);

                editModelDialog(model, array_type, array_state);

                break;

            case "remove":

                RemoveMany remove = new RemoveMany(diagram(), "");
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

        {
            String subject = model.getSubject() + " " + model.getContent();
            mv.getSubject().setText(subject);
        }//subject




        // model editor
        mv.getImage().setOnClickListener(editCell());

        UniversalDiagramUtil.loadSymbolAsset(getContext(), mv.getImage(), model.getSymbol());


        // date
        mv.getDate().setOnClickListener(v -> {});


    }//custom

}
