package universal.model.components;

import android.content.Context;
import android.os.Build;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.RequiresApi;
import androidx.core.widget.NestedScrollView;

import universal.database.R;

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
public class UMSoftwareDiagram {


    Context context;



    NestedScrollView scroll;
    public NestedScrollView getScroll() { return scroll; }
    LinearLayout content;
    public LinearLayout getContent() { return content; }



    UMSoftwareController control;
    public UMSoftwareController getControl() { return control; }



    public UMSoftwareDiagram(Context set_context) {
        context = set_context;
    }

    @RequiresApi(api = Build.VERSION_CODES.Q)
    public View creteDiagram() {

        LinearLayout display = new LinearLayout(context);
        display.setOrientation(LinearLayout.VERTICAL);
        display.setPadding(4, 4, 4, 4);

        scroll = new NestedScrollView(context);
        scroll.setId(R.id.scroll);
        scroll.setBackgroundResource(R.drawable.um_rbox_background);
        scroll.setLayoutParams(
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT
                        ,0, 1.0f
                )
        );




        content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(content);


        display.addView(scroll);

        control = new UMSoftwareController(context);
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
