package universal.model;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.StrictMode;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.util.Random;

import universal.database.R;
import universal.model.components.ActivityBrowser;
import universal.model.components.ActivityViewModel;
import universal.model.data.AndroidXMLConnector;
import universal.model.impl.DiagramExpose;
import universal.model.impl.DiagramStore;
import universal.model.meta.UniversalDiagram;
import universal.model.meta.UniversalStore;
import universal.model.meta.UniversalModel;

public final class UniversalDiagramUtil {

    private UniversalDiagramUtil() {}


    static int size = 1000;



    static String prefix = "i";
    static int length = 4;

    public static void setSymbolSet(int index) {
        switch (index) {
            case 0:
                size = 1000;
                prefix = "i";
                length = 4;
                break;

            case 1:
                size = 155;
                prefix = "actn";
                length = 3;
                break;

        }
    }



    public static int getSymbolsMaxSize() { return size; }

    public static void loadSymbol(Context context, ImageView image, String name) {

        if (name.isEmpty()) return;

        int s = Integer.parseInt(name);

        if (s < 0) name = Integer.toString(size);
        if (s > getSymbolsMaxSize()) name = Integer.toString(getSymbolsMaxSize());

        String ii = name;
        while (ii.length() < length) {
            ii = "0".concat(ii);
        }

        try {
            int image_id = context.getResources().getIdentifier(prefix + ii, "drawable", context.getPackageName());
            if (image_id != 0) {

                image.setImageResource(image_id);
            }
        } catch (Exception e) {}

    }

    public static void loadScaledSymbol(Context context, ImageView image, String name, int w, int h) {

        int s = Integer.parseInt(name);

        if (s < 0) name = Integer.toString(size);
        if (s > getSymbolsMaxSize()) name = Integer.toString(getSymbolsMaxSize());

        String ii = name;
        while (ii.length() < length) {
            ii = "0".concat(ii);
        }

        try {
            int image_id = context.getResources().getIdentifier(prefix + ii, "drawable", context.getPackageName());
            if (image_id != 0) {
                Drawable drawable = context.getResources().getDrawable(image_id, context.getTheme());
                Bitmap bitmap = ((BitmapDrawable)drawable).getBitmap();
                Bitmap scaled = Bitmap.createScaledBitmap(bitmap, w, h, false);

                image.setImageBitmap(scaled);
            }
        } catch (Exception e) {}

    }




    public static String findReverseAddress(double latitude, double longitude) {

        String city_name = "";


        StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.Builder().permitAll().build();
        StrictMode.setThreadPolicy(policy);

        HttpURLConnection connection = null;
        {
            try {
                String uri = "https://nominatim.openstreetmap.org/reverse?format=json";
                uri += "&lat=" + Double.toString(latitude).replace(",", ".");
                uri += "&lon=" + Double.toString(longitude).replace(",", ".");
                uri += "&zoom=16";
                //uri += "&key=ExpoDrive";

                URL url = new URL(uri);
                connection = (HttpURLConnection) url.openConnection();

                BufferedInputStream stream = new BufferedInputStream(connection.getInputStream());
                InputStreamReader input = new InputStreamReader(stream, StandardCharsets.UTF_8);
                BufferedReader reader = new BufferedReader(input);

                String line = reader.readLine();

                reader.close();
                input.close();
                stream.close();

                connection.disconnect();


                String[] words = line.split("\",\"");
                for (String word : words) {

                    if (word.contains("display_name")) {
                        city_name = word.substring(15);
                    }
                }


            } catch (Exception e) {
                if (connection != null) connection.disconnect();

                e.printStackTrace();
                return "";
            }
        }
        return city_name;
    }



    public static String trim(String value) {
        String trimmed = value;

        trimmed.replace("     ", " ");
        trimmed.replace("    ", " ");
        trimmed.replace("   ", " ");
        trimmed.replace("  ", " ");

        // trim leading spaces
        while (trimmed.startsWith(" ")) {
            trimmed = trimmed.substring(1);
        }

        // trim end spaces
        while (trimmed.endsWith(" ")) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }



