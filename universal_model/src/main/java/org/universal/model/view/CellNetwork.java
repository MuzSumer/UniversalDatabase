/*
    This file is part of windvolt.

    created 2020 by Max Sumer
*/
package org.universal.model.view;

import android.content.Context;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.universal.model.meta.UniversalDiagram;
import org.universal.model.meta.UniversalModel;


public class CellNetwork extends AbstractCell {


    TextView marker;

    public CellNetwork(Context context) {
        super(context);
    }

    public CellNetwork(UniversalDiagram diagram, UniversalModel model, int iw, int ih) {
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
