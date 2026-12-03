package org.database.diagram.editors;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.MenuCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.universal.UniversalDiagramUtil;
import org.universal.database.R;
import org.universal.model.components.base.DiagramActivityBase;
import org.universal.model.data.AndroidXMLConnector;
import org.universal.model.dialog.EditorProperties;
import org.universal.model.dialog.RemoveMany;
import org.universal.model.dialog.Voice;
import org.universal.model.impl.DiagramExpose;
import org.universal.model.impl.DiagramStore;
import org.universal.model.meta.UniversalDiagram;
import org.universal.model.meta.UniversalModel;
import org.universal.model.meta.UniversalStore;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;

/**
 * ArchiveRditFragment manages expose stored in folders
 * it has its own Model Adapter that handles quick edit
 */
public class ArchiveEditActivity extends DiagramActivityBase {

    String folder;
    String namespace;
    String version;
    String title;
    String symbol;
    String id;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        folder = getIntent().getStringExtra("folder");
        namespace = getIntent().getStringExtra("namespace");
        version = getIntent().getStringExtra("version");
        title = getIntent().getStringExtra("title");
        symbol = getIntent().getStringExtra("symbol");
        id = getIntent().getStringExtra("id");



        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            //actionBar.setDisplayHomeAsUpEnabled(true);

