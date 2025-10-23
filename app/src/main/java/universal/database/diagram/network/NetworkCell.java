/*
    This file is part of windvolt.

    created 2020 by Max Sumer
*/
package universal.database.diagram.network;

import android.content.Context;
import android.view.Gravity;
import android.widget.LinearLayout;

import universal.model.meta.Diagram;
import universal.model.meta.UniversalModel;


public class NetworkCell extends AbstractCell {


    public NetworkCell(Context context) {
        super(context);
    }

    public NetworkCell(Diagram diagram, UniversalModel model, int iw, int ih) {
        super(diagram, model, iw, ih);


        createBody();
        redraw();
    }


    private void createBody() {
        setSelected(false);

        setOrientation(LinearLayout.VERTICAL);
        setPadding(4, 2, 4, 4);


        setGravity(Gravity.CENTER);


        getTitle().setGravity(Gravity.CENTER);

        getImage().setMaxWidth(iw());
        getImage().setMaxHeight(ih());

        getSubject().setGravity(Gravity.CENTER);


        addView(getTitle());
        addView(getImage());
        addView(getSubject());

    }

}
