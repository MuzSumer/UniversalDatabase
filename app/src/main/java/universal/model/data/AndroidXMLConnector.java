package universal.model.data;

import android.content.Context;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;

import universal.model.meta.UniversalDiagram;


public class AndroidXMLConnector extends DiagramConnector {

    public boolean loadModel(UniversalDiagram diagram) {
        return loadLocalModel(diagram, diagram.getFolder());
    }

    public boolean saveModel(UniversalDiagram diagram) {
        return saveLocalModel(diagram, diagram.getFolder());
    }

    /* --------------------------------windvolt-------------------------------- */

    public boolean loadLocalModel(UniversalDiagram diagram, String folder) {
        FileInputStream fileInputStream;

        try {

            if (folder != null && !folder.isEmpty()) {

                File home = diagram.getContext().getFilesDir();
                File path = new File(home, folder);

                if (path.exists()) {
                    File input = new File(path, diagram.getStore().getNamespace());
                    fileInputStream = new FileInputStream(input);

                    buildContent(fileInputStream, diagram.getStore());
                    fileInputStream.close();

                    return true;
                }
            }

            fileInputStream = diagram.getContext().openFileInput(diagram.getStore().getNamespace());

            buildContent(fileInputStream, diagram.getStore());
            fileInputStream.close();

            return true;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean saveLocalModel(UniversalDiagram diagram, String folder) {
        FileOutputStream fileOutputStream;


        try {

            if (folder != null && !folder.isEmpty()) {

                File dir = diagram.getContext().getFilesDir();
                File fdir = new File(dir, folder);

                if (!fdir.exists()) {
                    fdir.mkdirs();
                }

                File output = new File(fdir, diagram.getStore().getNamespace());
                fileOutputStream = new FileOutputStream(output);

                transformFile(diagram.getStore(), fileOutputStream);

                return true;
            }


            fileOutputStream = diagram.getContext().openFileOutput(diagram.getStore().getNamespace(), Context.MODE_PRIVATE);

            transformFile(diagram.getStore(), fileOutputStream);

            return true;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }


    /* --------------------------------windvolt-------------------------------- */

}
