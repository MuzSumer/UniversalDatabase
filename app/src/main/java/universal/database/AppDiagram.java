package universal.database;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Locale;

import universal.model.DiagramUtil;
import universal.model.dialog.EditorProperties;
import universal.model.dialog.RemoveMany;
import universal.model.impl.DiagramExpose;
import universal.model.impl.DiagramStore;
import universal.model.meta.Store;
import universal.model.meta.UniversalModel;

public class AppDiagram extends AppCompatActivity implements TextToSpeech.OnInitListener {

    DiagramExpose expo;
    public DiagramExpose expo() { return expo; }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.tab0_diagram);


        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            //actionBar.setDisplayHomeAsUpEnabled(true);

            actionBar.setTitle(getIntent().getStringExtra("namespace"));

        }


        createStore();
        registerActions();

        LinearLayoutManager manager = new LinearLayoutManager(getApplication());
        expo().getDiagram().setLayoutManager(manager);

        ModelAdapter adapter = new ModelAdapter(expo().getContext());
        expo().getDiagram().setAdapter(adapter);

    }




    private void createStore() {
        expo = new DiagramExpose(getApplicationContext(), findViewById(R.id.diagram), findViewById(R.id.scroll));

        String namespace = getIntent().getStringExtra("namespace");
        String folder = getIntent().getStringExtra("folder");

        Store store = new DiagramStore(expo(), namespace);
        expo().createStore(store, namespace, folder);

        expo().getStore().close();

    }


    private void registerActions() {



        findViewById(R.id.record_add).setOnClickListener(
                v -> {

                    UniversalModel model = null;

                    Resources res = getApplicationContext().getResources();

                    String[] array_type = res.getStringArray(R.array.type);
                    ArrayList<String> types = new ArrayList<>(Arrays.asList(array_type));


                    String[] array_state = res.getStringArray(R.array.state);
                    ArrayList<String> states = new ArrayList<>(Arrays.asList(array_state));


                    EditorProperties editor = new EditorProperties(expo(), types, states, model);
                    editor.show(getSupportFragmentManager(), "");


                    /*
                    UniversalModel model = expo().getStore().createDefaultModel("Anwendungsgebiet", "Medikament");
                        //expo().getStore().saveLocalModel(expo(), expo().getFolder());

                        expo().setFocus(model.getId(), false);

                        expo().scrollToEnd();
                     */
                }
        );

        findViewById(R.id.record_remove).setOnClickListener(
                v -> {

                    RemoveMany editor = new RemoveMany(expo());
                    editor.show(getSupportFragmentManager(), "remove");
                }
        );


        findViewById(R.id.record_share).setOnClickListener(
                v -> {

                    Toast.makeText(getApplicationContext(), getString(R.string.report_generation), Toast.LENGTH_SHORT).show();
                    speak(getString(R.string.report_generation));

                    Toast.makeText(getApplicationContext(), getString(R.string.action_data_warning), Toast.LENGTH_LONG).show();
                    speak(getString(R.string.action_data_warning));


                }
        );


        findViewById(R.id.record_search).setOnClickListener(
                v -> {

                    Toast.makeText(getApplicationContext(), getString(R.string.action_data_warning), Toast.LENGTH_LONG).show();
                    speak(getString(R.string.action_data_warning));

                    Intent intent = new Intent(Intent.ACTION_SEND);
                    intent.setType("text/html");


                }
        );
    }

    public void customViewItem(DiagramExpose.UniversalModelViewHolder mv, UniversalModel model) {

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
            String id = model.getId();

            DiagramExpose.UniversalModelViewHolder mv = (DiagramExpose.UniversalModelViewHolder) holder;


            mv.itemView.setContentDescription(id);
            mv.itemView.setOnClickListener(openCell());



            ConstraintLayout layout = mv.getLayout();
            layout.setContentDescription(id);


            // hovering
            /*
            mv.getLayout().setOnFocusChangeListener(new View.OnFocusChangeListener() {
                @Override
                public void onFocusChange(View v, boolean hasFocus) {
                    String id1 = v.getContentDescription().toString();

                    message(id);
                }
            });

            mv.getLayout().setOnHoverListener((view1, event) -> {

                String id1 = view1.getContentDescription().toString();


                switch (event.getAction()) {
                    case MotionEvent.ACTION_HOVER_ENTER:
                        message("enter " + id1);
                        break;
                    case MotionEvent.ACTION_HOVER_MOVE:
                        message("move " + id1);
                        break;
                    case MotionEvent.ACTION_HOVER_EXIT:
                        message("exit " + id1);
                        break;
                }
                return false;
            });
             */


            {
                if (id.equals(expo().getSelected())) {
                    mv.itemView.setBackground(AppCompatResources.getDrawable(getApplicationContext(), R.drawable.app_rbox_selected));
                    registerForContextMenu(mv.getImage());
                } else {
                    mv.itemView.setBackground(AppCompatResources.getDrawable(getApplicationContext(), R.drawable.app_rbox_background));
                    unregisterForContextMenu(mv.getImage());
                }
            }// selection


            {
                if (id.equals(expo().getSelected())) {
                    layout.post(() -> {
                        int l = layout.getMeasuredWidth()*3/5;
                        // select
                        Drawable d = getApplicationContext().getDrawable(R.drawable.item_dot_green);
                        int t = 23;
                        DiagramUtil.setDBounds(d, 16, l, t);

                        // edit
                        Drawable e = getApplicationContext().getDrawable(R.drawable.item_dot_blue);
                        t = 77;
                        DiagramUtil.setDBounds(e, 16, l, t);

                        // location
                        Drawable f = getApplicationContext().getDrawable(R.drawable.item_dot_red);
                        t = layout.getMeasuredHeight() - 23;
                        DiagramUtil.setDBounds(f, 16, l, t);


                        // image
                        Drawable g = getApplicationContext().getDrawable(R.drawable.item_dot_white);
                        l = mv.getImage().getMeasuredWidth()/2;
                        t = mv.itemView.getMeasuredHeight()/2;
                        DiagramUtil.setDBounds(g, 32, l, t);



                        layout.getOverlay().clear();
                        layout.getOverlay().add(d);
                        layout.getOverlay().add(e);
                        layout.getOverlay().add(f);
                        //layout.getOverlay().add(g);
                    });
                } else {
                    layout.post(() -> {
                        int l = layout.getMeasuredWidth()*3/5;

                        Drawable d = getApplicationContext().getDrawable(R.drawable.item_dot_yellow);
                        int t = 23;

                        DiagramUtil.setDBounds(d, 16, t, l);


                        layout.getOverlay().clear();
                        layout.getOverlay().add(d);
                        //layout.getOverlay().add(e);
                    });
                }
            }// overlay



            {

                mv.getDate().setText(model.getDate() + " \uD83D\uDCB1");
                mv.getDate().setContentDescription(id);



                try {
                    mv.getType().setText(model.getType());
                    mv.getState().setText(model.getState());
                } catch (Exception e) {
                    mv.getType().setText(model.getType());
                    mv.getState().setText(model.getState());
                }


                mv.getType().setContentDescription(id);
                mv.getState().setContentDescription(id);

                //mv.getType().setOnClickListener(editCell());
                //mv.getState().setOnClickListener(editCell());

            }// date, type, state


            {
                mv.getTitle().setContentDescription(id);
                mv.getTitle().setText(model.getTitle());

                mv.getSubject().setContentDescription(id);
                mv.getSubject().setText(model.getSubject());

            }// title, subject


            {
                mv.getContent().setText(model.getContent());
                mv.getSpecs().setText(model.getSpecs());
                mv.getTags().setText(model.getTags());
            }// content, specs, tags


            {
                mv.getOpenLocation().setContentDescription(id);
                mv.getLocation().setContentDescription(id);

                mv.getLocation().setText(model.getLocation());
            }// location


            {
                mv.getImage().setContentDescription(id);
                //expo().setImage(mv.getImage(), model.getSymbol(), getResources().getInteger(R.integer.cell_size_small));

            }// image


            customViewItem(mv, model);
        }







        Context context;
        public ModelAdapter(Context classContext) {
            context = classContext;
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return expo().createViewHolder(LayoutInflater.from(context).inflate(R.layout.diagram_item_content, parent, false));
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

            Resources res = getApplicationContext().getResources();

            String[] array_type = res.getStringArray(R.array.type_speak);
            ArrayList<String> types = new ArrayList<>(Arrays.asList(array_type));


            String[] array_state = res.getStringArray(R.array.state);
            ArrayList<String> states = new ArrayList<>(Arrays.asList(array_state));

            EditorProperties editor = new EditorProperties(expo(), types, states, model);
            editor.show(getSupportFragmentManager(), "");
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




    TextToSpeech tts;
    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS) {
            int result = tts.setLanguage(Locale.GERMAN);

            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Toast.makeText(getApplicationContext(), "error tts", Toast.LENGTH_LONG).show();
            }

        }
    }
    private void speak(String subject) {

        tts.speak(subject, TextToSpeech.QUEUE_FLUSH, null, null);
        //Toast.makeText(getContext(), subject, Toast.LENGTH_SHORT).show();

    }
}
