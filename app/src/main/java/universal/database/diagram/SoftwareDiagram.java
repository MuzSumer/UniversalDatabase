package universal.database.diagram;

import android.content.Context;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import universal.model.impl.DiagramExpose;
import universal.model.meta.Diagram;

public class SoftwareDiagram extends LinearLayout {

    NestedScrollView scrollView;
    RecyclerView diagram;




    CoordinatorLayout control;


    TextView info;
    FloatingActionButton add;
    FloatingActionButton del;
    FloatingActionButton search;
    FloatingActionButton share;




    public SoftwareDiagram(Context context) {
        super(context);


        scrollView = new NestedScrollView(getContext());
        scrollView.setLayoutParams(new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));

        diagram = new RecyclerView(getContext());
        diagram.setLayoutParams(new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));

        scrollView.addView(diagram);



        control = new CoordinatorLayout(getContext());
        control.setLayoutParams(new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));

        add = new FloatingActionButton(getContext());
        add.setMaxWidth(64);
        add.setMaxHeight(64);


        control.addView(add);


        addView(scrollView);
        addView(control);
    }

    public Diagram createDiagram() {
        Diagram diagram1 = new DiagramExpose(getContext(), diagram, scrollView);

        return diagram1;
    }

}
