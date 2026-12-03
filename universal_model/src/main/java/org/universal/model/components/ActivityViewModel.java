package org.universal.model.components;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import org.universal.UniversalDiagramUtil;
import org.universal.model.R;
import org.universal.model.data.AndroidXMLConnector;
import org.universal.model.impl.DiagramExpose;
import org.universal.model.impl.DiagramStore;
import org.universal.model.meta.UniversalDiagram;
import org.universal.model.meta.UniversalModel;
import org.universal.model.meta.UniversalStore;

/**
 * shows the model
 */
public class ActivityViewModel extends AppCompatActivity {


    UniversalDiagram diagram;
    public UniversalDiagram diagram() { return diagram; }



    String folder, namespace, version;

    String id, title;
    UniversalModel model;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.um_dialog_model_view);

        title = getIntent().getStringExtra("title");

        folder = getIntent().getStringExtra("folder");
        namespace = getIntent().getStringExtra("namespace");

        id = getIntent().getStringExtra("id");


        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            //actionBar.setDisplayHomeAsUpEnabled(true);

            actionBar.setTitle(title);

        }

        createStore();

        model = diagram().getStore().findModel(id);
        if (model == null) return;

        writeModelToView();
    }

    private void createStore() {
        diagram = new DiagramExpose(getApplicationContext(), "*",null, null);

        UniversalStore Store = new DiagramStore(
                new AndroidXMLConnector(diagram.getVersion()),
                diagram(), diagram().getStore().getNamespace());
        diagram().createStore(Store, diagram().getStore().getNamespace(), diagram().getFolder());
    }

    private void writeModelToView() {
        edit_id = findViewById(R.id.edit_id);
        display_id = findViewById(R.id.display_id);
        display_date = findViewById(R.id.display_date);

        edit_title = findViewById(R.id.edit_title);
        //edit_title.setInputType(InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        edit_subject = findViewById(R.id.edit_subject);
        //edit_subject.setInputType(InputType.TYPE_TEXT_FLAG_CAP_WORDS);

        edit_symbol = findViewById(R.id.edit_symbol);
        edit_content = findViewById(R.id.edit_content);
        edit_tags = findViewById(R.id.edit_tags);
        edit_targets = findViewById(R.id.edit_targets);

        edit_type = findViewById(R.id.edit_type);
        edit_state = findViewById(R.id.edit_state);

        edit_specs = findViewById(R.id.edit_specs);
        image = findViewById(R.id.symbol_view);


        Button button = findViewById(R.id.create_sample);
        button.setVisibility(TextView.GONE);


        edit_id.setText(model.getId());
        display_id.setText(model.getId());
        display_date.setText(model.getDate());

        edit_targets.setText(model.getTargets());

        edit_symbol.setText(model.getSymbol());
        edit_title.setText(model.getTitle());
        edit_subject.setText(model.getSubject());

        edit_content.setText(model.getContent());
        edit_tags.setText(model.getTags());

        edit_specs.setText(model.getSpecs());

        UniversalDiagramUtil.loadSymbolAsset(getApplicationContext(), image, model.getSymbol());
        //diagram().getStore().loadLocalImage(getApplicationContext(), image, model.getSymbol());

    }




    EditText edit_id, edit_symbol, edit_title, edit_subject, edit_content, edit_tags, edit_targets, edit_specs;
    Spinner edit_type, edit_state;

    TextView display_id, display_date;

    ImageView image;
}
