package org.universal.model.dialog;

import android.app.Dialog;
import android.content.DialogInterface;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.view.ContextThemeWrapper;
import androidx.fragment.app.DialogFragment;

import org.universal.database.R;
import org.universal.model.meta.UniversalDiagram;
import org.universal.model.meta.UniversalModel;

import java.io.File;


public class RemoveFolder extends DialogFragment {

    UniversalDiagram diagram;

    public RemoveFolder(UniversalDiagram activity) {
        diagram = activity;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {

        //new ContextThemeWrapper(diagram.getContext(), R.style.Theme_Vision_Dialog)
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());


        LayoutInflater inflater = requireActivity().getLayoutInflater();
        final View view = inflater.inflate(R.layout.um_dialog_folder_delete, null);


        builder.setView(view);

        RadioButton rb = view.findViewById(R.id.selected);


        // set model
        UniversalModel model = diagram.getSelectedModel();
        rb.setText(model.getSubject());





        // add all store subjects
        /*

        Spinner spinner = view.findViewById(R.id.dialog_selection);
        ArrayList<String> subjects = new ArrayList<>();
        for (UniversalModel model : diagram.getStore().getModels()) {


            if (model.getDate().isEmpty()) continue;

            String s = model.getSubject();
            if (s.isEmpty()) s = model.getTitle();
            if (s.isEmpty()) s = model.getId();

            subjects.add(s);
        }


        SpinnerAdapter adapter = new ArrayAdapter<>(diagram.getContext(), R.layout.um_quick_edit, subjects);
        spinner.setAdapter(adapter);
         */




        String cancel = getString(R.string.dialog_cancel);
        builder.setNegativeButton(cancel, (dialog, which) -> dialog.cancel());

        String okay = getString(R.string.dialog_add_confirm);
        builder.setPositiveButton(okay, (dialog, which) -> {

            dialog.dismiss();

            if (!rb.isChecked()) {
                Toast.makeText(getContext(), R.string.record_select, Toast.LENGTH_LONG).show();
                return;
            }

            //int index = spinner.getSelectedItemPosition();
            //if (index < 0) return;


            String folder = model.getTargets();


            diagram.getStore().removeModel(model.getId());

            File home = diagram.getContext().getFilesDir();
            File dir = new File(home, folder);

            if (dir.exists()) {
                removeFiles(dir);
            }

            diagram.getStore().saveModel(diagram); // main


            diagram.setFocus(null, false);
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


    private void removeFiles(@NonNull File folder) {


        if (folder.isDirectory()) {

            int size = folder.listFiles().length;
            for (int p=size-1; p>-1; p--) {

                File f = folder.listFiles()[p];
                //String s = f.getAbsolutePath();

                f.delete();
            }
        }


        folder.delete();
    }
}
