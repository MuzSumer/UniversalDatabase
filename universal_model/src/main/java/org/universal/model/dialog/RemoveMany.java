package org.universal.model.dialog;

import android.app.Dialog;
import android.content.DialogInterface;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

import org.universal.model.R;
import org.universal.model.meta.UniversalDiagram;
import org.universal.model.meta.UniversalModel;

import java.io.File;


public class RemoveMany extends DialogFragment {

    UniversalDiagram diagram;


    LinearLayout selection;
    boolean mode;

    String folder;

    public RemoveMany(UniversalDiagram set_diagram, String set_folder) {
        diagram = set_diagram;
        folder = set_folder;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {

        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());



        LayoutInflater inflater = requireActivity().getLayoutInflater();
        final View view = inflater.inflate(R.layout.um_dialog_selection_multi, null);



        builder.setView(view);



        selection = view.findViewById(R.id.dialog_selection);

        CheckBox modebox = view.findViewById(R.id.dialog_mode);
        this.mode = modebox.isActivated();



        modebox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            this.mode = isChecked;
            refreshSelection(diagram, this.mode);
        });


        for (UniversalModel model : diagram.getStore().getModels()) {
            if (model.getDate().isEmpty()) continue;

            CheckBox checkbox = new CheckBox(getContext());
            checkbox.setTextColor(Color.LTGRAY);
            checkbox.setContentDescription(model.getId());
            //checkbox.setText(model.getSubject());

            selection.addView(checkbox);
        }

        refreshSelection(diagram, this.mode);


        String cancel = getContext().getString(R.string.dialog_action_cancel);
        builder.setNegativeButton(cancel, (dialog, which) -> dialog.cancel());

        String okay = getContext().getString(R.string.dialog_action_add_confirm);
        builder.setPositiveButton(okay, (dialog, which) -> {

            dialog.dismiss();

            for (int cb=0; cb<selection.getChildCount(); cb++) {

                CheckBox checkbox = (CheckBox) selection.getChildAt(cb);

                if (checkbox.isChecked()) {
                    String id = checkbox.getContentDescription().toString();
                    UniversalModel model = diagram.getStore().findModel(id);

                    diagram.getStore().removeModel(id);

                    File dir = diagram.getContext().getFilesDir();
                    if (!folder.isEmpty()) dir = new File(dir, folder);

                    File img = new File(dir, model.getId() + ".png");
                    if (img.exists()) {
                        img.delete();
                    }
                }
            }


            // cleanup
            int p = 100;
            for (UniversalModel model : diagram.getStore().getModels()) {
                model.setId(Integer.toString(p));
                p++;
            }

            diagram.getStore().saveModel(diagram);

            diagram.setFocus("", false);
            diagram.redraw(true);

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


        return dialog;
    }


    private void refreshSelection(UniversalDiagram diagram, boolean mode) {

        for (int p=0; p<selection.getChildCount(); p++) {
            CheckBox checkbox = (CheckBox) selection.getChildAt(p);
            String id = checkbox.getContentDescription().toString();

            UniversalModel model = diagram.getStore().findModel(id);

            /*
            String s = "";

            if (!mode) s = model.getSubject();
            if (s.isEmpty()) s = model.getTitle();
            if (s.isEmpty()) s = model.getId();
             */


            checkbox.setText(model.getSubject());
            checkbox.setChecked(mode);

        }
    }



}
