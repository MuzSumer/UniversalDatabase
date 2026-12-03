package org.universal;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.PictureDrawable;
import android.os.StrictMode;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.caverock.androidsvg.SVG;

import org.universal.model.R;
import org.universal.model.components.ActivityBrowser;
import org.universal.model.components.ActivityViewModel;
import org.universal.model.components.AssistedSearch;
import org.universal.model.data.AndroidXMLConnector;
import org.universal.model.impl.DiagramExpose;
import org.universal.model.impl.DiagramStore;
import org.universal.model.meta.UniversalDiagram;
import org.universal.model.meta.UniversalModel;
import org.universal.model.meta.UniversalStore;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.util.Random;


public final class UniversalDiagramUtil {

    private UniversalDiagramUtil() {}


    static int size = 155;




    static String setFolder = "lotus";
    static String prefix = "actn";
    static String format = ".gif";
    static int length = 3;

    public static int getSymbolsMaxSize() { return size; }

    public static String getSymbolPath() {
        return "file:///android_asset/" + fastload;
    }

    private static String fastload;

    /**
     * Installs a symbol set
     * @param set_size  number of images in the set
     * @param set_folder  the subfolder containing the images, or ""
     * @param set_prefix  identifier all image names start with, or ""
     * @param set_format  ".png", ".jpg", "*.gif"
     * @param set_length  fill idientifer with '0' forr length, ie 0001
     */
    public static void installSymbolSet(int set_size, String set_folder, String set_prefix, String set_format, int set_length) {
        size = set_size;
        setFolder = set_folder;
        prefix = set_prefix;
        format = set_format;
        length = set_length;

        String fastloadBuilder = "symbol_sets/";

        if (!setFolder.isEmpty()) fastloadBuilder += setFolder + "/";
        if (!prefix.isEmpty()) fastloadBuilder += prefix;

        fastload = fastloadBuilder;
    }




    // Ressources
    public static void loadSymbolRessource(Context context, ImageView image, String name) {

        if (setFolder.isEmpty()) return;

        if (name.isEmpty()) return;

        int s = Integer.parseInt(name);

        if (s < 0) name = Integer.toString(1);
        if (s > getSymbolsMaxSize()) name = Integer.toString(1);

        String ii = name;
        while (ii.length() < length) {
            ii = "0".concat(ii);
        }


        try {
            int image_id = context.getResources().getIdentifier(prefix + ii, "drawable", context.getPackageName());
            if (image_id != 0) {

                image.setImageResource(image_id);
            }
        } catch (Exception e) {
            // Fallback to Gemini generator if asset not found
            Bitmap geminiBitmap = generateSymbol(s, ii);
            image.setImageBitmap(geminiBitmap);
        }

    }


    // Assets
    public static void loadSymbolAsset(Context context, ImageView image, String name) {

        if (name.isEmpty()) return;

        if (name.equals("0")) return;



        String fileName = getFileName(name);

        try (InputStream is = context.getAssets().open(fileName)) {
            Bitmap bitmap = BitmapFactory.decodeStream(is);
            if (bitmap != null) {
                image.setImageBitmap(bitmap);
            }

        } catch (Exception e) {
            // Fallback to Gemini generator if asset not found
            Bitmap geminiBitmap = generateSymbol(Integer.parseInt(name), name);
            image.setImageBitmap(geminiBitmap);
        }

    }
    public static void loadScaledSymbolAsset(Context context, ImageView image, String name, int w, int h) {

        if (name == null) return;
        if (name.isEmpty()) return;


        String fileName = getFileName(name);

        try (InputStream is = context.getAssets().open(fileName)) {
            Bitmap bitmap = BitmapFactory.decodeStream(is);
            if (bitmap != null) {
                Bitmap scaled = Bitmap.createScaledBitmap(bitmap, w, h, false);

                image.setImageBitmap(bitmap);

            }

        } catch (Exception e) {
            // Fallback to Gemini generator if asset not found
            Bitmap geminiBitmap = generateSymbol(Integer.parseInt(name), name);
            image.setImageBitmap(geminiBitmap);
        }
    }



