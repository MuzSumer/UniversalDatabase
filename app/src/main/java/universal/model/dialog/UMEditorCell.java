package universal.model.dialog;

import android.app.Dialog;
import android.content.DialogInterface;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

import java.util.Random;

import universal.database.R;
import universal.model.impl.DiagramModel;
import universal.model.meta.Diagram;
import universal.model.meta.ResponsiveModel;
import universal.model.meta.UniversalModel;

public class UMEditorCell extends DialogFragment {


    Diagram diagram;
    ResponsiveModel parent;

    UniversalModel model;
    public UMEditorCell(Diagram set_diagram, ResponsiveModel set_parent, UniversalModel set_model) {
        diagram = set_diagram;
        parent = set_parent;
        model = set_model;
    }


    EditText title, subject, symbol_id;
    ImageView symbol;


    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {


        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());

        LayoutInflater inflater = requireActivity().getLayoutInflater();
        final View view = inflater.inflate(R.layout.um_dialog_cell, null);



        builder.setView(view);


        title = view.findViewById(R.id.model_title);
        subject = view.findViewById(R.id.model_subject);

        symbol = view.findViewById(R.id.model_symbol);
        symbol_id = view.findViewById(R.id.symbol_id);


        boolean create = model == null;

        if (create) {
            model = new DiagramModel();
            model.setId(diagram.getStore().getNewId());
            model.setSymbol("1");
        }


        title.setText(model.getTitle());
        subject.setText(model.getSubject());
        symbol_id.setText(model.getSymbol());

        symbol.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {

                UMEditorSymbol d = new UMEditorSymbol(diagram, symbol_id, symbol);
                d.show(getChildFragmentManager(), "");
            }

        });

        diagram.getStore().loadScaledImage(getContext(), symbol, model.getSymbol(), 80, 80);

        Button button = view.findViewById(R.id.button);
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Random random = new Random();
                int n = random.nextInt(1000);

                String ns = Integer.toString(n + 1);

                //set_symbol.setText(ns);
                symbol_id.setText(ns);

                //diagram.getStore().loadLocalImage(getContext(), symbol, ns);
                diagram.getStore().loadScaledImage(getContext(), symbol, ns, 80, 80);
            }
        });

        String okay = diagram.getContext().getString(R.string.dialog_add_confirm);
        builder.setPositiveButton(okay, (dialog, id) -> {

            model.setTitle(title.getText().toString());
            model.setSubject(subject.getText().toString());
            model.setSymbol(symbol_id.getText().toString());


            if (create) parent.submitNewModel(model);
            else parent.submitModel(model);

            //diagram.getStore().saveLocalModel(diagram, diagram.getFolder());
            //diagram.redraw(true);

        });


        String cancel = diagram.getContext().getString(R.string.dialog_cancel);
        builder.setNegativeButton(cancel, (dialog, id) -> {
            model = null;
            dialog.cancel();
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
    }//builder
}
