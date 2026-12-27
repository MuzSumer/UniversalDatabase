package org.universal.model.meta;

import android.content.Context;
import android.view.View;

import androidx.recyclerview.widget.RecyclerView;

public interface UniversalDiagram {

    Context getContext();
    UniversalStore getStore();

    
    

    boolean from(UniversalStore store);
    
    void setComponents(RecyclerView diagram);


    String getFolder();
    String getNamespace();
    

    int getWidth();
    int getHeight();


    /**
     * sets the diagram focus
     * @param id, the identification of the model to be focused
     * @param expand, true to expand model targets
     */
    void setFocus(String id, boolean expand);


    void redraw(boolean full_redraw);

    void selectAndFocusModel(UniversalModel model);

    void scrollToEnd();
    void scrollToTop();
    void scrollBy(int x, int y);

    void scrollToView(View view);




    String getSelected();
    void setSelected(String id);


    /**
     * the root model of the diagram
     * @return root model or null
     */
    UniversalModel getRootModel();

    /**
     * the focused model of the diagram
     * @return focused model or null
     */
    UniversalModel getSelectedModel();


    /**
     * creates a UMUniversalModelAdapter
     */
    RecyclerView.Adapter createModelAdapter(ResponsiveModel parent, int layout);

    /**
     * recursively removes descendants
     */
    void removeTree(UniversalModel model);





    UniversalCell findCell(UniversalModel model);
    UniversalCell addCell(UniversalModel model);
    void removeCell(UniversalModel model);

    RecyclerView getDiagram();


    //void say(String subject);
    //void speak(String subject);
}
