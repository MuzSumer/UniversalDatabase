/*
    This file is part of windvolt.

    created 2020 by Max Sumer
*/
package org.universal.model.impl;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.media.ThumbnailUtils;
import android.os.AsyncTask;
import android.os.Environment;
import android.provider.MediaStore;
import android.widget.ImageView;

import org.universal.UniversalDiagramUtil;
import org.universal.model.data.UniversalConnector;
import org.universal.model.meta.UniversalDiagram;
import org.universal.model.meta.UniversalModel;
import org.universal.model.meta.UniversalStore;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

import javax.net.ssl.HttpsURLConnection;


public class DiagramStore implements UniversalStore {

    UniversalConnector connector = null;

    private String folder, namespace;


    public String getFolder() { return folder; }
    public void setFolder(String set_folder) { folder = set_folder; }
    
    
    public String getNamespace() {
        return namespace;
    }
    public void setNamespace(String set_namespace) {
        if (set_namespace.isEmpty()) {
            set_namespace = "temp.mxl";
        }
        namespace = set_namespace;
    }

    public String getDiagramVersion() {
        return connector.getDiagramVerion();
    }

    public DiagramStore(UniversalDiagram diagram,
                        UniversalConnector set_connector,
                        String set_folder,
                        String set_namespace) {
        connector = set_connector;

        setFolder(set_folder);
        setNamespace(set_namespace);

        close();

        //SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(diagram.getContext());

    }//DiagramStore

    private final ArrayList<UniversalModel> store = new ArrayList<>();
    public ArrayList<UniversalModel> getModels() { return store; }



    @Override
    public boolean loadModel(UniversalDiagram diagram) {
        return connector.loadModel(diagram);
    }

    @Override
    public boolean saveModel(UniversalDiagram diagram) {
        return connector.saveModel(diagram);
    }


    final int rootId = 100;

    public String getRootId() {
        return "100";
    }//getRootId
    public String getNewId() {

        if (size() < 1) {
            return getRootId();
        }

        int found = 1;

        for (UniversalModel model : store) {
            int id = Integer.parseInt(model.getId());
            int d = id - rootId;

            if (d >= found) {
                found = d + 1;
            }
        }//models


        return Integer.toString(rootId + found);
    }//getNewId


    public int size() {
        return store.size();
    }//store size
    public void close() {
        store.clear();
    }//store clear


    public UniversalModel getModelAt(int p) {
        if (p < 0) return null;

        if (p > size() - 1) return null;

        return store.get(p);
    }//getModel

    public UniversalModel getElderSibling(UniversalModel model) {
        UniversalModel found = null;

        UniversalModel source = findSource(model.getId());

        if (source != null) {
            String[] targets = source.getTargets().split(",");


            int l = targets.length;
            for (int p=0; p<l; p++) {
                String target_id = targets[p];

                if (target_id.equals(model.getId())) {
                    int q = p - 1;

                    if (q > -1) {
                        String sibling_id = targets[q];
                        found = findModel(sibling_id);
                    }
                }
            }

        }

        return found;
    }


    public UniversalModel getYoungerSibling(UniversalModel model) {
        UniversalModel found = null;

        UniversalModel source = findSource(model.getId());

        if (source != null) {
            String[] targets = source.getTargets().split(",");


            int l = targets.length;
            for (int p=0; p<l; p++) {
                String target_id = targets[p];

                if (target_id.equals(model.getId())) {
                    int q = p + 1;

                    if (q < l) {
                        String sibling_id = targets[q];
                        found = findModel(sibling_id);
                    }
                }
            }

        }

        return found;
    }


    /* --------------------------------windvolt-------------------------------- */


    public void copyModel(UniversalModel source, UniversalModel target) {
        //target.setId(source.getId());
        target.setSymbol(source.getSymbol());
        target.setDate(source.getDate());
        target.setType(source.getType());
        target.setState(source.getState());
        target.setTitle(source.getTitle());
        target.setSubject(source.getSubject());
        target.setContent(source.getContent());
        target.setSpecs(source.getSpecs());
        target.setTags(source.getTags());
        target.setLocation(source.getLocation());
        target.setCoordinates(source.getCoordinates());

        target.setTargets(source.getTargets());
    }

