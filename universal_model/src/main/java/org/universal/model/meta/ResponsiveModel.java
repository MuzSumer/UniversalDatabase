package org.universal.model.meta;

import android.app.Activity;
import android.content.Intent;

import androidx.recyclerview.widget.RecyclerView;

public interface ResponsiveModel {


    void submitModel(UniversalModel model);
    void submitNewModel(UniversalModel model);


    /**
     * customize text, image, color, visibility
     * <pre>
     * UniversalModelViewHolder mv = (DiagramExpose.UniversalModelViewHolder) holder;
     *
     * mv.getTitle().setOnClickListener(selectCell());
     * mv.getSubject().setOnClickListener(selectCell());
     * mv.getDate().setOnClickListener(editCell());
     * mv.getType().setOnClickListener(editCell());
     * mv.getState().setOnClickListener(editCell());
     * mv.getOpenLocation().setOnClickListener(openMap());
     * mv.getLocation().setOnClickListener(wrongLocation());
     * mv.getImage().setOnClickListener(editCell());
     * </pre>
     */
    void customizeModelView(RecyclerView.ViewHolder mv, UniversalModel model);


    void restoreLastState();

    //boolean performCommand(Command command);

    Activity getActivity();

    void manage();

    void load(String folder);
    void save(Intent intent);
}
