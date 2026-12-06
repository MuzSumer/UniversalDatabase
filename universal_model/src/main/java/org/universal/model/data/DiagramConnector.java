package org.universal.model.data;

import android.os.AsyncTask;
import android.os.SystemClock;
import android.util.Base64;

//import com.jcraft.jsch.Channel;
//import com.jcraft.jsch.ChannelSftp;
//import com.jcraft.jsch.JSch;
//import com.jcraft.jsch.Session;
//import com.jcraft.jsch.SftpATTRS;

import org.universal.model.impl.DiagramModel;
import org.universal.model.meta.UniversalDiagram;
import org.universal.model.meta.UniversalModel;
import org.universal.model.meta.UniversalStore;
import org.w3c.dom.Attr;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Properties;

import javax.net.ssl.HttpsURLConnection;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;



public class DiagramConnector implements UniversalConnector {

    final static String TAG = "UniversalModel DiagramConnector";
    static String diagram_version = "*";

    static String diagram_author = "";
    static String diagram_time = "";


    @Override
    public String getDiagramVerion() { return diagram_version; }

    public static void setDiagramVersion(String version) {
        if (version != null && !version.isEmpty()) {
            diagram_version = version;
        }
    }





    public boolean loadModel(UniversalDiagram diagram) {
        return false;
    }

    public boolean saveModel(UniversalDiagram diagram) {
        return false;
    }







    /* --------------------------------windvolt-------------------------------- */


    public boolean loadRemoteModel(UniversalDiagram diagram, String url) {

        new ModelLoader(diagram).execute(url);

        return true;
    }


    public boolean saveRemoteModel(UniversalDiagram diagram,
                                   String hostname, int port, String username, String password,
                                   String url) {
        HttpURLConnection connection = null;

        build = buildDocument(diagram.getStore());

        if (build == null) {
            return false;
        }


        try {
            URL uri = new URL(url);
            connection = (HttpURLConnection) uri.openConnection();

            // login


            //String androidId = Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);

            final String credentials = username + ":" + password;
            final byte[] credentialBytes = credentials.getBytes(); //ISO_8859_1

            byte[] encodedCredentials = Base64.encode(credentialBytes, Base64.DEFAULT);
            String authenticator = "Basic " + new String(encodedCredentials);


            /*

                        final byte[] credentialbytes = credentials.getBytes(ISO_8859_1);
                        byte[] credeantialbytes = java.net.base64.encode(credentials.getBytes());

                        final Base64.Encoder base64 = Base64.getEncoder();
                        String authenticator = "Basic " + base64.encodeToString(credeantialbytes);
            */

            connection.setRequestMethod("POST");
            connection.setDoOutput(true);

            connection.setRequestProperty("Authorization", authenticator);
            //connection.connect();

            OutputStream output = connection.getOutputStream();

            // save
            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            //transformerFactory.setAttribute("indent-number", 1);
            Transformer transformer = transformerFactory.newTransformer();


            //transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
            transformer.setOutputProperty(OutputKeys.ENCODING, "ISO-8859-1");
            transformer.setOutputProperty(OutputKeys.METHOD, "xml");
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "1");


            DOMSource source = new DOMSource(build);
            ByteArrayOutputStream out_bytes = new ByteArrayOutputStream();

            StreamResult result = new StreamResult(out_bytes);
            transformer.transform(source, result);

            output.write(out_bytes.toByteArray());

            output.flush();
            output.close();

            int responseCode = connection.getResponseCode();
            if (responseCode >= 200 && responseCode < 300) {
                connection.disconnect();

                return true;
            }


        } catch (Exception e) {

            e.printStackTrace();
        }

        if (connection != null) {
            connection.disconnect();
        }

