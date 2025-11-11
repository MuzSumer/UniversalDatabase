package universal.database.diagram;

import androidx.recyclerview.widget.RecyclerView;

import universal.model.meta.UniversalModel;

public interface ResponsiveModel {


    void submitModel(UniversalModel model);
    void submitNewModel(UniversalModel model);


    /**
     * customize text, image, color, visibility
     */
    void customizeModelView(RecyclerView.ViewHolder mv, UniversalModel model);

}