            actionBar.setTitle(title + "  (quickedit)");
        }


        View view = getLayoutInflater().inflate(org.universal.model.R.layout.um_diagram, null);
        ViewCompat.setOnApplyWindowInsetsListener(view.findViewById(org.universal.model.R.id.container), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        setContentView(view);


        //UniversalDiagram diagram = createDiagram(view, folder, namespace, version, org.universal.model.R.layout.um_view_with_content);

        diagram = new DiagramExpose(getApplicationContext(), version, view.findViewById(org.universal.model.R.id.diagram), view.findViewById(org.universal.model.R.id.scroll));

        UniversalStore store = new DiagramStore(new AndroidXMLConnector(version), diagram, namespace);
        diagram.createStore(store, namespace, folder);

        registerActions(view);


        TextView info = view.findViewById(org.universal.model.R.id.textView);
        info.setText(getString(org.universal.model.R.string.diagram_notice1));


        LinearLayoutManager manager = new LinearLayoutManager(getApplicationContext());
        diagram.getDiagram().setLayoutManager(manager);

        diagram.getDiagram().setAdapter(
                //diagram.createModelAdapter(ArchiveEditActivity.this, org.universal.model.R.layout.um_view_with_content)
                new ModelAdapter()
        );
    }




    public void performAction(String action) {
        switch (action) {

            case "add":
                UniversalModel model = null;

                Resources res = getApplicationContext().getResources();

                String[] array_type = res.getStringArray(org.universal.model.R.array.states);
                ArrayList<String> types = new ArrayList<>(Arrays.asList(array_type));


                String[] array_state = res.getStringArray(org.universal.model.R.array.types);
                ArrayList<String> states = new ArrayList<>(Arrays.asList(array_state));


                EditorProperties editor = new EditorProperties(diagram(), ArchiveEditActivity.this, model,
                        types, states);
                editor.show(getSupportFragmentManager(), "");

                break;

            case "remove":

                RemoveMany remove = new RemoveMany(diagram(), diagram().getFolder());
                remove.show(getSupportFragmentManager(), "remove");

                break;

        }
    }


    public void editModel(UniversalModel model) {
        //super.editModel(model);


        Resources res = getApplicationContext().getResources();

        String[] array_type = res.getStringArray(R.array.app_types);
        String[] array_state = res.getStringArray(R.array.app_states);

        editModelDialog(model, array_type, array_state);
    }

    public void openModel(UniversalModel model) {
        UniversalDiagramUtil.openCell(getActivity(), diagram().getFolder(), diagram().getStore().getNamespace(), diagram().getVersion(), model.getId());
    }

    private void sortSubject() {
        Comparator comparator = new Comparator<String>() {
            @Override
            public int compare(String s0, String s1) {
                return s0.compareTo(s1);
            }
        };

        boolean sort = true;

        int loop = 0;
        while (sort && loop<8) {
            loop++;


            boolean sorted = true;

            for (int p = 0; p< diagram().getStore().size()-1; p++) {

                UniversalModel m0 = diagram().getStore().getModelAt(p);
                UniversalModel m1 = diagram().getStore().getModelAt(p+1);

                String s0 = diagram().getStore().getModelAt(p).getSubject().toUpperCase();
                String s1 = diagram().getStore().getModelAt(p+1).getSubject().toUpperCase();

                if (comparator.compare(m0.getSubject(), m1.getSubject()) > 0) {
                    Log.i("sort", s0 + "," + s1);

                    sorted = false;
                    diagram().getStore().swapModel(m0, m1);
                }

            }//next


            if (sorted) sort = false;
        }//while



        // rebuid index
        int i = 100;
        for (UniversalModel model : diagram().getStore().getModels()) {
            model.setId(Integer.toString(i++));
        }

        diagram().getStore().saveModel(diagram());
        diagram().setFocus(null, false);
    }


    public void customizeModelView(RecyclerView.ViewHolder set_mv, UniversalModel model) {
        //super.customizeModelView(set_mv, model);

        ModelAdapter.ModelViewHolder mv = (ModelAdapter.ModelViewHolder) set_mv;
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

        mv.itemView.setOnClickListener(openCell());

        {
            mv.getSubject().setTooltipText(model.getContent());
            mv.getSubject().setOnClickListener(openCell());

        }//subject

        {
            mv.getTags().setTextColor(Color.GRAY);
            //mv.getTags().setTextColor(getColor(getContext(), android.R.color.system_primary_light));

            //mv.getTags().setText(model.getTags());
        }//tags




        // model editor
        mv.getImage().setOnClickListener(editCell());
        diagram().getStore().loadLocalImage(getApplicationContext(), mv.getImage(), model.getSymbol());


        UniversalModel focused = diagram().getSelectedModel();

        /*
        unregisterForContextMenu(mv.getImage());
        if (focused != null) {
            boolean isFocused = model.getId().equals(focused.getId());
            if (isFocused) registerForContextMenu(mv.getImage());
        }
         */

    }//custom




    /*
    new layout, overlay
     */
    class ModelAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {



        @SuppressLint("UseCompatLoadingForDrawables")
        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
            UniversalModel model = diagram().getStore().getModelAt(position);
            String id = model.getId();

            ModelAdapter.ModelViewHolder mv = (ModelAdapter.ModelViewHolder) holder;
            View view = mv.itemView;

            view.setContentDescription(id);
            view.setOnClickListener(openCell());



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
                if (id.equals(diagram().getSelected())) {
                    view.setBackground(AppCompatResources.getDrawable(diagram().getContext(), org.universal.model.R.drawable.um_rbox_selected));
                } else {
                    view.setBackground(AppCompatResources.getDrawable(diagram().getContext(), org.universal.model.R.drawable.um_rbox_background));
                }
            }// selection


            {
                if (id.equals(diagram().getSelected())) {
                    layout.post(() -> {
                        int l = layout.getMeasuredWidth()*3/5;
                        // select
                        Drawable d = diagram().getContext().getDrawable(org.universal.model.R.drawable.um_dot_green);
                        int t = 23;
                        UniversalDiagramUtil.setDBounds(d, 16, l, t);

                        // edit
                        Drawable e = diagram().getContext().getDrawable(org.universal.model.R.drawable.um_dot_blue);
                        t = 77;
                        UniversalDiagramUtil.setDBounds(e, 16, l, t);

                        // location
                        Drawable f = diagram().getContext().getDrawable(org.universal.model.R.drawable.um_dot_red);
                        t = layout.getMeasuredHeight() - 23;
                        UniversalDiagramUtil.setDBounds(f, 16, l, t);


                        // image
                        Drawable g = diagram().getContext().getDrawable(org.universal.model.R.drawable.um_dot_white);
                        l = mv.getImage().getMeasuredWidth()/2;
                        t = mv.itemView.getMeasuredHeight()/2;
                        UniversalDiagramUtil.setDBounds(g, 32, l, t);



                        layout.getOverlay().clear();
                        layout.getOverlay().add(d);
                        layout.getOverlay().add(e);
                        layout.getOverlay().add(f);
                        layout.getOverlay().add(g);
                    });
                } else {
                    layout.post(() -> {
                        int l = layout.getMeasuredWidth()*3/5;

                        Drawable d = diagram().getContext().getDrawable(org.universal.model.R.drawable.um_dot_yellow);
                        int t = 23;
                        d.setBounds(l-16, t-16, l+16, t+16);


                        layout.getOverlay().clear();
                        layout.getOverlay().add(d);
                        //layout.getOverlay().add(e);
                    });
                }
            }// overlay



            // date
            mv.getDate().setText(model.getDate());


            {
                try {
                    mv.getType().setText(model.getType());
                    mv.getState().setText(model.getState());
                } catch (Exception e) {
                    mv.getType().setText(model.getType());
                    mv.getState().setText(model.getState());
                }


                mv.getType().setContentDescription(id);
                mv.getState().setContentDescription(id);

                mv.getType().setOnClickListener(editCell());
                mv.getState().setOnClickListener(editCell());

            }// type, state


            {
                mv.getTitle().setText(model.getTitle());
                mv.getTitle().setContentDescription(id);
                mv.getTitle().setOnClickListener(v -> diagram().setFocus(id, false));
                mv.getTitle().addTextChangedListener(new TextWatcher() {

                    @Override
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {
                        String id = mv.getTitle().getContentDescription().toString();
                        UniversalModel edit = diagram().getStore().findModel(id);

                        edit.setTitle(UniversalDiagramUtil.trim(mv.getTitle()));
                        diagram().getStore().saveModel(diagram());
                    }

                    @Override
                    public void afterTextChanged(Editable s) {
                    }
                });


                mv.getSubject().setText(model.getSubject());
                mv.getSubject().setContentDescription(id);
                mv.getSubject().setOnClickListener(v -> diagram().setFocus(id, false));
                mv.getSubject().addTextChangedListener(new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {
                        String id = mv.getTitle().getContentDescription().toString();
                        UniversalModel edit = diagram().getStore().findModel(id);

                        edit.setSubject(UniversalDiagramUtil.trim(mv.getSubject()));
                        diagram().getStore().saveModel(diagram());
                    }

                    @Override
                    public void afterTextChanged(Editable s) {
                    }
                });
            }// title, subject


            {
                mv.getContent().setText(model.getContent());
                mv.getSpecs().setText(model.getSpecs());
                mv.getTags().setText(model.getTags());
            }// content, specs, tags


            {
                mv.getOpenLocation().setContentDescription(id);

                mv.getLocation().setText(model.getLocation());
                mv.getLocation().setContentDescription(id);

            }// location


            {
                mv.getImage().setContentDescription(id);

                mv.getImage().setOnClickListener(editCell());


                registerForContextMenu(mv.getImage());

                //setImage(mv.getImage(), model.getSymbol(), 80);

            }// image


            customizeModelView(mv, model);
        }





        private void setImage(ImageView image, String image_path, int size) {

            if (image_path.isEmpty()) return;

            File home = new File(diagram().getContext().getFilesDir(), diagram().getFolder());
            File symbol = new File(home, image_path);

            int iw, ih;

            if (symbol.exists()) {
                try {

                    BitmapDrawable drawable = new BitmapDrawable(symbol.getAbsolutePath());



                    int w = drawable.getIntrinsicWidth();
                    int h = drawable.getIntrinsicHeight();

                    if (w > h) { // landscape
                        ih = size;
                        iw = size * h/w;
                    } else {
                        ih = size;
                        iw = size * w/h;
                    }

                    Bitmap scaled = Bitmap.createScaledBitmap(drawable.getBitmap(), iw, ih, false);

                    image.setMinimumWidth(iw);
                    image.setMaxWidth(iw);
                    image.setMinimumHeight(ih);
                    image.setMaxHeight(ih);

                    image.setImageBitmap(scaled);

                    //getImage().setImageURI();
                } catch (Exception e) {
                    // expected
                }
            }
        }

        @Override
        public int getItemCount() {
            return diagram().getStore().size();
        }




        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

            return new ModelAdapter.ModelViewHolder(LayoutInflater.from(diagram().getContext()).inflate(org.universal.model.R.layout.um_quick_redact, parent, false));
        }


        class ModelViewHolder extends RecyclerView.ViewHolder {

            ConstraintLayout layout;
            ConstraintLayout getLayout() { return layout; }

            TextView date, type, state;
            TextView getDate() { return date; }
            TextView getType() { return type; }
            TextView getState() { return state; }

            EditText title, subject;
            EditText getTitle() { return title; }
            EditText getSubject() { return subject; }


            TextView content, specs, tags;
            public TextView getContent() { return content; }
            public TextView getSpecs() { return specs; }
            public TextView getTags() { return tags; }


            TextView location;
            public TextView getLocation() { return location; }


            ImageView image;
            ImageView getImage() { return image; }


            ImageView openLocation;
            ImageView getOpenLocation() { return openLocation; }



            public ModelViewHolder(@NonNull View itemView) {
                super(itemView);

                layout = itemView.findViewById(org.universal.model.R.id.layout);
                //item = itemView.findViewById(R.id.item);

                image = itemView.findViewById(org.universal.model.R.id.item_image);
                openLocation = itemView.findViewById(org.universal.model.R.id.open_location);


                date = itemView.findViewById(org.universal.model.R.id.item_date);
                type = itemView.findViewById(org.universal.model.R.id.item_type);
                state = itemView.findViewById(org.universal.model.R.id.item_state);

                title = itemView.findViewById(org.universal.model.R.id.quickedit_title);
                subject = itemView.findViewById(org.universal.model.R.id.quickedit_subject);

                content = itemView.findViewById(org.universal.model.R.id.item_content);
                specs = itemView.findViewById(org.universal.model.R.id.item_specs);
                tags = itemView.findViewById(org.universal.model.R.id.item_tags);

                location = itemView.findViewById(org.universal.model.R.id.item_location);
            }


        }
    }//ModelAdapter






    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(org.universal.model.R.menu.um_menu_editormode_edit, menu);

        MenuCompat.setGroupDividerEnabled(menu, true);

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();



        // show settings
        if (id == org.universal.model.R.id.menu_action_view_switch) {

            Intent intent = new Intent(this, ArchiveActivity.class);
            intent.putExtra("folder", folder);
            intent.putExtra("namespace", namespace);
            intent.putExtra("version", version);
            intent.putExtra("title", title);
            intent.putExtra("symbol", symbol);
            intent.putExtra("id", diagram().getSelected());

            startActivity(intent);

            finish();

            return true;
        }


        // voice on/off
        if (id == R.id.menu_action_voice_switch) {
            Voice.toggleAloud(getApplicationContext());
        }


        return super.onOptionsItemSelected(item);
    }//menu
}
