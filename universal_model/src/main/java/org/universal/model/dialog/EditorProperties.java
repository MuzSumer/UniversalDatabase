/*
    This file is part of windvolt.

    created 2020 by Max Sumer
*/
package org.universal.model.dialog;

import static android.app.Activity.RESULT_OK;

import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

import org.universal.model.R;
import org.universal.UniversalDiagramUtil;
import org.universal.model.impl.DiagramModel;
import org.universal.model.meta.ResponsiveModel;
import org.universal.model.meta.UniversalDiagram;
import org.universal.model.meta.UniversalModel;

import java.io.File;
import java.util.ArrayList;


public class EditorProperties extends DialogFragment {

    UniversalDiagram diagram;

    ResponsiveModel parent;

    UniversalModel model;


    public EditorProperties(UniversalDiagram set_diagram, ResponsiveModel set_parent, UniversalModel set_model,
                            ArrayList<String> set_types, ArrayList<String> set_states) {
        diagram = set_diagram;
        parent = set_parent;
        types = set_types;
        states = set_states;
        model = set_model;
    }


    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {

        create = model == null;


        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());


        LayoutInflater inflater = requireActivity().getLayoutInflater();
        final View view = inflater.inflate(R.layout.um_dialog_model_edit, null);


        builder.setView(view);
        {
            edit_id = view.findViewById(R.id.edit_id);
            display_id = view.findViewById(R.id.display_id);
            display_date = view.findViewById(R.id.display_date);

            edit_title = view.findViewById(R.id.edit_title);
            //edit_title.setInputType(InputType.TYPE_TEXT_FLAG_CAP_WORDS);
            edit_subject = view.findViewById(R.id.edit_subject);
            //edit_subject.setInputType(InputType.TYPE_TEXT_FLAG_CAP_WORDS);

            edit_symbol = view.findViewById(R.id.edit_symbol);
            edit_content = view.findViewById(R.id.edit_content);
            edit_tags = view.findViewById(R.id.edit_tags);
            edit_targets = view.findViewById(R.id.edit_targets);

            edit_type = view.findViewById(R.id.edit_type);
            edit_state = view.findViewById(R.id.edit_state);

            edit_specs = view.findViewById(R.id.edit_specs);
            image = view.findViewById(R.id.symbol_view);


            if (!create) selected_symbol = model.getSymbol();
            if (selected_symbol == "") selected_symbol = "1";

            diagram.getStore().loadLocalImage(getContext(), image, selected_symbol);

            // display location
            location = view.findViewById(R.id.display_location);
            

            TextView set_id = view.findViewById(R.id.set_id);
            {
                set_id.setOnClickListener(id -> {
                    AlertDialog.Builder id_dialog = new AlertDialog.Builder(getContext());

                    String value = getString(R.string.model_id);
                    id_dialog.setTitle(value);

                    final EditText input = new EditText(getContext());
                    input.setText(edit_id.getText().toString());

                    input.setInputType(InputType.TYPE_CLASS_TEXT);
                    id_dialog.setView(input);

                    String okay = diagram.getContext().getString(R.string.dialog_action_add_confirm);
                    id_dialog.setPositiveButton(okay, (dialog, which) -> {
                        dialog.dismiss();

                        edit_id.setText(input.getText().toString());
                        display_id.setText(input.getText().toString());
                    });

                    String cancel = diagram.getContext().getString(R.string.dialog_action_cancel);
                    id_dialog.setNegativeButton(cancel, (dialog, which) -> dialog.cancel());

                    id_dialog.show();
                });
            }

            TextView set_symbol = view.findViewById(R.id.set_symbol);
            {
                set_symbol.setOnClickListener(symbol -> {

                    try {
                        AlertDialog.Builder builder1 = new AlertDialog.Builder(getContext());

                        String value1 = getString(R.string.model_symbol);
                        builder1.setTitle(value1);


                        final EditText input = new EditText(getContext());
                        input.setText(selected_symbol);

                        input.setInputType(InputType.TYPE_CLASS_TEXT);
                        builder1.setView(input);


                        builder1.setPositiveButton("OK", (dialog, which) -> {
                            dialog.dismiss();

                            selected_symbol = input.getText().toString();
                            edit_symbol.setText(selected_symbol);

                            model.setSymbol(selected_symbol);
                            diagram.getStore().saveModel(diagram);

                            diagram.getStore().loadLocalImage(getContext(), image, selected_symbol);
                        });
                        builder1.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());

                        builder1.show();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                });
            }


            image.setOnClickListener(v -> {

                EditorSymbol d = new EditorSymbol(diagram, edit_symbol, image);
                d.show(getChildFragmentManager(), "");
            });

            Button button = view.findViewById(R.id.create_sample);
            button.setOnClickListener(v -> {

                String name = UniversalDiagramUtil.randomSymbol();
                edit_symbol.setText(name);

                UniversalDiagramUtil.loadSymbolAsset(getContext(), image, name);
            });

        }// fields

