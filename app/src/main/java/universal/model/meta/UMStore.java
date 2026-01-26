/*
    This file is part of windvolt.

    created 2020 by Max Sumer
*/
package universal.model.meta;

import android.content.Context;
import android.widget.ImageView;

import java.io.File;
import java.util.ArrayList;

/**
 * A collection of models with code to add/remove/manage models
 */
public interface UMStore {
    int size();

    /**
     * disposes all models
     */
    void close();


    ArrayList<UMUniversalModel> getModels();

    /**
     * root identification
     */
    String getRootId();

    /**
     * new identification
     */
    String getNewId();



    /**
     * namespace equals diagram url
     */
    String getNamespace();
    void setNamespace(String value);



    String today();


    /**
     * creates a default model by title and subject
     */
    UMUniversalModel createDefaultModel(String title, String subject);



    void copyModel(UMUniversalModel source, UMUniversalModel target);

    /**
     * adds a specified model
     */
    void addModel(UMUniversalModel model);

    void insertModel(int position, UMUniversalModel model);


    /**
     * returns the model at position or null
     */
    UMUniversalModel getModelAt(int position);



    /**
     * removes a model by identification
     */
    boolean removeModel(String model_id);

    /**
     * removes model at position
     */
    boolean removeModelPosition(int position);




    /**
     * finds a model by identification
     */
    UMUniversalModel findModel(String model_id);

    /**
     * finds the first model that references the identified model
     */
    UMUniversalModel findSource(String target_id);


    /**
     * searches the store for equal content
     */
    boolean findContent(String content);



    /**
     * makes a model target to a source model
     */
    void makeTarget(UMUniversalModel source, UMUniversalModel target);

    /**
     * the number of targets
     */
    int getTargetCount(UMUniversalModel source);



    /**
     * finds the elder sibling
     */
    UMUniversalModel getElderSibling(UMUniversalModel model);

    /**
     * finds the younger sibling
     */
    UMUniversalModel getYoungerSibling(UMUniversalModel model);


    void swapModel(UMUniversalModel source, UMUniversalModel target);


    /**
     * loads a local model from /data
     */
    boolean loadLocalModel(UMDiagram diagram, String folder);

    /**
     * saves local model to /data
     */
    boolean saveLocalModel(UMDiagram diagram, String folder);



    /**
     * loads a remote model from a server and starts the diagram
     */
    boolean loadRemoteModel(UMDiagram diagram, String url);

    /**
     * deprecated: publish model instead
     * saves a xml model to a remote server
     */
    boolean saveRemoteModel(UMDiagram diagram, String hostname, String username, String password, String url);




    /**
     * imports a remote model to the diagrams store
     */
    boolean importModel(UMDiagram diagram, String url);


    /**
     * pushes a file to a remote server using SFTP
     */
    boolean pushFile(File file,
                     String hostname, String username, String password,
                     String filepath, String filename);





    /**
     * loads local and remote images
     */
    void loadViewImage(ImageView view, String url);

    /**
     * loads local and remote images and scales them
     */
    void loadViewImage(ImageView view, String url, int w, int h);

    /**
     * loads an image from app resources
     */
    void loadLocalImage(Context context, ImageView image, String name);
    void loadScaledImage(Context context, ImageView image, String name, int width, int height);

}
