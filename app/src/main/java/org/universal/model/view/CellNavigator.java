


/*
    This file is part of windvolt.

    created 2020 by Max Sumer
*/
package org.universal.model.view;

import android.content.Context;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.universal.model.meta.UniversalDiagram;
import org.universal.model.meta.UniversalModel;


public class CellNavigator extends AbstractCell {


    final static int size = 100;

    TextView spacer;

    public ImageView getNavigator() { return navigator; }

    public CellNavigator(Context context) {
        super(context);
    }

    public CellNavigator(UniversalDiagram diagram, UniversalModel model, int iw, int ih) {
        super(diagram, model, iw, ih);

        setOrientation(LinearLayout.HORIZONTAL);

        spacer = new TextView(getContext());

        navigator = new ImageView(getContext());
        navigator.setMinimumWidth(size);
        navigator.setMinimumHeight(size);
        navigator.setMaxWidth(size);
        navigator.setMaxHeight(size);



        createBody();
        redraw();
    }


    private void createBody() {
        setSelected(false);

        //setGravity(Gravity.CENTER);
        //getTitle().setGravity(Gravity.CENTER);
        // getSubject().setGravity(Gravity.CENTER);

        spacer.setWidth(0);
        addView(spacer);


        int more = android.R.drawable.ic_media_play;
        int less = android.R.drawable.ic_media_pause;


        getNavigator().setBackgroundResource(more);
        addView(getNavigator());


        getImage().setMaxWidth(iw());
        getImage().setMaxHeight(ih());
        addView(getImage());

        LinearLayout layout = new LinearLayout(getContext());
        layout.setOrientation(LinearLayout.VERTICAL);

        layout.addView(getTitle());
        layout.addView(getSubject());
        addView(layout);
    }

    public void redraw() {
        super.redraw();

    }

    public void setSpace(int value) {
        spacer.setWidth(value);
    }
}
