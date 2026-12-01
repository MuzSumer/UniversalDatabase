package org.database;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Arrays;

import org.universal.model.components.SoftwareDiagram;
import org.universal.model.data.AndroidXMLConnector;
import org.universal.model.dialog.EditorProperties;
import org.universal.model.dialog.Voice;
import org.universal.model.impl.DiagramExpose;
import org.universal.model.impl.DiagramStore;
import org.universal.model.meta.UniversalDiagram;
import org.universal.model.meta.ResponsiveModel;
import org.universal.model.meta.UniversalStore;
import org.universal.model.meta.UniversalModel;

import org.universal.database.R;


public class AppGuide extends AppCompatActivity implements ResponsiveModel {

    final static String namespace = "guide.xml";

    UniversalDiagram diagram;
    public UniversalDiagram diagram() { return diagram; }


    @SuppressLint("NewApi")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);



        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            //actionBar.setDisplayHomeAsUpEnabled(true);

            actionBar.setTitle(getString(R.string.app_guide));

        }


        //View view = getLayoutInflater().inflate(R.layout.um_diagram, null);
        //setContentView(view);

        //createStore(view.findViewById(R.id.diagram), view.findViewById(R.id.scroll));

        SoftwareDiagram sd = new SoftwareDiagram(this);
        View view = sd.creteDiagram();

        setContentView(view);

        RecyclerView diagram = new RecyclerView(getApplicationContext());
        sd.getContent().addView(diagram);

        createStore(diagram, sd.getScroll());

        registerActions(sd);



        ViewCompat.setOnApplyWindowInsetsListener(view, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });



        sd.getInfo().setText(getString(R.string.app_guide));


        LinearLayoutManager manager = new LinearLayoutManager(getApplication());
        diagram().getDiagram().setLayoutManager(manager);


        diagram().getDiagram().setAdapter(
                diagram().createModelAdapter(AppGuide.this, R.layout.um_view_with_content)
        );
    }


    private void openVideo(UniversalModel model) {


        String youtubeUrl = model.getContent();
        youtubeUrl = "https://youtube.com/shorts/EByfJ36UZtc?is=uHFJu_B5fKge302_";

        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(youtubeUrl));
        startActivity(intent);

    }

    private void addGuideTopic(String title, String subject, String content) {
        UniversalModel model = diagram().getStore().createDefaultModel(title, subject);
        model.setSymbol("");
        model.setContent(content);
    }

    private void createStore(RecyclerView diagram, NestedScrollView scroll) {
        this.diagram = new DiagramExpose(getApplicationContext(), "*", diagram, scroll);

        UniversalStore Store = new DiagramStore(new AndroidXMLConnector("*"), diagram(), namespace);

        diagram().createStore(Store, namespace, "");

        diagram().getStore().close();



        addGuideTopic("Reihenfolge", "Ändern der Reihenfolge", "Klicke und halte das Bild.");

        addGuideTopic("Eigenschaften", "Editor für die Modell Eigenschaften", "Klicke auf das Bild, um den Editor zu öffnen.");

        addGuideTopic("Reports", "HTML/PDF Report", "Erstelle einen HTML Report und drucke ihn auf PDF.");
        addGuideTopic("Reports", "E-Mail", "Erstelle einen E-Mail Report.");

        addGuideTopic("Symbole", "1000 Symbole", "Klicke auf das Symbol, um ein Anderes zu wählen.");

        addGuideTopic("Sicherheit", "Speicherung in der APP", "Die XML-Dateien werden innerhalb der App gespeichert und können nur von der App gelesen werden.");

        addGuideTopic("Backup", "Backup der Datenbank", "Backup auf Google Drive (benötigt Firebase).");

        addGuideTopic("Cloud", "Remote Datenbank", "Untertützung für http und SFTP.");

        addGuideTopic("Fotografie", "Schnappschüsse und Alben", "Schnappschuss in der App und Massenimport.");
    }



    private void performAction(String action) {

    }


    private void registerActions(SoftwareDiagram sd) {


        sd.addL("share", android.R.drawable.ic_menu_sort_by_size);
        sd.addL("search", android.R.drawable.ic_menu_share);

        sd.addR("remove", android.R.drawable.ic_delete);
        sd.addR("add", android.R.drawable.ic_input_add);

        sd.bindActions(sd_action);
    }
    private View.OnClickListener sd_action = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            String action = v.getContentDescription().toString();

            performAction(action);
        }
    };



    @Override
    public void submitModel(UniversalModel model) {

    }

    @Override
    public void submitNewModel(UniversalModel model) {

    }

    public void customizeModelView(RecyclerView.ViewHolder set_mv, UniversalModel model) {

        /*
        mv.getTitle().setOnClickListener(selectCell());
        mv.getSubject().setOnClickListener(selectCell());
        mv.getDate().setOnClickListener(editCell());
        mv.getType().setOnClickListener(editCell());
        mv.getState().setOnClickListener(editCell());
        mv.getOpenLocation().setOnClickListener(openMap());
        mv.getLocation().setOnClickListener(wrongLocation());
        mv.getImage().setOnClickListener(editCell());
         */

        DiagramExpose.UniversalModelViewHolder mv = (DiagramExpose.UniversalModelViewHolder) set_mv;



        {
            mv.getSubject().setTooltipText(model.getContent());

            mv.itemView.setOnClickListener(openCell());
            mv.getImage().setOnClickListener(editCell());

            mv.getSubject().setOnClickListener(openCell());

        }//subject

        {
            mv.getTags().setTextColor(Color.GRAY);
            //mv.getTags().setTextColor(getColor(getContext(), android.R.color.system_primary_light));

            mv.getTags().setText(model.getTags());
        }//tags




        // model editor
        //mv.getImage().setOnClickListener(editCell());
        //expo().getStore().loadLocalImage(getApplicationContext(), mv.getImage(), model.getSymbol());
        mv.getImage().setImageResource(android.R.drawable.ic_menu_myplaces);
    }//custom

    @Override
    public void restoreLastState() {

    }

    @Override
    public Activity getActivity() {
        return this;
    }

    @Override
    public void manage() {

    }

    @Override
    public void load(String folder) {

    }

    @Override
    public void save(Intent intent) {

    }


    private class CellSelect implements View.OnClickListener {

        @Override
        public void onClick(View v) {
            String id = v.getContentDescription().toString();
            UniversalModel model = diagram().getStore().findModel(id);

            boolean focused = id.equals(diagram().getSelected());
            diagram().setFocus(id, false);

            if (!focused) {
                diagram.selectAndFocusModel(model);
                Voice.speak(model.getSubject());
            }
        }
    }
    private class CellEdit implements View.OnClickListener {

        @Override
        public void onClick(View v) {
            String id = v.getContentDescription().toString();
            UniversalModel model = diagram().getStore().findModel(id);




            UniversalModel focused = diagram().getSelectedModel();

            if (focused == null) {
                diagram().setFocus(model.getId(), false);
                diagram().redraw(false);
                Voice.speak(model.getSubject());
                return;
            }

            boolean isFocused = model.getId().equals(focused.getId());


            if (!isFocused) {
                diagram().setFocus(model.getId(), false);
                diagram().redraw(true);
                Voice.speak(model.getSubject());
                return;
            }



            String[] array_type = getResources().getStringArray(R.array.types);
            ArrayList<String> types = new ArrayList<>(Arrays.asList(array_type));

            String[] array_state = getResources().getStringArray(R.array.states);
            ArrayList<String> states = new ArrayList<>(Arrays.asList(array_state));


            EditorProperties editor = new EditorProperties(diagram(), AppGuide.this, model,
                    types, states);
            editor.show(getSupportFragmentManager(), "");
        }
    }
    private class CellOpen implements View.OnClickListener {

        @Override
        public void onClick(View v) {
            String id = v.getContentDescription().toString();
            UniversalModel model = diagram().getStore().findModel(id);

            boolean isFocus = id.equals(diagram().getSelected());

            if (!isFocus) {

                diagram().setFocus(id, false);

                Voice.speak(model.getSubject());
                return;
            }

            // open video

            openVideo(model);

            //expo().openCell(AppGuide.this, id);
        }
    }








    private final CellSelect selectCell = new CellSelect();
    private final CellEdit editCell = new CellEdit();
    private final CellOpen openCell = new CellOpen();


    public View.OnClickListener selectCell() { return selectCell; }
    public View.OnClickListener openCell() { return openCell; }
    public View.OnClickListener editCell() { return editCell; }

}