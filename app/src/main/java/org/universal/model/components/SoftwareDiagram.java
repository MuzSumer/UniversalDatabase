package org.universal.model.components;

import android.os.Build;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.RequiresApi;
import androidx.core.widget.NestedScrollView;

import org.universal.database.R;
import org.universal.model.meta.ResponsiveModel;


/**
 * SoftwareDiagram sd = new SoftwareDiagram(getApplicationContext());
 *         View view = sd.creteDiagram();
 *         setContentView(view);
 *         ViewCompat.setOnApplyWindowInsetsListener(view, (v, insets) -> {
 *             Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
 *             v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
 *             return insets;
 *         });
 *         RecyclerView diagram = new RecyclerView(getApplicationContext());
 *         sd.getContent().addView(diagram);
 *         createStore(diagram, sd.getScroll());
 *         sd.getInfo().setText(getString(R.string.diagram_notice2));
 *         sd.addL("share", android.R.drawable.ic_input_get);
 *         sd.addL("search", android.R.drawable.ic_dialog_email);
 *         sd.addR("remove", android.R.drawable.ic_delete);
 *         sd.addR("add", android.R.drawable.ic_input_add);
 *         sd.bindActions(sd_action);
 */
public class SoftwareDiagram {

    NestedScrollView scroll;
    public NestedScrollView getScroll() { return scroll; }
    LinearLayout content;
    public LinearLayout getContent() { return content; }



    SoftwareController control;
    public SoftwareController getControl() { return control; }


    ResponsiveModel callback;

    final LinearLayout header;

    public SoftwareDiagram(ResponsiveModel callback) {
        this.callback = callback;

        header = new LinearLayout(callback.getActivity());
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setLayoutParams(
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT
                        ,LinearLayout.LayoutParams.WRAP_CONTENT,
                        1.0f
                )
        );
    }

    public void addHeader(View view) {

        header.addView(view);
    }


    public View creteDiagram() {

        LinearLayout display = new LinearLayout(callback.getActivity());
        display.setOrientation(LinearLayout.VERTICAL);
        display.setPadding(4, 4, 4, 4);


        LinearLayout actions = new LinearLayout(callback.getActivity());
        actions.setOrientation(LinearLayout.HORIZONTAL);

        display.addView(actions);

        actions.setGravity(View.TEXT_ALIGNMENT_CENTER);
        actions.addView(header);




        scroll = new NestedScrollView(callback.getActivity());
        scroll.setId(R.id.scroll);
        scroll.setBackgroundResource(R.drawable.um_rbox_background);
        scroll.setLayoutParams(
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT
                        ,0, 1.0f
                )
        );




        content = new LinearLayout(callback.getActivity());
        content.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(content);


        display.addView(scroll);

        control = new SoftwareController(callback.getActivity());
        display.addView(control.creteControl());

        return display;
    }


    public void addL(String action, int res_id) {
        control.addL(action, res_id);
    }

    public void addR(String action, int res_id) {
        control.addR(action, res_id);
    }

    public TextView getInfo() {
        return control.getInfo();
    }





    public void bindActions(View.OnClickListener onClick) {
        getControl().bindActions(onClick);
    }
}