    // SVG
    public static void loadSymbolSVG(Context context, ImageView image, String symbol) {

        if (symbol == null || symbol.isEmpty()) return;


        String fileName = getFileName(symbol);


        try (InputStream inputStream = context.getAssets().open(fileName)) {
            // Parse SVG
            SVG svg = SVG.getFromInputStream(inputStream);

            // Convert SVG to Drawable
            Drawable drawable = new PictureDrawable(svg.renderToPicture());

            // Set to ImageView (Note: sometimes software layer is needed for PictureDrawable)
            image.setLayerType(View.LAYER_TYPE_SOFTWARE, null);
            image.setImageDrawable(drawable);
        } catch (Exception e) {
            // Fallback to Gemini generator if asset not found
            Bitmap geminiBitmap = generateSymbol(Integer.parseInt(symbol), symbol);
            image.setImageBitmap(geminiBitmap);
        }
    }
    public static void loadScaledSymbolSVG(Context context, ImageView image, String symbol, int w, int h) {


        if (symbol == null || symbol.isEmpty()) return;


        String fileName = getFileName(symbol);

        try (InputStream inputStream = context.getAssets().open(fileName)) {
            // Parse SVG
            SVG svg = SVG.getFromInputStream(inputStream);

            // Convert SVG to Drawable
            Drawable drawable = new PictureDrawable(svg.renderToPicture());

            image.setMinimumWidth(w);
            image.setMinimumHeight(h);
            image.setMaxWidth(w);
            image.setMaxHeight(h);

            // Set to ImageView (Note: sometimes software layer is needed for PictureDrawable)
            image.setLayerType(View.LAYER_TYPE_SOFTWARE, null);
            image.setImageDrawable(drawable);
        } catch (Exception e) {
            // Fallback to Gemini generator if asset not found
            Bitmap geminiBitmap = generateSymbol(Integer.parseInt(symbol), symbol);
            image.setImageBitmap(geminiBitmap);
        }
    }



    // Assets require the folder path and file extension (e.g., "food/food001.png")
    private static String getFileName(String id) {

        int iid = Integer.parseInt(id);
        if (iid < 1) id = "1";
        if (iid > getSymbolsMaxSize()) id = "1";

        String fileName = fastload;

        if (length > 0) {
            while (id.length() < length) {
                id = "0".concat(id);
            }
        }

        fileName += id + format;
        return fileName;
    }

