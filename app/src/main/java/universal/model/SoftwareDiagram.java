package universal.model;

import android.content.Context;
import android.graphics.Color;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.RequiresApi;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import universal.database.R;

public class SoftwareDiagram {


    Context context;
    NestedScrollView scroll;
    public NestedScrollView getScroll() { return scroll; }
    RecyclerView diagram;
    public RecyclerView getDiagram() { return diagram; }


    LinearLayout control;
    public LinearLayout getControl() { return control; }

    TextView info;
    public TextView getInfo() { return info; }


    FloatingActionButton add, remove, share, search;

    public FloatingActionButton getAdd() { return add; }
    public FloatingActionButton getRemove() { return remove; }
    public FloatingActionButton getShare() { return share; }
    public FloatingActionButton getSearch() { return search; }


    public SoftwareDiagram(Context set_context) {
        context = set_context;
    }

    @RequiresApi(api = Build.VERSION_CODES.Q)
    public View creteDiagram() {

        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(4, 4, 4, 4);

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




        LinearLayout left = new LinearLayout(context);

        {
            left.setOrientation(LinearLayout.HORIZONTAL);
            left.setPadding(16, 4, 16, 4);


            share = new FloatingActionButton(context);
            share.setId(R.id.record_share);
            share.setImageResource(android.R.drawable.ic_menu_send);
            share.setTooltipText("share");

            left.addView(share);


            search = new FloatingActionButton(context);
            search.setId(R.id.record_search);
            search.setImageResource(android.R.drawable.ic_dialog_email);
            search.setTooltipText("search");
            search.setLeft(100);

            left.addView(search);


            control.addView(left);
        }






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

        }


        control.addView(info);




        LinearLayout right = new LinearLayout(context);
        {
            right.setOrientation(LinearLayout.HORIZONTAL);
            right.setPadding(16, 4, 16, 4);

            remove = new FloatingActionButton(context);
            remove.setId(R.id.record_remove);
            remove.setImageResource(android.R.drawable.ic_delete);
            remove.setTooltipText("remove");

            right.addView(remove);



            add = new FloatingActionButton(context);
            add.setId(R.id.record_add);
            add.setImageResource(android.R.drawable.ic_input_add);
            add.setTooltipText("add");

            right.addView(add);


            control.addView(right);
        }


















        layout.addView(scroll);
        layout.addView(control);


        // now constraint items

        //share.setLeftTopRightBottom(24, 12, 0, 12);

        //ConstraintSet cs = new ConstraintSet();

        //cs.clone(context, control.getId());
        //cs.connect(share.getId(), ConstraintSet.LEFT, ConstraintSet.PARENT_ID, ConstraintSet.LEFT, 24);
        //cs.connect(search.getId(), ConstraintSet.RIGHT, ConstraintSet.PARENT_ID, ConstraintSet.RIGHT, 124);

        //cs.applyTo(control);


        return layout;
    }


}
