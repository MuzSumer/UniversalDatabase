package org.universal.model.components;

import android.content.Intent;
import android.content.res.Resources;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.appcompat.app.ActionBar;
import androidx.core.graphics.Insets;
import androidx.core.view.MenuCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.RecyclerView;

import org.universal.model.R;
import org.universal.model.components.model.DiagramActivityBase;
import org.universal.model.dialog.EditorProperties;
import org.universal.model.dialog.RemoveMany;
import org.universal.model.impl.DiagramExpose;
import org.universal.model.meta.UniversalDiagram;
import org.universal.model.meta.UniversalModel;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;

/**
 * UniversalDiagramActivity is launched by another activity or fragment
 * Intent intent = new Intent(this, UniversalDiagramActivity.class);
 * intent.setDataString("namespace", "namespace");
 * intent.setDataString("folder", "folder");
 * intent.setDataString("title", "title");
 * startActivity(intent);
 */
public class ArchiveActivity extends DiagramActivityBase {

    String namespace = "temp.xml";
    String folder = "";

    String version = "*";

    String id;

    String title;
    String symbol;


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

            actionBar.setTitle(title);
        }

        View view = getLayoutInflater().inflate(R.layout.um_diagram, null);
        ViewCompat.setOnApplyWindowInsetsListener(view.findViewById(R.id.container), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        setContentView(view);

        UniversalDiagram diagram = createDiagram(view, folder, namespace, version, R.layout.um_view_with_content);
    }





    public void performAction(String action) {
        super.performAction(action);

        switch (action) {

            case "add":
                UniversalModel model = null;

                Resources res = getApplicationContext().getResources();

                String[] array_type = res.getStringArray(R.array.states);
                String[] array_state = res.getStringArray(R.array.types);

                editModelDialog(model, array_type, array_state);

                break;

            case "remove":

                RemoveMany remove = new RemoveMany(diagram(), diagram().getFolder());
                remove.show(getSupportFragmentManager(), "remove");

                break;

        }
    }





    public void customizeModelView(RecyclerView.ViewHolder set_mv, UniversalModel model) {
        super.customizeModelView(set_mv, model);

        DiagramExpose.UniversalModelViewHolder mv = (DiagramExpose.UniversalModelViewHolder) set_mv;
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

        unregisterForContextMenu(mv.getImage());
        if (focused != null) if (model.getId().equals(focused.getId())) registerForContextMenu(mv.getImage());

    }//custom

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







    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_app, menu);

        MenuCompat.setGroupDividerEnabled(menu, true);

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();



        // show settings
        if (id == R.string.action_edit) {

            Intent intent = new Intent(this, ArchiveEditActivity.class);
            intent.putExtra("namespace", namespace);
            intent.putExtra("folder", folder);
            intent.putExtra("id", diagram().getSelected());
            intent.putExtra("title", title);
            intent.putExtra("symbol", symbol);

            startActivity(intent);

            finish();

            return true;
        }




        return super.onOptionsItemSelected(item);
    }//menu


}