    private static Bitmap generateSymbol(int id, String idStr) { // by gemini
        int width = 512;
        int height = 512;
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        android.graphics.Canvas canvas = new android.graphics.Canvas(bitmap);

        // Clean white card background
        canvas.drawColor(android.graphics.Color.WHITE);

        android.graphics.Paint paint = new android.graphics.Paint();
        paint.setAntiAlias(true);

        int[] accentColors = {
                android.graphics.Color.parseColor("#4285F4"), // Google Blue
                android.graphics.Color.parseColor("#34A853"), // Google Green
                android.graphics.Color.parseColor("#FBBC05"), // Google Yellow
                android.graphics.Color.parseColor("#EA4335"), // Google Red
                android.graphics.Color.parseColor("#AB47BC"), // Purple
                android.graphics.Color.parseColor("#00ACC1")  // Cyan
        };
        int accentColor = accentColors[Math.abs(id) % accentColors.length];

        // Card base rounded rect
        paint.setStyle(android.graphics.Paint.Style.FILL);
        paint.setColor(android.graphics.Color.parseColor("#F8F9FA"));
        canvas.drawRoundRect(24, 24, width - 24, height - 24, 64, 64, paint);

        // Soft circular accent glow behind icon
        paint.setColor(accentColor);
        paint.setAlpha(40);
        canvas.drawCircle(width / 2f, height / 2f + 10, 170, paint);

        // Main ink outline style (Charcoal black, smooth rounded joins)
        paint.setAlpha(255);
        paint.setStyle(android.graphics.Paint.Style.STROKE);
        paint.setStrokeWidth(14);
        paint.setColor(android.graphics.Color.parseColor("#202124"));

        int category = id % 8;
        switch (category) {
            case 0: // Drinks / Elegant Bottle & Wave Fill
                android.graphics.Path bottle = new android.graphics.Path();
                bottle.moveTo(width / 2f - 25, height / 2f - 120);
                bottle.lineTo(width / 2f + 25, height / 2f - 120);
                bottle.lineTo(width / 2f + 25, height / 2f - 80);
                bottle.quadTo(width / 2f + 50, height / 2f - 30, width / 2f + 45, height / 2f + 120);
                bottle.quadTo(width / 2f, height / 2f + 140, width / 2f - 45, height / 2f + 120);
                bottle.quadTo(width / 2f - 50, height / 2f - 30, width / 2f - 25, height / 2f - 80);
                bottle.close();
                canvas.drawPath(bottle, paint);

                paint.setStyle(android.graphics.Paint.Style.FILL);
                paint.setColor(accentColor);
                canvas.drawRect(width / 2f - 41, height / 2f + 10, width / 2f + 41, height / 2f + 116, paint);
                break;

            case 1: // Bakery / Artisanal Loaf with Bézier Curves
                android.graphics.Path loaf = new android.graphics.Path();
                loaf.moveTo(width / 2f - 120, height / 2f + 50);
                loaf.quadTo(width / 2f - 130, height / 2f - 20, width / 2f - 70, height / 2f - 60);
                loaf.quadTo(width / 2f, height / 2f - 90, width / 2f + 70, height / 2f - 60);
                loaf.quadTo(width / 2f + 130, height / 2f - 20, width / 2f + 120, height / 2f + 50);
                loaf.quadTo(width / 2f, height / 2f + 70, width / 2f - 120, height / 2f + 50);
                loaf.close();
                paint.setStyle(android.graphics.Paint.Style.STROKE);
                canvas.drawPath(loaf, paint);

                paint.setStyle(android.graphics.Paint.Style.FILL);
                paint.setColor(accentColor);
                canvas.drawCircle(width / 2f, height / 2f, 25, paint);
                break;

            case 2: // Dairy / Cheese Wedge with Organic Holes
                android.graphics.Path wedge = new android.graphics.Path();
                wedge.moveTo(width / 2f - 110, height / 2f + 70);
                wedge.lineTo(width / 2f + 120, height / 2f + 70);
                wedge.quadTo(width / 2f + 40, height / 2f - 20, width / 2f - 20, height / 2f - 90);
                wedge.close();
                paint.setStyle(android.graphics.Paint.Style.STROKE);
                canvas.drawPath(wedge, paint);

                paint.setStyle(android.graphics.Paint.Style.FILL);
                paint.setColor(accentColor);
                canvas.drawCircle(width / 2f + 15, height / 2f + 35, 16, paint);
                canvas.drawCircle(width / 2f - 30, height / 2f + 40, 10, paint);
                break;

            case 3: // Produce / Organic Avocado & Seed
                android.graphics.Path avo = new android.graphics.Path();
                avo.moveTo(width / 2f, height / 2f - 110);
                avo.cubicTo(width / 2f + 80, height / 2f - 100, width / 2f + 95, height / 2f + 60, width / 2f, height / 2f + 120);
                avo.cubicTo(width / 2f - 95, height / 2f + 60, width / 2f - 80, height / 2f - 100, width / 2f, height / 2f - 110);
                canvas.drawPath(avo, paint);

                paint.setStyle(android.graphics.Paint.Style.FILL);
                paint.setColor(accentColor);
                canvas.drawCircle(width / 2f, height / 2f + 30, 36, paint);
                break;

            case 4: // Meat & Fish / Streamlined Fish Silhouette
                android.graphics.Path fish = new android.graphics.Path();
                fish.moveTo(width / 2f - 120, height / 2f);
                fish.quadTo(width / 2f, height / 2f - 70, width / 2f + 90, height / 2f - 20);
                fish.lineTo(width / 2f + 130, height / 2f - 70);
                fish.lineTo(width / 2f + 130, height / 2f + 70);
                fish.lineTo(width / 2f + 90, height / 2f + 20);
                fish.quadTo(width / 2f, height / 2f + 70, width / 2f - 120, height / 2f);
                fish.close();
                paint.setStyle(android.graphics.Paint.Style.STROKE);
                canvas.drawPath(fish, paint);

                paint.setStyle(android.graphics.Paint.Style.FILL);
                paint.setColor(accentColor);
                canvas.drawCircle(width / 2f - 40, height / 2f, 12, paint);
                break;

            case 5: // Sweets / Segmented Chocolate Bar
                canvas.drawRoundRect(width / 2f - 90, height / 2f - 90, width / 2f + 90, height / 2f + 90, 24, 24, paint);
                paint.setStyle(android.graphics.Paint.Style.STROKE);
                canvas.drawLine(width / 2f, height / 2f - 90, width / 2f, height / 2f + 90, paint);
                canvas.drawLine(width / 2f - 90, height / 2f, width / 2f + 90, height / 2f, paint);

                paint.setStyle(android.graphics.Paint.Style.FILL);
                paint.setColor(accentColor);
                canvas.drawCircle(width / 2f - 45, height / 2f - 45, 18, paint);
                break;

            case 6: // Household / Spray Bottle
                canvas.drawRoundRect(width / 2f - 45, height / 2f - 30, width / 2f + 45, height / 2f + 120, 20, 20, paint);
                canvas.drawRect(width / 2f - 25, height / 2f - 80, width / 2f + 35, height / 2f - 30, paint);
                canvas.drawLine(width / 2f + 35, height / 2f - 60, width / 2f + 60, height / 2f - 50, paint);

                paint.setStyle(android.graphics.Paint.Style.FILL);
                paint.setColor(accentColor);
                canvas.drawRect(width / 2f - 35, height / 2f, width / 2f + 35, height / 2f + 90, paint);
                break;

            default:
                canvas.drawCircle(width / 2f, height / 2f + 10, 85, paint);
                paint.setStyle(android.graphics.Paint.Style.FILL);
                paint.setColor(accentColor);
                canvas.drawCircle(width / 2f, height / 2f + 10, 45, paint);
                break;
        }

        paint.setStyle(android.graphics.Paint.Style.FILL);
        paint.setColor(android.graphics.Color.parseColor("#5F6368"));
        paint.setTextSize(36);
        paint.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        canvas.drawText("#" + idStr, 64, 96, paint);

        return bitmap;
    }

