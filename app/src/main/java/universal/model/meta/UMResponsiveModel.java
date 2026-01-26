package universal.model.meta;

import androidx.recyclerview.widget.RecyclerView;

public interface UMResponsiveModel {


    void submitModel(UniversalModel model);
    void submitNewModel(UniversalModel model);


    /**
     * customize text, image, color, visibility
     */
    void customizeModelView(RecyclerView.ViewHolder mv, UniversalModel model);

    //boolean performCommand(Command command);

}
