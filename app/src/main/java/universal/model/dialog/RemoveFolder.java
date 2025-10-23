package universal.model.dialog;

import android.app.Dialog;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.SpinnerAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.view.ContextThemeWrapper;
import androidx.fragment.app.DialogFragment;
import androidx.preference.PreferenceManager;

import java.io.File;
import java.util.ArrayList;

import universal.database.R;
import universal.model.impl.DiagramExpose;
import universal.model.meta.UniversalModel;


public class RemoveFolder extends DialogFragment {

    DiagramExpose diagram;

    public RemoveFolder(DiagramExpose activity) {
        diagram = activity;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {

        AlertDialog.Builder builder = new AlertDialog.Builder(diagram.getContext());;


        LayoutInflater inflater = requireActivity().getLayoutInflater();
        final View view = inflater.inflate(R.layout.folder_selection, null);


        builder.setView(view);



        Spinner spinner = view.findViewById(R.id.dialog_selection);
        ArrayList<String> subjects = new ArrayList<>();

        // add all store subjects
        for (UniversalModel model:diagram.getStore().getModels()) {


            String s = model.getSubject();
            if (s.isEmpty()) s = model.getTitle();
            if (s.isEmpty()) s = model.getId();

            subjects.add(s);
        }


        SpinnerAdapter adapter = new ArrayAdapter<>(diagram.getContext(), R.layout.item_quick_edit, subjects);
        spinner.setAdapter(adapter);



        String cancel = getString(R.string.dialog_cancel);
        builder.setNegativeButton(cancel, (dialog, which) -> dialog.cancel());

        String okay = getString(R.string.dialog_add_confirm);
        builder.setPositiveButton(okay, (dialog, which) -> {

            dialog.dismiss();


            int index = spinner.getSelectedItemPosition();
            if (index < 0) return;

            UniversalModel model = diagram.getStore().getModelAt(index);
            String folder = model.getTargets();


            diagram.getStore().removeModelPosition(index);

            File home = diagram.getContext().getFilesDir();
            File dir = new File(home, folder);

            if (dir.exists()) {
                removeFiles(dir);
            }

            diagram.getStore().saveLocalModel(diagram, ""); // main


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