        return false;
    }



    public boolean queryModel(UniversalDiagram diagra, String id) {

        // TODO override
        return false;
    }



    public boolean importModel(UniversalDiagram diagram, String url) {

        boolean success = loadRemoteModel(diagram, url);

        cooldown();

        if (success) {
            success = saveModel(diagram);
        }

        return success;
    }


    public boolean pushSFTP(File file,
                            String hostname, int port,
                            String username, String password,
                            String folder, String filename) {

        // the implementation has moved to project
        /*
        try {
            if (port == 0) port = 22;

            JSch j = new JSch();

            Session session = j.getSession(username, hostname, port);//22
            session.setPassword(password);

            Properties properties = new Properties();
            properties.put("StrictHostKeyChecking", "no");
            session.setConfig(properties);

            session.setConfig("PreferredAuthentications", "password");

            session.connect();

            if (session.isConnected()) {


                Channel channel = session.openChannel("sftp");
                channel.connect();
                ChannelSftp sftp = (ChannelSftp) channel;



                {// folder
                    String home = sftp.pwd() + folder;
                    SftpATTRS attributes = null;

                    try {
                        attributes = sftp.stat(home);
                    } catch (Exception e0) {
                        e0.printStackTrace();
                    }
                    if (attributes == null) {
                        sftp.mkdir(home);
                    }

                    sftp.cd(home);
                }// folder


                // publish
                sftp.put(file.getAbsolutePath(), filename);

                sftp.disconnect();
                channel.disconnect();
                session.disconnect();

                cooldown();

            }//not connected
        } catch (Exception e) {
            e.printStackTrace();
        }
         */
        return true;
    }



    /* --------------------------------windvolt-------------------------------- */


    public void cooldown() {
        SystemClock.sleep(1200);
    }



    public void transformFile(UniversalStore store, FileOutputStream fileOutputStream) {

        build = buildDocument(store);

        if (build == null) {
            return;
        }


        try {
            // save
            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer();

            //do not!
            //!transformer.setOutputProperty(OutputKeys.METHOD, "xml");
            //!transformerFactory.setAttribute("indent-number", 1);

            //transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
            //transformer.setOutputProperty(OutputKeys.ENCODING, "ISO-8859-1");
            transformer.setOutputProperty(OutputKeys.ENCODING, "ISO-10646"); // UCS Universal Character Set

            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "1");

            DOMSource source = new DOMSource(build);
            StreamResult result = new StreamResult(fileOutputStream);
            transformer.transform(source, result);

            fileOutputStream.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    /* --------------------------------windvolt-------------------------------- */

    private static Document build;

    public void buildContent(InputStream stream, UniversalStore store) {


        try {
            // create builder
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();

            if (stream instanceof FileInputStream) {
                build = builder.parse(stream);

            } else { // online-diagram

                // conversion to byte array
                ByteArrayOutputStream output = new ByteArrayOutputStream();

                int value;
                while ((value = stream.read()) != -1) { output.write(value); }

                ByteArrayInputStream input = new ByteArrayInputStream(output.toByteArray());
                build = builder.parse(input);
            }

            stream.close();

            parseContent(build, store);

        } catch (Exception e) {
            e.printStackTrace();
        }

    }//buildContent


    private void parseContent(Document document, UniversalStore store) {

        Element diagram = document.getDocumentElement();//diagram
        diagram.normalize();

        String rootName = diagram.getNodeName();
        if (!"UniversalDiagram".equals(rootName) && !"windvolt".equals(rootName)) {
            // Unrecognized XML format
            //return;
        }

        Attr version = diagram.getAttributeNode("version");
        if (version != null) {
            diagram_version = version.getNodeValue();
        }

        /*
        Attr node_author = diagram.getAttributeNode("author");
        if (node_author != null) {
            diagram_author = readItem(diagram, "author");
        }

        Attr node_time = diagram.getAttributeNode("time");
        if (node_time != null) {
            diagram_time = readItem(diagram, "author");
        }
         */



        NodeList models = diagram.getElementsByTagName("model");
        int size = models.getLength();

        for (int p=0; p<size; p++) {
            Node node = models.item(p);

            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element e = (Element) node;

                String id;

                Attr node_id = e.getAttributeNode(UniversalModel.N_ID);
                if (node_id != null) {
                    id = node_id.getNodeValue();
                } else {
                    id = readItem(e,"id");
                }

                String type = readItem(e, UniversalModel.N_TYPE);
                String date = readItem(e, UniversalModel.N_DATE);
                String state = readItem(e, UniversalModel.N_STATE);
                String symbol = readItem(e, UniversalModel.N_SYMBOL);

                String title = readItem(e, UniversalModel.N_TITLE);
                String subject = readItem(e, UniversalModel.N_SUBJECT);

                String content = readItem(e, UniversalModel.N_CONTENT);
                String targets = readItem(e, UniversalModel.N_TARGETS);
                String tags = readItem(e, UniversalModel.N_TAGS);

                String specs = readItem(e, UniversalModel.N_SPECS);

                String location = readItem(e, UniversalModel.N_LOCATION);
                String coordinates = readItem(e, UniversalModel.N_COORDINATES);



                UniversalModel model = new DiagramModel();

                model.setId(id);
                model.setType(type);
                model.setDate(date);
                model.setState(state);
                model.setSymbol(symbol);

                model.setTitle(title);
                model.setSubject(subject);

                model.setContent(content);

                model.setTargets(targets);
                model.setTags(tags);

                model.setSpecs(specs);

                model.setLocation(location);
                model.setCoordinates(coordinates);

                store.addModel(model);
            }//element

        }//node

    }//parseContent

    private String readItem(Element element, String name) {
        String result = "";

        NodeList node = element.getElementsByTagName(name);
        if (node != null) {
            try {
                result = node.item(0).getTextContent();
            } catch (Exception e) {
                //e.printStackTrace();
                //expected
            }
        }

        return result;
    }//readItem



    private Document buildDocument(UniversalStore store) {

        // DOM DocumentBuilder liefert für Menschen sehr gut lesbare outputs
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();

            build = builder.newDocument();
            //build.setXmlStandalone(false);


            Element diagram = build.createElement("UniversalDiagram");
            diagram.setAttribute("version", diagram_version);

            /*
            diagram.setAttribute("author", diagram_author);

            Long time = System.currentTimeMillis();
            diagram.setAttribute("time", Long.toString(time));
             */

            build.appendChild(diagram);



            for (UniversalModel model : store.getModels()) {

                // create model
                Element node = build.createElement("model");
                node.setAttribute(UniversalModel.N_ID, model.getId());

                diagram.appendChild(node);

                //addElement(m,"id", model.getId());
                writeItem(node, UniversalModel.N_TYPE, model.getType());
                writeItem(node, UniversalModel.N_DATE, model.getDate());
                writeItem(node, UniversalModel.N_STATE, model.getState());
                writeItem(node, UniversalModel.N_SYMBOL, model.getSymbol());
                writeItem(node, UniversalModel.N_TITLE, model.getTitle());
                writeItem(node, UniversalModel.N_SUBJECT, model.getSubject());
                writeItem(node, UniversalModel.N_CONTENT, model.getContent());
                writeItem(node, UniversalModel.N_TARGETS, model.getTargets());
                writeItem(node, UniversalModel.N_TAGS, model.getTags());

                writeItem(node, UniversalModel.N_SPECS, model.getSpecs());
                writeItem(node, UniversalModel.N_LOCATION, model.getLocation());
                writeItem(node, UniversalModel.N_COORDINATES, model.getCoordinates());
            }

            return build;


        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }//buildDocument

    private void writeItem(Element parent, String name, String value) {

        Element element = build.createElement(name);
        element.appendChild(build.createTextNode(value));
        parent.appendChild(element);

    }


    /* --------------------------------windvolt-------------------------------- */

    private class ModelLoader extends AsyncTask<String, Void, Boolean> {

        HttpsURLConnection connection = null;
        InputStream contentstream = null;
        String url = null;

        UniversalDiagram diagram;

        public ModelLoader(UniversalDiagram set_diagram) {
            diagram = set_diagram;
        }

        @Override
        protected Boolean doInBackground(String... values) {
            url = values[0];


            try {

                URL uri = new URL(url);
                connection = (HttpsURLConnection) uri.openConnection();

                connection.setRequestMethod("GET");
                connection.setDoInput(true);


                connection.connect();

                if (connection.getResponseCode() == HttpsURLConnection.HTTP_OK) {

                    contentstream = connection.getInputStream();
                    buildContent(contentstream, diagram.getStore());

                    return true;
                }

            } catch (Exception e) {
                e.printStackTrace();
            }

            return false;
        }

        @Override
        protected void onPostExecute(Boolean result) {
            {
                if (contentstream != null) {
                    try {
                        contentstream.close();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
                if (connection != null) {
                    connection.disconnect();
                    //cooldown();
                }
            }//cleanup

            if (result) {
                diagram.setFocus(null, false);
            }

        }//onPostExecute


    }//ModelLoader
}
