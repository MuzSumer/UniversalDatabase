package org.universal.model.meta;

import android.app.Activity;
import android.content.Intent;

import androidx.recyclerview.widget.RecyclerView;

public interface ResponsiveModel {


    void submitModel(UniversalModel model);
    void submitNewModel(UniversalModel model);


    /**
     * customize text, image, color, visibility
     */
    void customizeModelView(RecyclerView.ViewHolder mv, UniversalModel model);


    void restoreLastState();

    //boolean performCommand(Command command);

    Activity getActivity();

    void manage();

    void load(String folder);
    void save(Intent intent);
}