        return trimmed;
    }

    public static String trim(TextView view) {
        String value = view.getText().toString();

        return trim(value);
    }


    public static String removeReference(String references, String exception) {
        String[] list = references.split(",");
        references = "";

        for (String target_id : list) {
            if (!target_id.isEmpty()) {
                if (!target_id.equals(exception)) {
                    if (references.isEmpty()) references = target_id;
                    else references += "," + target_id;
                }
            }//empty
        }//list

        return references;
    }


    public static String randomSymbol() {
        return Integer.toString(randomInteger(size));
    }

    public static int randomInteger(int max_int) {
        Random random = new Random();
        return random.nextInt(max_int)+1;
    }

    public static String shortCoordinates(double latitude, double longitude) {
        DecimalFormat df = new DecimalFormat("000.0000");

        return df.format(latitude) + "/" + df.format(longitude);
    }

    public static boolean isNumeric(String str) {
        return str != null && str.matches("[-+]?\\d*\\.?\\d+");
    }

    public static boolean isRemote(String exp) {

        if (exp.startsWith("http")) return true;
        if (exp.startsWith("*/")) return true;
        if (exp.startsWith("#/")) return true;

        return false;
    }




    public static double distanceInKilometers(String c0, String c1) {
        double earthRadiusKm = 6371;

        String words0[] = c0.split("/");
        double lat0 = Double.parseDouble(words0[0]);
        double lon0 = Double.parseDouble(words0[1]);

        String words1[] = c1.split("/");
        double lat1 = Double.parseDouble(words1[0]);
        double lon1 = Double.parseDouble(words1[1]);

        return distanceInKilometers(lat0, lon0, lat1, lon1);
    }

    public static double distanceInKilometers(double lat0, double lon0, double lat1, double lon1) {
        double earthRadiusKm = 6371;

        double dlat = radians(lat1 - lat0);
        double dlon = radians(lon1 - lon0);


        double rlat0 = radians(lat0);
        double rlat1 = radians(lat1);

        double a = Math.sin(dlat/2) * Math.sin(dlat/2) + Math.sin(dlon/2) * Math.sin(dlon/2) * Math.cos(rlat0) * Math.cos(rlat1);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1-a));

        return c * earthRadiusKm;
    }

    private static double radians(double degrees) {
        return degrees * Math.PI / 180;
    }



    public static void setDBounds(Drawable d, int r, int l, int t) {
        d.setBounds(l-r, t-r, l+r, t+r);
    }



    public static void openCell(Activity activity, String namespace, String folder, String id) {

        UniversalDiagram diagram = new DiagramExpose(activity, null, null);
        UniversalStore Store = new DiagramStore(new AndroidXMLConnector(), diagram, namespace);

        diagram.createStore(Store, namespace, folder);

        UniversalModel model = diagram.getStore().findModel(id);
        if (model == null) return;



        String content = model.getContent();


        if (content.isEmpty()) {
            Intent intent = new Intent(activity, ActivityViewModel.class);
            intent.putExtra("title", model.getSubject());
            intent.putExtra("namespace", namespace);
            intent.putExtra("folder", folder);
            intent.putExtra("id", id);

            activity.startActivity(intent);

            return;
        }

        // open url
        if (UniversalDiagramUtil.isRemote(content)) {
            Toast.makeText(activity, R.string.action_load, Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(activity, ActivityBrowser.class);
            intent.putExtra("title", model.getSubject());
            intent.putExtra("content", content);

            activity.startActivity(intent);

            return;
        }

        // search content
        {

            Toast.makeText(activity, R.string.action_load, Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(activity, ActivityBrowser.class);
            intent.putExtra("title", model.getSubject());
            intent.putExtra("content", "https://duckduckgo.com/search?q=" + model.getSubject() + "&rpl=1&ia=web");

            activity.startActivity(intent);
        }//search
    }


}
