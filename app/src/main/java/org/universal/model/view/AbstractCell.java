/*
    This file is part of windvolt.

    created 2020 by Max Sumer
*/
package org.universal.model.view;

import android.content.Context;
import android.graphics.Color;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.content.res.AppCompatResources;

import org.universal.UniversalDiagramUtil;
import org.universal.database.R;
import org.universal.model.meta.UniversalCell;
import org.universal.model.meta.UniversalDiagram;
import org.universal.model.meta.UniversalModel;


public class AbstractCell extends LinearLayout implements UniversalCell {

    UniversalDiagram diagram;
    public UniversalDiagram getDiagram() { return diagram; }

    UniversalModel model;
    @Override
    public UniversalModel getModel() {
        return model;
    }


    public AbstractCell(Context context) {
        super(context);
    }

    public AbstractCell(UniversalDiagram set_diagram, UniversalModel set_model, int set_iw, int set_ih) {
        super(set_diagram.getContext());

        diagram = set_diagram;
        model = set_model;

        iw = set_iw;
        ih = set_ih;

        setSelected(false);

        setOrientation(LinearLayout.VERTICAL);
        setPadding(4, 2, 4, 4);

        navigator = new ImageView(diagram.getContext());
        navigator.setMinimumWidth(100);
        navigator.setMinimumHeight(100);
        navigator.setMaxWidth(100);
        navigator.setMaxHeight(100);


        image = new ImageView(diagram.getContext());
        image.setMinimumWidth(iw);
        image.setMinimumHeight(ih);
        image.setMaxWidth(iw);
        image.setMaxHeight(ih);

        image.setPadding(2, 2, 2, 2);


        title = new TextView(diagram.getContext());
        title.setPadding(4, 4, 4, 4);
        title.setTextSize(12);


        subject = new TextView(diagram.getContext());
        subject.setPadding(4, 4, 4, 4);
        subject.setTextSize(11);


        image.setContentDescription(model.getId());
        //image.setOnClickListener(diagram.editCell());


        this.setContentDescription(model.getId());
        //this.setOnClickListener(diagram.selectCell());

    }

    TextView title;
    public TextView getTitle() { return title; }

    TextView subject;
    public TextView getSubject() { return subject; }

    public ImageView getImage() { return image; }
    ImageView image;

    ImageView navigator;
    public ImageView getNavigator() { return navigator; }

    @Override
    public void setSpace(int value) {}

    public void setSelected(boolean is_selected) {
        if (is_selected) {
            setBackground(AppCompatResources.getDrawable(diagram.getContext(), R.drawable.um_rbox_focused));
        } else {
            setBackground(AppCompatResources.getDrawable(diagram.getContext(), R.drawable.um_rbox_background));
        }
    }

    int angle;
    public int getAngle() { return angle; }
    public void setAngle(int value) { angle = value; }
    @Override
    public void setTextSize(int title_size, int subject_size) {
        title.setTextSize(title_size);
        subject.setTextSize(subject_size);

        title.setTextColor(Color.BLACK);
    }

    @Override
    public void setTextColor(int title_color, int subject_color) {
        title.setTextColor(title_color);
        subject.setTextColor(subject_color);
    }

    int iw = 64;
    public int iw() { return iw; }

    int image_width = 80;
    @Override
    public void setIw(int value) {
        image_width = value;
    }

    int ih = 64;
    public int ih() { return ih; }


    public void redraw() {

        String symbol = getModel().getSymbol();
        if (symbol.isEmpty()) {
            symbol = getModel().getContent();
        }


        UniversalDiagramUtil.loadSymbolAsset(getContext(), getImage(), symbol);
        //getDiagram().getStore().loadScaledImage(getContext(), getImage(), symbol, 80, 80);


        getTitle().setText(getModel().getTitle());
        getSubject().setText(getModel().getSubject());
    }


    /* --------------------------------windvolt-------------------------------- */



    int w = 80;
    public int w() {

        int rwt = 40;

        if (getTitle().getVisibility() != GONE) {
            rwt = bestTextWidth(title.getText().toString());
            w = Math.max(rwt, w);
        }

        //int iw = image.getDrawable().getIntrinsicWidth();
        //w = Math.max(w, iw);

        int rws = bestTextWidth(subject.getText().toString());
        w = Math.max(rws, w);

        return w;
    }
    public void set_w(int value) { w = value; }


    int h = 80;
    public int h() {

        int rht = 0;

        if (getTitle().getVisibility() != GONE) {
            rht = bestTextHeight(title.getText().toString());
        }

        int rhs = bestTextHeight(subject.getText().toString());


        h = Math.max(h, rht + rhs + image.getHeight());

        return h - 24;
    }
    public void set_h(int value) { h = value; }

    public void set_wh(int w_value, int h_value) {
        set_w(w_value);
        set_h(h_value);
    }


    private int bestTextWidth(String text) {
        int l = text.length();

        if (l > 100) {
            return 200;
        } else if (l > 80) {
            return 150;
        } else if (l > 40) {
            return 100;
        }

        return 80;
    }

    private int bestTextHeight(String text) {

        int l = text.length();

        if (l > 100) {
            return 55;
        } else if (l > 80) {
            return 44;
        } else if (l > 40) {
            return 33;
        }

        return 11;
    }

    /* --------------------------------windvolt-------------------------------- */


    @Override
    public View getView() {
        return this;
    }

    @Override
    public void setLayoutParams(ViewGroup.LayoutParams params) {
        super.setLayoutParams(params);
    }



    int target_state = 0;
    @Override
    public int getTargetState() {
        return target_state;
    }
    @Override
    public void setTargetState(int value) {
        target_state = value;
    }



    /* --------------------------------windvolt-------------------------------- */

    int x = 0;
    public int x() { return x; }
    public void set_x(int value) {
        x = value;
    }

    int y = 0;
    public int y() {
        return y;
    }
    public void set_y(int value) { y = value; }

    public void set_xy(int x_value, int y_value) {
        set_x(x_value);
        set_y(y_value);
    }
}
