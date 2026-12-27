/*
    This file is part of windvolt.

    created 2020 by Max Sumer
*/
package org.universal.model.meta;

import android.content.Context;
import android.widget.ImageView;

import java.util.ArrayList;

/**
 * A collection of models with code to add/remove/manage models
 */
public interface UniversalStore {
    int size();

    /**
     * disposes all models
     */
    void close();

    String getDiagramVersion();

    ArrayList<UniversalModel> getModels();

    /**
     * root identification
     */
    String getRootId();

    /**
     * new identification
     */
    String getNewId();


    String getFolder();
    void setFolder(String folder);
    
    String getNamespace();
    void setNamespace(String value);
    


    String today();


    /**
     * creates a default model by title and subject
     */
    UniversalModel createDefaultModel(String title, String subject);



    void copyModel(UniversalModel source, UniversalModel target);

    UniversalModel cloneModel(UniversalModel source);


    /**
     * adds a specified model
     */
    void addModel(UniversalModel model);

    void insertModel(int position, UniversalModel model);


    /**
     * returns the model at position or null
     */
    UniversalModel getModelAt(int position);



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
    UniversalModel findModel(String model_id);

    /**
     * finds the first model that references the identified model
     */
    UniversalModel findSource(String target_id);


    /**
     * searches the store for equal content
     */
    boolean findContent(String content);



    /**
     * makes a model target to a source model
     */
    void makeTarget(UniversalModel source, UniversalModel target);

    /**
     * the number of targets
     */
    int getTargetCount(UniversalModel source);



    /**
     * finds the elder sibling
     */
    UniversalModel getElderSibling(UniversalModel model);

    /**
     * finds the younger sibling
     */
    UniversalModel getYoungerSibling(UniversalModel model);


    void swapModel(UniversalModel source, UniversalModel target);




    /**
     * loads a local model from /data
     */
    boolean loadModel(UniversalDiagram diagram);

    /**
     * saves local model to /data
     */
    boolean saveModel(UniversalDiagram diagram);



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
