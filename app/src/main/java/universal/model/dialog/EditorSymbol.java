package universal.model.dialog;

import android.app.Dialog;
import android.content.DialogInterface;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;
import androidx.gridlayout.widget.GridLayout;

import universal.database.R;
import universal.model.UniversalDiagramUtil;
import universal.model.meta.UniversalDiagram;

public class EditorSymbol extends DialogFragment {

    final static int ISIZE = 104;

    String selected_symbol = "1";


    UniversalDiagram diagram;
    TextView symbol_text;

    ImageView image;

    GridLayout choices;
    GridLayout symbols;


    public EditorSymbol(UniversalDiagram set_diagram, TextView set_symboltext, ImageView set_image) {
        diagram = set_diagram;
        symbol_text = set_symboltext;
        image = set_image;
    }






    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {

        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());

        LayoutInflater inflater = requireActivity().getLayoutInflater();
        final View view = inflater.inflate(R.layout.um_dialog_symbol_edit, null);

        builder.setView(view);

        choices = view.findViewById(R.id.grid_samples);
        choices.setColumnCount(8);


        symbols = view.findViewById(R.id.grid_symbols);
        symbols.setColumnCount(8);


        String sid = symbol_text.getText().toString();
        if (!sid.isEmpty()) selected_symbol = sid;


        populateChoices();
        populateSymbols();

        String okay = diagram.getContext().getString(R.string.dialog_add_confirm);
        builder.setPositiveButton(okay, (dialog, id) -> {

            diagram.getStore().loadLocalImage(getContext(), image, selected_symbol);
            symbol_text.setText(selected_symbol);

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

    private void populateChoices() {

        ImageView view = new ImageView(getContext());
        view.setContentDescription(selected_symbol);

        view.setMinimumWidth(ISIZE);
        view.setMinimumHeight(ISIZE);
        view.setMaxWidth(ISIZE);
        view.setMaxHeight(ISIZE);

        UniversalDiagramUtil.loadSymbol(getContext(), view, selected_symbol);


        choices.addView(view);

        view.setOnClickListener(click_sample);
    }

    private void populateSymbols() {
        for (int i = 1; i< UniversalDiagramUtil.getSymbolsMaxSize()-1; i++) {
            String ii = Integer.toString(i);

            ImageView iv = createImage(ii, ISIZE, ISIZE);

            diagram.getStore().loadLocalImage(diagram.getContext(), iv, ii);

            if (selected_symbol.equals(ii)) {
                iv.setBackgroundResource(R.drawable.um_rbox_focused);
            }
            symbols.addView(iv);

            iv.setOnClickListener(click_symbol);
        }//next


        ImageView view = createImage(Integer.toString(UniversalDiagramUtil.getSymbolsMaxSize()), ISIZE, ISIZE);

        UniversalDiagramUtil.loadSymbol(getContext(), view, Integer.toString(UniversalDiagramUtil.getSymbolsMaxSize()));


        symbols.addView(view);

        view.setOnClickListener(click_symbol);

    }

    private ImageView createImage(String image_id, int width, int height) {
        ImageView view = new ImageView(getContext());
        view.setContentDescription(image_id);

        view.setMinimumWidth(width);
        view.setMinimumHeight(height);

        return view;
    }

    View.OnClickListener click_symbol = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            String id = v.getContentDescription().toString();


            if (choices.getChildCount() == 8) return;

            for (int p = 0; p< choices.getChildCount(); p++) {
                View sample = choices.getChildAt(p);
                String sid = sample.getContentDescription().toString();
                if (sid.equals(id)) return;
            }


            v.setBackgroundResource(R.drawable.um_rbox_focused);
            ImageView view = new ImageView(getContext());
            view.setContentDescription(id);

            view.setMinimumWidth(ISIZE);
            view.setMinimumHeight(ISIZE);

            view.setMaxWidth(ISIZE);
            view.setMaxHeight(ISIZE);

            diagram.getStore().loadLocalImage(diagram.getContext(), view, id);


            choices.addView(view);

            view.setOnClickListener(click_sample);
        }
    };


    View.OnClickListener click_sample = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            String id = v.getContentDescription().toString();


            for (int p = 0; p< choices.getChildCount(); p++) {
                View sample = choices.getChildAt(p);
                String sid = sample.getContentDescription().toString();

                if (sid.equals(id)) sample.setBackgroundResource(R.drawable.um_rbox_focused);
                else sample.setBackground(null);
            }

            selected_symbol = id;

        }
    };

}
