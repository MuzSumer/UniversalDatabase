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

import org.database.diagram.editors.ArchiveActivity;
import org.universal.model.components.Report;
import org.universal.model.components.base.DiagramFragmentBase;
import org.universal.UniversalDiagramUtil;
import org.universal.database.R;

import org.universal.model.dialog.RemoveFolder;
import org.universal.model.dialog.RemoveMany;
import org.universal.model.dialog.Voice;
import org.universal.model.impl.DiagramExpose;
import org.universal.model.meta.UniversalDiagram;
import org.universal.model.meta.UniversalModel;

/**
 * ArchiveFragment manages expose stored in folders
 */
public class ArchiveFragment extends DiagramFragmentBase {



    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {


        View view = inflater.inflate(R.layout.um_diagram, container, false);

        UniversalDiagram diagram = createDiagram(view, "", "archive.xml", "*", R.layout.um_view_with_date);


        return view;
    }


    public void openModel(UniversalModel model) {
        super.openModel(model);

        Intent open = new Intent(getActivity(), ArchiveActivity.class);
        open.putExtra("folder", model.getContent());
        open.putExtra("namespace", "model.xml");
        open.putExtra("version", diagram().getVersion());
        open.putExtra("title", model.getSubject());
        open.putExtra("symbol", model.getSymbol());
        open.putExtra("id", diagram().getSelected());

        startActivity(open);
    }

    public void editModel(UniversalModel model) {
        super.editFolderDialog(model);
    }







    public void performAction(String action) {


        switch (action) {
            case "add":

                UniversalModel model = null;


                editFolderDialog(model);

                break;

            case "remove":

                RemoveFolder remove = new RemoveFolder(diagram());
                remove.show(getChildFragmentManager(), "remove");

                break;

            case "share":
                Toast.makeText(getContext(), getString(org.universal.model.R.string.report_generation), Toast.LENGTH_SHORT).show();
                Voice.speak(getString(org.universal.model.R.string.report_generation));

                Toast.makeText(getContext(), getString(org.universal.model.R.string.action_data_warning), Toast.LENGTH_LONG).show();
                Voice.say(getString(org.universal.model.R.string.action_data_warning));

                Intent share = new Intent(getContext(), Report.class);
                share.putExtra("name", getString(R.string.app_name));
                share.putExtra("folder", diagram().getFolder());
                share.putExtra("namespace", diagram().getStore().getNamespace());
                share.putExtra("version", diagram().getVersion());
                share.putExtra("title", "Report");

                startActivity(share);

                break;

            case "search":
                Toast.makeText(getContext(), getString(org.universal.model.R.string.action_data_warning), Toast.LENGTH_LONG).show();
                Voice.say(getString(org.universal.model.R.string.action_data_warning));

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

    }//custom

}