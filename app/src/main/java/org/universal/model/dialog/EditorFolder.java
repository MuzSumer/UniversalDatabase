/*
    This file is part of windvolt.

    created 2020 by Max Sumer
*/
package org.universal.model.dialog;

import static android.view.View.GONE;

import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

import org.universal.database.R;
import org.universal.UniversalDiagramUtil;
import org.universal.model.impl.DiagramModel;
import org.universal.model.meta.ResponsiveModel;
import org.universal.model.meta.UniversalDiagram;
import org.universal.model.meta.UniversalModel;

import java.io.File;


public class EditorFolder extends DialogFragment {

    UniversalDiagram diagram;

    ResponsiveModel parent;


    UniversalModel model;



    public EditorFolder(UniversalDiagram set_diagram, ResponsiveModel set_parent, UniversalModel set_model) {
        diagram = set_diagram;
        parent = set_parent;
        model = set_model;
    }


    EditText edit_symbol, edit_title, edit_subject, edit_content;

    TextView display_id, display_date;

    ImageView image;

    String selected_symbol = "1";
    boolean create = false;



    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {

        create = model == null;



        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());




        LayoutInflater inflater = requireActivity().getLayoutInflater();
        final View view = inflater.inflate(R.layout.um_dialog_folder, null);



        builder.setView(view);
        {

            display_id = view.findViewById(R.id.display_id);
            display_date = view.findViewById(R.id.display_date);

            edit_title = view.findViewById(R.id.edit_title);
            //edit_title.setInputType(InputType.TYPE_TEXT_FLAG_CAP_WORDS);
            edit_subject = view.findViewById(R.id.edit_subject);
            //edit_subject.setInputType(InputType.TYPE_TEXT_FLAG_CAP_WORDS);

            edit_symbol = view.findViewById(R.id.edit_symbol);
            edit_content = view.findViewById(R.id.edit_content);

            image = view.findViewById(R.id.symbol_view);


            if (!create) selected_symbol = model.getSymbol();
            if (selected_symbol == "") selected_symbol = "1";

            UniversalDiagramUtil.loadSymbolAsset(getContext(), image, selected_symbol);


            if (!create) view.findViewById(R.id.properties).setVisibility(GONE);

            TextView set_id = view.findViewById(R.id.set_id);
            TextView set_symbol = view.findViewById(R.id.set_symbol);


            image.setOnClickListener(new View.OnClickListener() {

                @Override
                public void onClick(View v) {

                    EditorSymbol d = new EditorSymbol(diagram, edit_symbol, image);
                    d.show(getChildFragmentManager(), "");
                }

            });

            Button button = view.findViewById(R.id.create_sample);
            button.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {

                    String name = UniversalDiagramUtil.randomSymbol();

                    //set_symbol.setText(ns);
                    edit_symbol.setText(name);

                    UniversalDiagramUtil.loadSymbolAsset(getContext(), image, name);
                }
            });

        }// fields

        if (!create) {
            LinearLayout properties = view.findViewById(R.id.properties);
            properties.setVisibility(GONE);
        }
        registerHelpers(view);



        String new_id = diagram.getStore().getNewId();


        {
            if (create) {

                display_id.setText(new_id);


                display_date.setText(diagram.getStore().today());


                edit_symbol.setText("1");
                edit_title.setText("");
                edit_subject.setText("");

                edit_content.setText("");



            } else {


                display_id.setText(model.getId());
                display_date.setText(model.getDate());


                edit_symbol.setText(model.getSymbol());
                edit_title.setText(model.getTitle());
                edit_subject.setText(model.getSubject());

                edit_content.setText(model.getContent());

            }

            drawImage(image);
        }
        // preset attributes





        String okay = diagram.getContext().getString(R.string.dialog_add_confirm);
        builder.setPositiveButton(okay, (dialog, id) -> {

            if (create) {
                String folder = edit_content.getText().toString();

                // check folder
                if (folder.length() < 5) {
                    Toast.makeText(getContext(), getContext().getString(R.string.report_location_format_error), Toast.LENGTH_LONG).show();
                    return;
                }



                File dir = new File(diagram.getContext().getFilesDir(), folder);

                if (dir.exists()) {
                    Toast.makeText(getContext(), getContext().getString(R.string.report_location_exist_error), Toast.LENGTH_LONG).show();
                    return;
                }
                dir.mkdirs();


                model = new DiagramModel();
                model.setId(new_id);
                model.setDate(diagram.getStore().today());

                parent.submitNewModel(model);
                //diagram.getStore().addModel(model);


                UniversalModel source = diagram.getSelectedModel();
                if (source != null) {
                    //diagram.getStore().makeTarget(source, model);
                }
            }



            model.setSymbol(edit_symbol.getText().toString());
            // symbol is hidden
            //model.setSymbol("0");

            model.setTitle(UniversalDiagramUtil.trim(edit_title));
            model.setSubject(UniversalDiagramUtil.trim(edit_subject));
            model.setContent(UniversalDiagramUtil.trim(edit_content));



            model.setDate(diagram.getStore().today());

            parent.submitModel(model);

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




    private void drawImage(ImageView image) {
        if (model == null) return;

        String symbol = model.getSymbol();
        String folder = diagram.getFolder();

        if (symbol.isEmpty()) {
            symbol = model.getContent();
        }
        if (symbol.isEmpty()) return;

        int size = getContext().getResources().getInteger(R.integer.cell_size_small);

        try {
            File home = new File(getContext().getFilesDir(), folder);
            File pic = new File(home, symbol);

            Bitmap bitmap = BitmapFactory.decodeFile(pic.toString());

            int w = bitmap.getWidth();
            int h = bitmap.getHeight();

            int iw, ih;

            if (w > h) { // landscape
                iw = size;
                ih = size * h / w;
            } else {
                ih = size;
                iw = size * w / h;
            }

            image.setMinimumWidth(iw);
            image.setMinimumHeight(iw);
            image.setMaxWidth(ih);
            image.setMaxHeight(ih);

            Bitmap scaled = Bitmap.createScaledBitmap(bitmap, iw, ih, false);
            image.setImageBitmap(scaled);
        } catch (Exception e) {
            // expected
        }

    }




    /* --------------------------------windvolt-------------------------------- */


    private void registerHelpers(View view) {
        view.findViewById(R.id.record_title).setOnClickListener(v -> edit_title.setText(""));
        view.findViewById(R.id.record_subject).setOnClickListener(v -> edit_subject.setText(""));

        view.findViewById(R.id.record_content).setOnClickListener(v -> edit_content.setText(""));
    }


    private void setSpinText(Spinner spin, String text) {
        for(int i=0; i<spin.getAdapter().getCount(); i++)
        {
            if(spin.getAdapter().getItem(i).toString().contains(text)) {
                spin.setSelection(i);
            }
        }

    }


    private void closeKeyboard(View view) {
        if (view != null) {
            InputMethodManager manager = (InputMethodManager) getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
            manager.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }//closeKeyboard

}