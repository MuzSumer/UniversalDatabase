package universal.model.meta;

import android.content.Context;
import android.view.View;

import androidx.recyclerview.widget.RecyclerView;

public interface UMDiagram {

    Context getContext();
    UMStore getStore();

    /**
     * create the store
     * you have to implement this method sample:
     * public void createStore() {
     *     String namespace = "temp.xml";
     *     setStore(new DiagramStore(namespace);
     *     getStore().loadLocalModel(getContext());
     *     setFocus(null, false);
     * }
     */
    boolean createStore(UMStore UMStore, String namespace, String folder);




    String getFolder();
    void setFolder(String value);


    int getWidth();
    int getHeight();


    /**
     * sets the diagram focus
     * @param id, the identification of the model to be focused
     * @param expand, true to expand model targets
     */
    void setFocus(String id, boolean expand);


    void redraw(boolean full_redraw);

    void selectAndFocusModel(UMUniversalModel model);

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
    UMUniversalModel getRootModel();

    /**
     * the focused model of the diagram
     * @return focused model or null
     */
    UMUniversalModel getSelectedModel();


    /**
     * creates a UMUniversalModelAdapter
     */
    RecyclerView.Adapter createModelAdapter(UMResponsiveModel parent, int layout);

    /**
     * recursively removes descendants
     */
    void removeTree(UMUniversalModel model);





    UMCell findCell(UMUniversalModel model);
    UMCell addCell(UMUniversalModel model);
    void removeCell(UMUniversalModel model);

    RecyclerView getDiagram();


    //void say(String subject);
    //void speak(String subject);
}
