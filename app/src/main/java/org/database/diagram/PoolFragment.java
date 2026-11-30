package org.database.diagram;

import android.content.Intent;
import android.content.res.Resources;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Arrays;


import org.database.guide.TestDiagramActivity;
import org.universal.model.components.model.DiagramFragmentBase;
import org.universal.UniversalDiagramUtil;
import org.universal.database.R;

import org.universal.model.dialog.EditorProperties;
import org.universal.model.dialog.RemoveMany;
import org.universal.model.impl.DiagramExpose;
import org.universal.model.meta.UniversalModel;

/**
 * PoolFragment shows the model pool diagram
 */
public class PoolFragment extends DiagramFragmentBase {


    final static String namespace = "pool.xml";

    final static String folder = "";

    final static String version = "*";



    public void submitModel(UniversalModel model) {
        super.submitModel(model);
    }

    public void submitNewModel(UniversalModel model) {
        super.submitNewModel(model);
    }





    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.um_diagram, container, false);

        createDiagram(view, folder, namespace, version, R.layout.um_view_with_date);

        if (diagram().getStore().size() < 1) {
            for (int p=0; p<4; p++) {
                String ps = Integer.toString(p+1);

                UniversalModel model = diagram().getStore().createDefaultModel(ps, "Subject " + ps);
                model.setSymbol(UniversalDiagramUtil.randomSymbol());
            }
        }



        return view;
    }




    public void openModel(UniversalModel model) {
        super.openModel(model);
    }

    public void editModel(UniversalModel model) {
        super.editModel(model);

        Resources res = getResources();

        String[] array_type = res.getStringArray(R.array.type_speak);
        ArrayList<String> types = new ArrayList<>(Arrays.asList(array_type));


        String[] array_state = res.getStringArray(R.array.rating);
        ArrayList<String> states = new ArrayList<>(Arrays.asList(array_state));

        EditorProperties editor = new EditorProperties(diagram(), PoolFragment.this, model,
                types, states);
        editor.show(getChildFragmentManager(), "");
    }

    public void performAction(String action) {
        super.performAction(action);


        switch (action) {
            case "add":



                if (true) {
                    UniversalModel model = null;

                    Resources res = getContext().getResources();

                    String[] array_type = res.getStringArray(R.array.type);
                    ArrayList<String> types = new ArrayList<>(Arrays.asList(array_type));


                    String[] array_state = res.getStringArray(R.array.rating);
                    ArrayList<String> states = new ArrayList<>(Arrays.asList(array_state));


                    EditorProperties properties = new EditorProperties(diagram(), PoolFragment.this, model,
                            types, states);
                    properties.show(getChildFragmentManager(), "");
                }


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

    @Override
    public void restoreLastState() {
        super.restoreLastState();
    }

}
