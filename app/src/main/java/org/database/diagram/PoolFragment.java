package org.database.diagram;

import android.content.Intent;
import android.content.res.Resources;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;


import org.universal.model.components.Report;
import org.universal.model.components.base.DiagramFragmentBase;
import org.universal.UniversalDiagramUtil;
import org.universal.database.R;

import org.universal.model.dialog.RemoveMany;
import org.universal.model.dialog.Voice;
import org.universal.model.impl.DiagramExpose;
import org.universal.model.meta.UniversalDiagram;
import org.universal.model.meta.UniversalModel;

/**
 * PoolFragment shows the model pool diagram
 */
public class PoolFragment extends DiagramFragmentBase {

    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.um_diagram, container, false);

        UniversalDiagram diagram = createDiagram(null, view, "", "pool.xml", "*", R.layout.um_view_with_date);

        int max_models = 4;
        if (diagram().getStore().size() < 1) {
            for (int p=0; p<max_models; p++) {
                String ps = Integer.toString(p+1);

                UniversalModel model = diagram().getStore().createDefaultModel(ps, "Subject " + ps);
                model.setSymbol(UniversalDiagramUtil.randomSymbol());
            }
        }

        return view;
    }




    public void editModel(UniversalModel model) {
        //super.editModel(model);

        Resources res = getResources();

        String[] array_type = res.getStringArray(R.array.app_types);
        String[] array_state = res.getStringArray(R.array.app_states);

        editModelDialog(model, array_type, array_state);
    }

    public void openModel(UniversalModel model) {
        UniversalDiagramUtil.openCell(getActivity(), diagram().getFolder(), diagram().getStore().getNamespace(), diagram().getVersion(), model.getId());
    }

    public void performAction(String action) {


        switch (action) {
            case "add":

                UniversalModel model = null;

                Resources res = getContext().getResources();

                String[] array_type = res.getStringArray(R.array.app_types);
                String[] array_state = res.getStringArray(R.array.app_states);

                editModelDialog(model, array_type, array_state);

                break;

            case "remove":

                RemoveMany remove = new RemoveMany(diagram(), "");
                remove.show(getChildFragmentManager(), "remove");

                break;

            case "share":
                Toast.makeText(getContext(), getString(org.universal.model.R.string.report_generation), Toast.LENGTH_SHORT).show();
                Voice.speak(getString(org.universal.model.R.string.report_generation));

                Toast.makeText(getContext(), getString(org.universal.model.R.string.report_action_data_warning), Toast.LENGTH_LONG).show();
                Voice.say(getString(org.universal.model.R.string.report_action_data_warning));

                Intent share = new Intent(getContext(), Report.class);
                share.putExtra("name", getString(R.string.app_name));
                share.putExtra("folder", diagram().getFolder());
                share.putExtra("namespace", diagram().getStore().getNamespace());
                share.putExtra("version", diagram().getVersion());
                share.putExtra("title", "Report");

                startActivity(share);

                break;

            case "search":
                Toast.makeText(getContext(), getString(org.universal.model.R.string.report_action_data_warning), Toast.LENGTH_LONG).show();
                Voice.say(getString(org.universal.model.R.string.report_action_data_warning));

                Intent search = new Intent(Intent.ACTION_SEND);
                search.setType("text/html");
                //intent.putExtra(Intent.EXTRA_EMAIL, "");
                search.putExtra(Intent.EXTRA_SUBJECT, "Bestand");
                search.putExtra(Intent.EXTRA_TEXT, body());

                startActivity(Intent.createChooser(search, "Send Email"));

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

}
