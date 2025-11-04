package universal.database;

import android.annotation.SuppressLint;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import universal.model.impl.DiagramExpose;
import universal.model.impl.DiagramStore;
import universal.model.meta.Store;
import universal.model.meta.UniversalModel;


public class AppGuide extends AppCompatActivity {

    final static String namespace = "guide.xml";

    DiagramExpose expo;
    public DiagramExpose expo() { return expo; }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.system_guide_diagram);


        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            //actionBar.setDisplayHomeAsUpEnabled(true);

            actionBar.setTitle(getString(R.string.app_guide));

        }


        createStore();


        LinearLayoutManager manager = new LinearLayoutManager(getApplication());
        expo().getDiagram().setLayoutManager(manager);

        ModelAdapter adapter = new ModelAdapter();
        expo().getDiagram().setAdapter(adapter);

    }



    private void addGuideTopic(String title, String subject, String content) {
        UniversalModel model = expo().getStore().createDefaultModel(title, subject);
        model.setContent(content);
    }

    private void createStore() {
        expo = new DiagramExpose(getApplicationContext(), findViewById(R.id.diagram), findViewById(R.id.scroll));

        Store store = new DiagramStore(expo(), namespace);
        expo().createStore(store, namespace, "");

        expo().getStore().close();



        addGuideTopic("Reihenfolge", "Ändern der Reihenfolge", "Zwischen Bild und Text klicken und halten.");

        addGuideTopic("Eigenschaften", "Editor für die Modell Eigenschaften", "Klicke auf das Bild, um den Editor zu öffnen.");

        addGuideTopic("Reports", "HTML/PDF Report", "Erstelle einen HTML Report und drucke ihn auf PDF.");
        addGuideTopic("Reports", "E-Mail", "Erstelle einen E-Mail Report.");

        addGuideTopic("Symbole", "1000 Symbole", "Klicke auf das Symbol, um ein Anderes zu wählen.");

        addGuideTopic("Sicherheit", "Speicherung in der APP", "Die XML-Dateien werden innerhalb der App gespeichert und können nur von der App gelesen werden.");

        addGuideTopic("Backup", "Backup der Datenbank", "Backup auf Google Drive (benötigt Firebase).");

        addGuideTopic("Cloud", "Remote Datenbank", "Untertützung für http und SFTP.");

        addGuideTopic("Fotografie", "Schnappschüsse und Alben", "Schnappschuss in der App und Massenimport.");
    }


    public void customizeModelView(DiagramExpose.UniversalModelViewHolder mv, UniversalModel model) {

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


        {
            mv.getSubject().setTooltipText(model.getContent());

        }//subject

        {
            mv.getTags().setTextColor(Color.GRAY);
            //mv.getTags().setTextColor(getColor(getContext(), android.R.color.system_primary_light));

            mv.getTags().setText(model.getTags());
        }//tags




        // model editor
        //mv.getImage().setOnClickListener(editCell());
        expo().getStore().loadLocalImage(getApplicationContext(), mv.getImage(), model.getSymbol());

    }//custom

    class ModelAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

        @RequiresApi(api = Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
        @SuppressLint("UseCompatLoadingForDrawables")
        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
            UniversalModel model = expo().getStore().getModelAt(position);
            DiagramExpose.UniversalModelViewHolder mv = (DiagramExpose.UniversalModelViewHolder) holder;

            expo().writeModelToView(mv, model);
            customizeModelView(mv, model);
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return expo().createModelView(LayoutInflater.from(expo().getContext()).inflate(R.layout.diagram_item_content, parent, false));
        }

        @Override
        public int getItemCount() {
            return expo().getStore().size();
        }


    }//ModelAdapter






    public View.OnClickListener selectCell() { return cellSelect; }


    public View.OnClickListener openCell() { return cellOpen; }


    public View.OnClickListener editCell() { return cellEdit; }



    private final View.OnClickListener cellSelect = view -> {
        String id = view.getContentDescription().toString();

        expo().setFocus(id, false);
    };

    private final View.OnClickListener cellEdit = view -> {
        String id = view.getContentDescription().toString();
        UniversalModel model = expo().getStore().findModel(id);


        UniversalModel focused = expo().getSelectedModel();

        if (focused == null) {
            expo().setFocus(model.getId(), false);
            expo().redraw(false);

            return;
        }

        if (model.getId() != focused.getId()) {
            expo().setFocus(model.getId(), false);
            expo().redraw(true);

            return;
        }

        if (model.getId() == focused.getId()) {

        }


    };

    private final View.OnClickListener cellOpen = view -> {
        String id = view.getContentDescription().toString();

        if (!expo().getSelected().equals(id)) {

            expo().setFocus(id, false);
        }


        /*
        Intent intent = new Intent(getActivity(), ViewPlace.class);
        intent.putExtra("namespace", expo().getNamespace());
        intent.putExtra("folder", expo().getFolder());
        intent.putExtra("id", id);

        startActivity(intent);
         */

    };
}