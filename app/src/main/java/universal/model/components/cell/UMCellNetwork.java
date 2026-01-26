/*
    This file is part of windvolt.

    created 2020 by Max Sumer
*/
package universal.model.components.cell;

import android.content.Context;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

import universal.model.meta.UMDiagram;
import universal.model.meta.UMUniversalModel;


public class UMCellNetwork extends UMAbstractCell {


    TextView marker;

    public UMCellNetwork(Context context) {
        super(context);
    }

    public UMCellNetwork(UMDiagram diagram, UMUniversalModel model, int iw, int ih) {
        super(diagram, model, iw, ih);


        setOrientation(LinearLayout.VERTICAL);
        createBody();
        redraw();
    }


    private void createBody() {
        setSelected(false);


        setPadding(4, 2, 4, 4);


        setGravity(Gravity.CENTER);
        marker = new TextView(getContext());
        marker.setGravity(Gravity.END);
        marker.setTextSize(12);
        marker.setTextColor(Color.BLUE);



        getTitle().setGravity(Gravity.CENTER);

        getImage().setMaxWidth(iw());
        getImage().setMaxHeight(ih());

        getSubject().setGravity(Gravity.CENTER);


        addView(marker, 0);

        addView(getTitle());
        addView(getImage());
        addView(getSubject());
    }

    public void redraw() {
        super.redraw();

        marker.setText("");

        boolean noTargets = getModel().getTargets().isEmpty();
        if (!noTargets) marker.setText("+ ");
    }

}
