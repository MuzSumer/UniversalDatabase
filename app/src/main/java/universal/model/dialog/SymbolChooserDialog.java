package universal.model.dialog;

import android.app.Dialog;
import android.content.DialogInterface;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;

import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;
import androidx.gridlayout.widget.GridLayout;

import universal.database.R;
import universal.model.meta.Diagram;

public class SymbolChooserDialog extends DialogFragment {

    Diagram diagram;
    String id;

    ImageView image;
    public SymbolChooserDialog(Diagram set_diagram, String set_id, ImageView set_image) {
        diagram = set_diagram;
        id = set_id;
        image = set_image;
    }


    GridLayout samples;
    GridLayout symbols;

    String selected_symbol = "";

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {

        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());

        LayoutInflater inflater = requireActivity().getLayoutInflater();
        final View view = inflater.inflate(R.layout.symbol_chooser, null);

        builder.setView(view);


        samples = view.findViewById(R.id.grid_samples);
        symbols = view.findViewById(R.id.grid_symbols);


        populateSymbols();



        String okay = diagram.getContext().getString(R.string.dialog_add_confirm);
        builder.setPositiveButton(okay, (dialog, id) -> {

            image.setImageResource(R.drawable.database_icon);

        });


        String cancel = diagram.getContext().getString(R.string.dialog_cancel);
        builder.setNegativeButton(cancel, (dialog, id) -> {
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
    }

    private void populateSymbols() {
        for (int i=1; i<155; i++) {
            String ii = Integer.toString(i);

            ImageView iv = new ImageView(getContext());
            iv.setContentDescription(ii);

            iv.setMinimumWidth(80);
            iv.setMinimumHeight(80);

            diagram.getStore().loadLocalImage(diagram.getContext(), iv, ii);


            symbols.addView(iv);

            iv.setOnClickListener(click_symbol);
        }
    }

    View.OnClickListener click_symbol = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            String id = v.getContentDescription().toString();

            if (samples.getChildCount() == 8) return;

            for (int p=0; p<samples.getChildCount(); p++) {
                View sample = samples.getChildAt(p);
                String sid = sample.getContentDescription().toString();
                if (sid == id) return;
            }


            ImageView iv = new ImageView(getContext());
            iv.setContentDescription(id);

            iv.setMinimumWidth(80);
            iv.setMinimumHeight(80);

            iv.setMaxWidth(80);
            iv.setMaxHeight(80);

            diagram.getStore().loadLocalImage(diagram.getContext(), iv, id);


            samples.addView(iv);

            iv.setOnClickListener(click_sample);
        }
    };


    View.OnClickListener click_sample = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            String id = v.getContentDescription().toString();
            selected_symbol = id;

            for (int p=0; p<samples.getChildCount(); p++) {
                View sample = samples.getChildAt(p);
                String sid = sample.getContentDescription().toString();

                sample.setBackground(null);
                if (sid == id) sample.setBackgroundResource(R.drawable.app_rbox_focused);
            }
            v.setBackgroundResource(R.drawable.app_rbox_focused);
        }
    };

}
