package universal.model.impl;

import android.content.Context;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import universal.database.R;

public class SoftwareController {

    Context context;


    LinearLayout control;
    public LinearLayout control() { return control; }



    LinearLayout left;
    public LinearLayout left() { return left; }



    TextView info;
    public TextView getInfo() { return info; }



    LinearLayout right;
    public LinearLayout right() { return right; }







    public SoftwareController(Context set_context) {
        context = set_context;
    }


    public View creteControl() {

        control = new LinearLayout(context);
        control.setOrientation(LinearLayout.HORIZONTAL);

        control.setId(R.id.control);
        control.setPadding(16, 4, 16, 4);
        //control.setGravity(Gravity.CENTER);
        control.setBackgroundResource(R.drawable.um_rbox_dark);
        control.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));





        left = new LinearLayout(context);
        left.setOrientation(LinearLayout.HORIZONTAL);



        info = new TextView(context);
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



        right = new LinearLayout(context);
        right.setOrientation(LinearLayout.HORIZONTAL);



        control.addView(left);
        control.addView(info);
        control.addView(right);




        return control;
    }


    public void addL(String action, int res_id) {
        ImageButton b = createButton(action, res_id);


        left().addView(b);
    }

    public void addR(String action, int res_id) {
        ImageButton b = createButton(action, res_id);

        right().addView(b);
    }


    final int BUTTON_SIZE = 102;
    private ImageButton createButton(String action, int res_id) {
        ImageButton b = new ImageButton(context);
        b.setTooltipText(action);
        b.setContentDescription(action);
        b.setImageResource(res_id);
        b.setBackgroundResource(R.drawable.um_rcircle);
        //b.setBackgroundResource(0);
        //b.offsetLeftAndRight(24);

        b.setMinimumWidth(BUTTON_SIZE);
        b.setMaxWidth(BUTTON_SIZE);
        b.setMinimumHeight(BUTTON_SIZE);
        b.setMaxHeight(BUTTON_SIZE);

        b.setClickable(true);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(8, 1, 8, 1);
        b.setLayoutParams(lp);

        return b;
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


    /*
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
     */
}