    public UniversalModel cloneModel(UniversalModel source) {

        UniversalModel clone = new DiagramModel();

        copyModel(source, clone);

        return clone;
    }
    public void swapModel(UniversalModel s, UniversalModel t) {


        String title = s.getTitle();
        String subject = s.getSubject();

        String type = s.getType();
        String date = s.getDate();
        String state = s.getState();
        String symbol = s.getSymbol();

        String content = s.getContent();
        String targets = s.getTargets();
        String tags = s.getTags();
        String specs = s.getSpecs();

        String coordinates = s.getCoordinates();
        String location = s.getLocation();


        s.setTitle(t.getTitle());
        s.setSubject(t.getSubject());

        s.setType(t.getType());
        s.setDate(t.getDate());
        s.setState(t.getState());
        s.setSymbol(t.getSymbol());

        s.setContent(t.getContent());
        s.setTargets(t.getTargets());
        s.setTags(t.getTags());

        s.setSpecs(t.getSpecs());

        s.setCoordinates(t.getCoordinates());
        s.setLocation(t.getLocation());


        t.setTitle(title);
        t.setSubject(subject);

        t.setType(type);
        t.setDate(date);
        t.setState(state);
        t.setSymbol(symbol);

        t.setContent(content);
        t.setTargets(targets);
        t.setTags(tags);

        t.setSpecs(specs);

        t.setCoordinates(coordinates);
        t.setLocation(location);
    }




    public void addModel(UniversalModel model) {
        store.add(model);
    }//addModel

    public void insertModel(int position, UniversalModel model) {
        store.add(position, model);
    }


    public boolean removeModelPosition(int position) {

        if (position < 0) {
            return false;
        }
        if (position > size()) {
            return false;
        }


        UniversalModel model = getModelAt(position);

        removeModel(model.getId());

        return true;
    }//removeModelPosition


    public boolean removeModel(String id) {
        UniversalModel model = findModel(id);

        if (model == null) {
            return false;
        }

        removeTree(model);
        store.remove(model);

        removeReferences(id);

        return true;
    }//removeModel


    private void removeReferences(String id) {
        if (id.isEmpty()) {
            return;
        }

        for (UniversalModel model : store) {

            String t = model.getTargets();
            String[] targets = t.split(",");

            t = "";
            for (String target : targets) {
                if (!target.isEmpty()) {
                    if (!target.equals(id)) {

                        t = appendId(t, target);
                    }
                }
            }

            model.setTargets(t);
        }
    }//removeReferences

    private void removeTree(UniversalModel source) {
        String targets = source.getTargets();
        String[] alltargets = targets.split(",");

        for (String target : alltargets) {
            UniversalModel model = findModel(target);
            if (model != null) {
                removeTree(model);

                removeReferences(target);
                store.remove(model);
            }//model
        }//target
    }//removeTree


    /* --------------------------------windvolt-------------------------------- */

    public UniversalModel findModel(String id) {
        if (id == null) {
            return null;
        }
        if (id.isEmpty()) {
            return null;
        }

        UniversalModel found = null;

        for (UniversalModel model : store) {
            String m_id = model.getId();

            if (m_id.equals(id)) {

                if (found == null) { // first hit
                    found = model;
                } // else model id is not unique
            }
        }//for

        return found;
    }//findModel


    public UniversalModel findSource(String target_id) {

        if (target_id == null) {
            return null;
        }
        if (target_id.isEmpty()) {
            return null;
        }

        UniversalModel source = null;

        for (UniversalModel model : store) {
            String targets = model.getTargets();

            String[] alltargets = targets.split(",");

            for (String id : alltargets) {

                if (id.equals(target_id)) {

                    if (source == null) { // first hit
                        source = model;

                    } else { // detect multiple parents error here
                        source = model;

                        //multiple sources error
                    }
                }

            }//target

        }//for

        return source;
    }//findSource


    public boolean findContent(String content) {
        boolean found = false;

        for (UniversalModel model : store) {

            if (content.equals(model.getSymbol())) {

                if (!found) { // return first hit

                    found = true;

                } // else content is not unique
            }
        }
        return found;
    }

    /* --------------------------------windvolt-------------------------------- */


    public void makeTarget(UniversalModel source, UniversalModel target) {

        if (source != null) {
            String targets = source.getTargets();

            targets = appendId(targets, target.getId());

            source.setTargets(targets);
        }


    }//makeTarget


    public int getTargetCount(UniversalModel source) {
        String targets = source.getTargets();
        String[] alltargets = targets.split(",");

        if (alltargets[0].equals("")) {
            return 0;
        }

        return alltargets.length;
    }//getTargetCount


    /* --------------------------------windvolt-------------------------------- */

    public UniversalModel createDefaultModel(String title, String subject) {
        UniversalModel model = new DiagramModel();



        model.setId(getNewId());
        model.setDate(today());

        model.setType("0");
        model.setState("0");

        model.setSymbol("");
        model.setTitle(title);
        model.setSubject(subject);
        model.setContent("");
        model.setTargets("");
        model.setTags("");

        model.setSpecs("");

        store.add(model);

        return model;
    }//createDefaultModel




