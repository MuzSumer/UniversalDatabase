package universal.database.diagram.network;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Point;
import android.widget.AbsoluteLayout;

import universal.model.meta.Cell;
import universal.model.meta.Diagram;
import universal.model.meta.UniversalModel;

public class NetworkLayout extends AbsoluteLayout {

    final int REL_DISTANCE = 360;
    Paint paint = new Paint();


    public NetworkLayout(Context context) {
        super(context);
    }

    Diagram diagram;
    public void setDiagram(Diagram set_diagram, int width, int height) {
        diagram = set_diagram;

        /*
        LayoutParams params = new LayoutParams(width, height);

        params.width = width;
        params.height = height;

        params.leftMargin = width;
        params.topMargin = height;
        setLayoutParams(params);
         */

        mid_x = width/2;
        mid_y = height/2 - 240;

        relay_x = mid_x/2;
        relay_y = 0;
    }



    protected void dispatchDraw(Canvas canvas) {

        UniversalModel model = diagram.getRootModel();
        if (model != null) {
            Cell root = findCell(model);
            if (root != null) {
                pinCell(root, 0, 0);

                dispatchSources(canvas, root);
                dispatchTargets(canvas, root);
            }
        }


        super.dispatchDraw(canvas);
    }

    private Cell findCell(UniversalModel model) {
        Cell found = null;

        for (int i=0; i<getChildCount(); i++) {
            Cell cell = (AbstractCell) getChildAt(i);

            if (cell.getModel().getId().equals(model.getId())) {
                if (found == null) { found = cell; }
                else { found = cell; }
            }
        }
        return found;
    }


    private void dispatchTargets(Canvas canvas, Cell source) {

        int angle = 0;
        int stepangle = 48;

        boolean first = false;

        String[] targets = source.getModel().getTargets().split(",");

        for (String target_id : targets) {
            if (!target_id.isEmpty()) {
                UniversalModel model = diagram.getStore().findModel(target_id);

                Cell target = findCell(model);
                if (target != null) {

                    if (first) {
                        relateCell(source, target, REL_DISTANCE, -angle);
                        first = false;
                    } else {
                        relateCell(source, target, REL_DISTANCE, angle);

                        angle += stepangle;
                        first = true;
                    }
                    dispatchTargets(canvas, target);

                    connectCell(source, target, canvas);
                }//view
            }//target
        }

    }//dispatchTargets
    private void dispatchSources(Canvas canvas, Cell target) {
        UniversalModel source = diagram.getStore().findSource(target.getModel().getId());
        if (source == null) {
            return;
        }

        Cell cell = diagram.findCell(source);
        if (cell == null) {
            return;
        }

        relateCell(target, cell, -REL_DISTANCE, 0);
    }//dispatchSources

    /* --------------------------------windvolt-------------------------------- */

    int mid_x, relay_x;
    public int mid_x() { return mid_x - relay_x; }

    int mid_y, relay_y;
    public int mid_y() { return mid_y - relay_y; }

    /* --------------------------------windvolt-------------------------------- */

    private void pinCell(Cell cell, int x, int y) {
        cell.set_xy(x, y);

        int cw = cell.w();
        int ch = cell.h();
        AbsoluteLayout.LayoutParams params = new LayoutParams(cw, ch, x, y);


        params.x = mid_x() + x - cw;
        params.y = mid_y() + y - ch;

        params.width = 2 * cw;
        params.height = 2 * ch;

        cell.setLayoutParams(params);
    }

    private void relateCell(Cell source, Cell target, int distance, int angle) {
        int x0 = source.x();
        int y0 = source.y();

        int x1 = (int) (x0 + distance*Math.cos(Math.toRadians(angle)));
        int y1 = (int) (y0 + distance*Math.sin(Math.toRadians(angle)));

        pinCell(target, x1, y1);
    }

    /* --------------------------------windvolt-------------------------------- */

    private void connectCell(Cell source, Cell target, Canvas canvas) {
        int x0 = mid_x() + source.x();
        int y0 = mid_y() + source.y();

        int x1 = mid_x() + target.x();
        int y1 = mid_y() + target.y();


        Point p0 = getBendPoint(x0, y0, source.w(), source.h(), x1, y1);
        Point p1 = getBendPoint(x1, y1, target.w(), target.h(), x0, y0);

        paint.setColor(Color.BLACK);
        paint.setStrokeWidth(4);

        canvas.drawLine(p0.x, p0.y, p1.x, p1.y, paint);
        fillArrow(paint, canvas, p0.x, p0.y, p1.x, p1.y);
    }

    private Point getBendPoint(int x0, int y0, int w0, int h0, int x1, int y1) {
        int dx = x1 - x0;
        int dy = y1 - y0;

        int w = Math.abs(dx);
        int h = Math.abs(dy);


        int dw;
        int dh;

        if (h == 0) {
            dw = w0;
            dh = 0;
            if (dx < 0) { dw = -dw; }
        } else {
            dh = h0;
            dw = h0 * w/h;

            // check if the result is valid
            if (dw > w0) {
                dw = w0;
                dh = w0 * h/w;
            }

            if (dx < 0) dw = -dw;
            if (dy < 0) dh = -dh;
        }

        return new Point(x0 + dw, y0 + dh);
    }

    private void fillArrow(Paint paint, Canvas canvas, float x0, float y0, float x1, float y1) {
        paint.setStyle(Paint.Style.STROKE);

        int arrowHeadLenght = 10;
        int arrowHeadAngle = 45;

        float[] linePts = new float[] {x1 - arrowHeadLenght, y1, x1, y1};
        float[] linePts2 = new float[] {x1, y1, x1, y1 + arrowHeadLenght};
        Matrix rotateMat = new Matrix();


        //set the angle
        double angle = Math.atan2(y1 - y0, x1 - x0) * 180 / Math.PI + arrowHeadAngle;

        //rotate the matrix around the center
        rotateMat.setRotate((float) angle, x1, y1);
        rotateMat.mapPoints(linePts);
        rotateMat.mapPoints(linePts2);

        canvas.drawLine(linePts [0], linePts [1], linePts [2], linePts [3], paint);
        canvas.drawLine(linePts2 [0], linePts2 [1], linePts2 [2], linePts2 [3], paint);
    }

}
