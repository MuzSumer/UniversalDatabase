package universal.model.impl;

import android.content.Context;
import android.graphics.Color;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import universal.database.R;

/**
 * SoftwareDiagram sd = new SoftwareDiagram(getApplicationContext());
 *         View view = sd.creteDiagram();
 *
 *         //createStore(findViewById(R.id.diagram), findViewById(R.id.scroll));
 *         createStore(sd.getDiagram(), sd.getScroll());
 *
 *         //setContentView(R.layout.activity_diagram_drawer);
 *         setContentView(view);
 *
 *         ViewCompat.setOnApplyWindowInsetsListener(view, (v, insets) -> {
 *             Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
 *             v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
 *             return insets;
 *         });
 *
 *
 *         String i = getString(R.string.diagram_notice2);
 *         sd.getInfo().setText(i);
 *
 *
 *         sd.addL("share", android.R.drawable.ic_input_get);
 *         sd.addL("search", android.R.drawable.ic_dialog_email);
 *
 *         sd.addR("remove", android.R.drawable.ic_delete);
 *         sd.addR("add", android.R.drawable.ic_input_add);
 *
 *         sd.bindActions(sd_action);
 */
public class SoftwareDiagram {




    Context context;



    NestedScrollView scroll;
    public NestedScrollView getScroll() { return scroll; }
    RecyclerView diagram;
    public RecyclerView getDiagram() { return diagram; }


    LinearLayout control;
    public LinearLayout getControl() { return control; }



    LinearLayout left;
    public LinearLayout left() { return left; }


    LinearLayout right;
    public LinearLayout right() { return right; }




    TextView info;
    public TextView getInfo() { return info; }



    public SoftwareDiagram(Context set_context) {
        context = set_context;
    }

    @RequiresApi(api = Build.VERSION_CODES.Q)
    public View creteDiagram() {

        LinearLayout display = new LinearLayout(context);
        display.setOrientation(LinearLayout.VERTICAL);
        display.setPadding(4, 4, 4, 4);

        scroll = new NestedScrollView(context);
        scroll.setId(R.id.scroll);
        scroll.setBackgroundResource(R.drawable.app_rbox_background);
        scroll.setLayoutParams(
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT
                        ,0, 1.0f
                )
        );




        LinearLayout inner = new LinearLayout(context);
        inner.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(inner);



        diagram = new RecyclerView(context);
        diagram.setId(R.id.diagram);
        diagram.setPadding(12, 12, 12, 12);
        inner.addView(diagram);





        control = new LinearLayout(context);
        control.setId(R.id.control);
        control.setPadding(16, 4, 16, 4);
        //control.setGravity(Gravity.CENTER);
        control.setBackgroundResource(R.drawable.app_rbox_dark);
        control.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));





        left = new LinearLayout(context);


        left.setOrientation(LinearLayout.HORIZONTAL);


        control.addView(left);






        info = new TextView(context);
        {
            //info.setid(R.id.textView);
            info.setText("\n    info    ");
            info.setTextColor(Color.WHITE);

            info.setLayoutParams(
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT,
                            1.0f
                    )
            );
            info.setGravity(Gravity.CENTER);
            info.setPadding(0, 16, 0, 2);

        }//info


        control.addView(info);




        right = new LinearLayout(context);
        right.setOrientation(LinearLayout.HORIZONTAL);
        right.setPadding(16, 4, 16, 4);

        control.addView(right);


        display.addView(scroll);
        display.addView(control);

        return display;
    }


    public void addL(String action, int res_id) {
        ImageButton b = createButton(action, res_id);


        left().addView(b);
    }

    public void addR(String action, int res_id) {
        ImageButton b = createButton(action, res_id);

        right().addView(b);
    }


    private ImageButton createButton(String action, int res_id) {
        ImageButton b = new ImageButton(context);
        b.setTooltipText(action);
        b.setContentDescription(action);
        b.setImageResource(res_id);
        b.setBackgroundResource(R.drawable.app_circle);
        //b.setBackgroundResource(0);
        //b.offsetLeftAndRight(24);

        b.setMinimumWidth(120);
        b.setMaxWidth(120);
        b.setMinimumHeight(120);
        b.setMaxHeight(120);

        b.setClickable(true);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(8, 1, 8, 1);
        b.setLayoutParams(lp);

        return b;
    }



    private FloatingActionButton createFab(String action, int res_id) {
        StyleButton fab = new StyleButton(context);
        //fab.setId();
        fab.setTooltipText(action);
        fab.setContentDescription(action);
        fab.setImageResource(res_id);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(12, 1, 12, 1);
        fab.setLayoutParams(lp);

        return fab;
    }

    class StyleButton extends FloatingActionButton {

        public StyleButton(@NonNull Context context) {
            super(context, null, android.R.style.Theme_Black_NoTitleBar);
            //1super(context, null, android.R.style.Widget_Material_Button_Borderless_Colored);
            //super(new ContextThemeWrapper(context, android.R.style.Theme_Material_NoActionBar));
        }
    }

    public void bindActions(View.OnClickListener onClick) {
        for (int p=0; p<left().getChildCount(); p++) {
            ImageButton b = (ImageButton) left().getChildAt(p);
            b.setOnClickListener(onClick);
        }

        for (int p=0; p<right().getChildCount(); p++) {
            ImageButton b = (ImageButton) right().getChildAt(p);
            b.setOnClickListener(onClick);
        }
    }
}
