package universal.model.meta;

import androidx.recyclerview.widget.RecyclerView;

public interface UMResponsiveModel {


    void submitModel(UMUniversalModel model);
    void submitNewModel(UMUniversalModel model);


    /**
     * customize text, image, color, visibility
     */
    void customizeModelView(RecyclerView.ViewHolder mv, UMUniversalModel model);

    //boolean performCommand(Command command);

}
