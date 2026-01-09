package universal.model;

import android.content.Context;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import universal.database.R;

public class SoftwareDiagram {

    NestedScrollView scroll;
    public NestedScrollView getScroll() { return scroll; }
    RecyclerView diagram;
    public RecyclerView getDiagram() { return diagram; }


    ConstraintLayout control;
    public ConstraintLayout getControl() { return control; }

    TextView info;
    public TextView getInfo() { return info; }


    FloatingActionButton add;
    public FloatingActionButton getAdd() { return add; }

    FloatingActionButton remove;
    public FloatingActionButton getRemove() { return remove; }

    public SoftwareDiagram() {

    }

    public View creteDiagram(Context context) {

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
                        //LinearLayout.LayoutParams.MATCH_PARENT
                        //,1.0f
                )
        );
        //scroll.setBottom(20);



        LinearLayout inner = new LinearLayout(context);
        inner.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(inner);

        diagram = new RecyclerView(context);
        diagram.setId(R.id.diagram);
        diagram.setPadding(12, 12, 12, 12);
        inner.addView(diagram);


        control = new ConstraintLayout(context);
        control.setId(R.id.control);
        control.setLayoutParams(
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                )
        );




        add = new FloatingActionButton(context);
        add.setId(R.id.record_add);
        add.setTooltipText("test");

        add.setLayoutParams(new LinearLayout.LayoutParams(48, 48));
        add.setLeft(24);
        add.setLeft(control.getLeft() + 120);
        add.setTop(control.getTop());
        add.setBottom(control.getBottom());

        control.addView(add);

        info = new TextView(context);
        //info.setid(R.id.textView);
        info.setText("info");
        control.addView(info);

        remove = new FloatingActionButton(context);
        remove.setId(R.id.record_remove);
        remove.setTooltipText("test");



        remove.setLayoutParams(new LinearLayout.LayoutParams(48, 48));
        remove.setTop(control.getTop());
        remove.setRight(control.getRight() - 120);
        remove.setBottom(control.getBottom());

        control.addView(remove);

        layout.addView(scroll);
        layout.addView(control);



        return layout;
    }


}
