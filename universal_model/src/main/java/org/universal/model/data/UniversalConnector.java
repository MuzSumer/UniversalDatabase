package org.universal.model.data;

import org.universal.model.meta.UniversalDiagram;

import java.io.File;

public interface UniversalConnector {


    String getDiagramVerion();

    boolean loadModel(UniversalDiagram diagram);

    boolean saveModel(UniversalDiagram diagram);


    boolean queryModel(UniversalDiagram diagram, String id);


    boolean loadRemoteModel(UniversalDiagram diagram, String url);
    boolean saveRemoteModel(UniversalDiagram diagram,
                                    String hostname, int port,  String username, String password,
                                    String url);


    boolean importModel(UniversalDiagram diagram, String url);

    /*

    removed from module
    boolean pushSFTP(File file,
                            String hostname, int port, String username, String password,
                            String folder, String filename);

     */


    void cooldown();

}