        registerHelpers(view);


        if (types != null) {
            edit_type.setAdapter(new ArrayAdapter<>(getContext(), R.layout.um_quick_edit, types));
        }

        if (states != null) {
            edit_state.setAdapter(new ArrayAdapter<>(getContext(), R.layout.um_quick_edit, states));
        }


        String new_id = diagram.getStore().getNewId();


        {
            if (create) {

                edit_id.setText(new_id);
                display_id.setText(new_id);


                display_date.setText(diagram.getStore().today());

                edit_targets.setText("");

                edit_symbol.setText("1");
                edit_title.setText("");
                edit_subject.setText("");

                edit_content.setText("");
                edit_tags.setText("");

                edit_specs.setText("");

                edit_type.setSelection(0);
                edit_state.setSelection(0);


            } else {

                edit_id.setText(model.getId());
                display_id.setText(model.getId());
                display_date.setText(model.getDate());

                edit_targets.setText(model.getTargets());

                edit_symbol.setText(model.getSymbol());
                edit_title.setText(model.getTitle());
                edit_subject.setText(model.getSubject());

                edit_content.setText(model.getContent());
                edit_tags.setText(model.getTags());

                edit_specs.setText(model.getSpecs());

                if (types != null) {
                    setSpinText(edit_type, model.getType());
                }
                if (states != null) {
                    setSpinText(edit_state, model.getState());
                }

                try {
                    int t = Integer.parseInt(model.getType());
                    if (t > types.size() - 1) t = 0;

                    edit_type.setSelection(t);

                    int s = Integer.parseInt(model.getState());
                    if (s > states.size() - 1) s = 0;

                    edit_state.setSelection(s);

                } catch (Exception e) {}
                
                location.setText(model.getLocation());
                //location.setText(model.getLocation() + ": " +diagram.shortCoordinates2(model.getCoordinates()));
                
                
            }

            drawImage(image);
        }
        // preset attributes



        builder.setPositiveButton(getString(R.string.dialog_action_add), (dialog, id) -> {

            if (create) {
                model = new DiagramModel();
                model.setId(new_id);
                model.setDate(diagram.getStore().today());

                //diagram.getStore().addModel(model);
                parent.submitNewModel(model);

                UniversalModel source = diagram.getSelectedModel();
                if (source != null) {
                    //diagram.getStore().makeTarget(source, model);
                }

                diagram.addCell(model);
            }

            model.setId(edit_id.getText().toString());

            model.setSymbol(edit_symbol.getText().toString());
            model.setTitle(UniversalDiagramUtil.trim(edit_title));
            model.setSubject(UniversalDiagramUtil.trim(edit_subject));
            model.setContent(UniversalDiagramUtil.trim(edit_content));
            model.setTargets(UniversalDiagramUtil.trim(edit_targets));
            model.setTags(UniversalDiagramUtil.trim(edit_tags));

            model.setSpecs(UniversalDiagramUtil.trim(edit_specs));


            //model.setDate(diagram.getStore().today());

            if (types != null) {
                int t_index = types.indexOf(edit_type.getSelectedItem().toString());
                String t = Integer.toString(t_index);

                model.setType(t);
            }

            if (states != null) {
                int s_index = states.indexOf(edit_state.getSelectedItem().toString());
                String s = Integer.toString(s_index);

                model.setState(s);
            }

            parent.submitModel(model);
            //diagram.getStore().saveLocalModel(diagram, diagram.getFolder());
            //diagram.redraw(true);

        });