    /* --------------------------------windvolt-------------------------------- */

    public String today() {
        Date date = new Date();
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy");

        return dateFormat.format(date);
    }


    private String appendId(String id, String addendum) {

        if (id.isEmpty()) {
            return addendum;
        } else {
            return id + "," + addendum;
        }
    }//appendId



    /* --------------------------------windvolt-------------------------------- */


    public void loadLocalImage(Context context, ImageView image, String name) {

        if (name.isEmpty()) {
            image.setImageResource(android.R.drawable.ic_menu_myplaces);
            return;
        }

        UniversalDiagramUtil.loadSymbolAsset(context, image, name);
    }

    public void loadScaledImage(Context context, ImageView image, String name, int w, int h) {

        if (name.isEmpty()) {
            image.setImageResource(android.R.drawable.ic_menu_myplaces);
            return;
        }

        UniversalDiagramUtil.loadScaledSymbolAsset(context, image, name, 80, 80);
    }



    public void loadViewImage(ImageView view, String url) {
        loadViewImage(view, url, -1, -1);
    }


    public void loadViewImage(ImageView view, String url, int w, int h) {

        new ImageLoader(view, w, h).execute(url);
    }






    private static class ImageLoader extends AsyncTask<String, Void, Bitmap> {
        String url;
        HttpsURLConnection connection = null;
        InputStream content = null;
        private final ImageView view;
        int w, h;

        public ImageLoader(ImageView set_view, int set_w, int set_h) {
            view = set_view;
            w = set_w;
            h = set_h;
        }

        private boolean isToolImage(String exp) {

            //if (exp == null) return false;
            //if (exp.isEmpty()) return false;

            // exp.matches("[-+]?\\d*\\.?\\d+")

            try {
                int i = Integer.parseInt(exp);

                if (i < 1) return false;
                if (i > 1000) return false;

                return true;
            } catch (Exception e) {
                return false;
            }
        }
        private String concat0(String full) {
            return "0" + full;
        }
        protected Bitmap doInBackground(String... values) {
            url = values[0];


            if (url.isEmpty()) { return null; }



            // numeric
            if (isToolImage(url)) {

                String numeric = url;
                while (numeric.length() < 4) {
                    numeric = concat0(numeric);
                }

                url = "https://windvolt.de/image/vector/i" + numeric + ".png";
            }



            Bitmap bitmap = null;

            try {

                String local = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM).toString();

                int l = url.length();
                String ext = url.substring(l-4, l);

                if (url.startsWith(local)) { // load local

                    switch (ext) {

                        // video
                        case ".3gp":
                        case ".mp4":
                            Bitmap thumb = ThumbnailUtils.createVideoThumbnail(url, MediaStore.Images.Thumbnails.MINI_KIND);
                            bitmap = new BitmapDrawable(thumb).getBitmap();
                            break;

                        // image
                        case ".gif":
                        case ".jpg":
                            bitmap = BitmapFactory.decodeFile(url);
                            break;

                        default:
                            bitmap = BitmapFactory.decodeFile(url);
                            break;
                    }
                }

                else { // load remote

                    URL uri = new URL(url);
                    connection = (HttpsURLConnection) uri.openConnection();

                    connection.setRequestMethod("GET");
                    connection.setDoInput(true);


                    connection.connect();


                    if (connection.getResponseCode() == HttpsURLConnection.HTTP_OK) {

                        content = connection.getInputStream();


                        switch (ext) {

                            // video
                            case ".3gp":
                            case ".mp4":
                                Bitmap thumb = ThumbnailUtils.createVideoThumbnail(url, MediaStore.Images.Thumbnails.MINI_KIND);
                                bitmap = new BitmapDrawable(thumb).getBitmap();
                                break;

                            // image
                            case ".gif":
                            case ".jpg":
                                bitmap = BitmapFactory.decodeStream(content);
                                break;

                            default:
                                bitmap = BitmapFactory.decodeStream(content);
                                break;
                        }


                    }
                }

            } catch (Exception e) {
                e.printStackTrace();
            }

            return bitmap;
        }


        protected void onPostExecute(Bitmap result) {
            {//*cleanup
                if (content != null) {
                    try {
                        content.close();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
                if (connection != null) {
                    connection.disconnect();
                }
            }//cleanup



            if (result == null) {


                view.setImageResource(android.R.drawable.ic_menu_close_clear_cancel);



            } else {


                if (w < 0) {
                    w = result.getWidth();
                }
                if (h < 0) {
                    h = result.getHeight();
                }

                Bitmap scaled = Bitmap.createScaledBitmap(result, w, h, false);
                view.setImageBitmap(scaled);
            }
        }


    }//ImageLoader

}