    public static void openCell(Context activity, String folder, String id) {

        UniversalDiagram diagram = new DiagramExpose(activity, "*", null, null);
        UniversalStore Store = new DiagramStore(
                new AndroidXMLConnector(diagram.getVersion()),
                diagram, "index.xml");

        diagram.createStore(Store, "index.xml", folder);

        UniversalModel model = diagram.getStore().findModel(id);
        if (model == null) return;



        String content = model.getContent();


        if (content.isEmpty()) {
            Intent intent = new Intent(activity, ActivityViewModel.class);
            intent.putExtra("title", model.getSubject());
            intent.putExtra("folder", folder);
            intent.putExtra("id", id);

            activity.startActivity(intent);

            return;
        }

        // open url
        if (UniversalDiagramUtil.isRemote(content)) {
            Toast.makeText(activity, R.string.action_remote_loading, Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(activity, ActivityBrowser.class);
            intent.putExtra("title", model.getSubject());
            intent.putExtra("content", content);

            activity.startActivity(intent);

            return;
        }

        // search content
        {

            Toast.makeText(activity, R.string.action_remote_loading, Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(activity, ActivityBrowser.class);
            intent.putExtra("title", model.getSubject());
            intent.putExtra("content", "https://duckduckgo.com/search?q=" + model.getSubject() + "&rpl=1&ia=web");

            activity.startActivity(intent);
        }//search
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



    public static void openCell(Activity activity, String folder, String namespace, String version, String id) {

        // TODO assisted search

        Intent intent = new Intent(activity, AssistedSearch.class);

        intent.putExtra("folder", folder);
        intent.putExtra("namespace", namespace);
        intent.putExtra("version", version);

        intent.putExtra("id", id);

        activity.startActivity(intent);
    }


}
