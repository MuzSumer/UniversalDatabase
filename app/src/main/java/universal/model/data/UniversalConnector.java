package universal.model.data;

import java.io.File;

import universal.model.meta.UniversalDiagram;

public interface UniversalConnector {

    boolean queryModel(UniversalDiagram diagram, String id);

    boolean loadModel(UniversalDiagram diagram);

    boolean saveModel(UniversalDiagram diagram);


    //public boolean loadLocalModel(UniversalDiagram diagram, String folder);
    //public boolean saveLocalModel(UniversalDiagram diagram, String folder);


    public boolean loadRemoteModel(UniversalDiagram diagram, String url);
    public boolean saveRemoteModel(UniversalDiagram diagram,
                                    String hostname, String username, String password,
                                    String url);


    public boolean importModel(UniversalDiagram diagram, String url);
    public boolean pushFile(File file,
                            String hostname, String username, String password,
                            String folder, String filename);


    public void cooldown();

}