        builder.setNegativeButton(getString(R.string.dialog_action_cancel), (dialog, id) -> {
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
            String id = model.getId();

            File dir = (folder != null && !folder.isEmpty())
                    ? new File(getContext().getFilesDir(), folder)
                    : getContext().getFilesDir();
            File file = new File(dir, id + ".png");

            if (file.exists()) {
                Bitmap bitmap = BitmapFactory.decodeFile(file.getAbsolutePath());
                if (bitmap != null) {
                    image.setImageBitmap(bitmap);
                } else {
                    image.setImageDrawable(null);
                }
            } else {
                image.setImageDrawable(null);
            }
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


        view.findViewById(R.id.record_title).setOnClickListener(
                v -> {
                    requestName = getString(R.string.model_title);
                    requestView = edit_title;
                    requestInput();
                }
        );
        view.findViewById(R.id.record_subject).setOnClickListener(
                v -> {
                    requestName = getString(R.string.model_subject);
                    requestView = edit_subject;
                    requestInput();
                }
        );

        view.findViewById(R.id.record_content).setOnClickListener(
                v -> {
                    requestName = getString(R.string.model_content);
                    requestView = edit_content;
                    requestInput();
                }
        );

        view.findViewById(R.id.record_specs).setOnClickListener(
                v -> {
                    requestName = getString(R.string.model_specs);
                    requestView = edit_specs;
                    requestInput();
                }
        );

        view.findViewById(R.id.record_tags).setOnClickListener(
                v -> {
                    requestName = getString(R.string.model_tags);
                    requestView = edit_tags;
                    requestInput();
                }
        );

        view.findViewById(R.id.record_type).setOnClickListener(v -> edit_type.setSelection(0));
        view.findViewById(R.id.record_state).setOnClickListener(v -> edit_state.setSelection(0));
    }


    private void setSpinText(Spinner spin, String text) {
        for (int i = 0; i < spin.getAdapter().getCount(); i++) {
            if (spin.getAdapter().getItem(i).toString().contains(text)) {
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


    /* --------------------------------windvolt-------------------------------- */

    ArrayList<String> types, states;

    EditText edit_id, edit_symbol, edit_title, edit_subject, edit_content, edit_tags, edit_targets, edit_specs;
    Spinner edit_type, edit_state;

    TextView display_id, display_date, location;

    ImageView image;

    String selected_symbol = "1";
    boolean create = false;






    private static final int REQUEST_INPUT = 1;

    private String requestName = "?";
    private TextView requestView = null;
    private void requestInput() {

        Intent inputIntent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);

        inputIntent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
        );
        inputIntent.putExtra(RecognizerIntent.EXTRA_PROMPT,
                requestName
        );

        startActivityForResult(inputIntent, REQUEST_INPUT);
    }

    public void onActivityResult(int requestCode, int resultCode, Intent data) {

        if (resultCode != RESULT_OK) {
            Toast.makeText(getContext(), "cancelled", Toast.LENGTH_SHORT).show();
            return;
        }

        if (requestCode == REQUEST_INPUT) {
            ArrayList<String> results = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            String textForVoiceInput = results.get(0);

            if (requestView == null) return;

            //Welcome.speak(textForVoiceInput);
            requestView.setText(textForVoiceInput);
        }


        super.onActivityResult(requestCode, resultCode, data);
    }

}