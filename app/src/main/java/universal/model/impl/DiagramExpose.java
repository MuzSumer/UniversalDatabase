package universal.model.impl;

import static android.content.Context.NOTIFICATION_SERVICE;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Notification;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;

import universal.database.R;
import universal.database.Welcome;
import universal.database.diagram.ResponsiveModel;
import universal.database.diagram.UniversalModelViewActivity;
import universal.database.report.ReportBrowser;
import universal.model.DiagramUtil;
import universal.model.meta.Cell;
import universal.model.meta.Diagram;
import universal.model.meta.Store;
import universal.model.meta.UniversalModel;

/**
 * DiagramExpose implments code for model management and os view controller
 */
public class DiagramExpose implements Diagram {

    Context context;
    RecyclerView diagram;
    NestedScrollView scroll;

    String folder = "";
    String namespace = "";

    Store store = null;

    /**
     * DiagramExpose handles the model collection and the os view controller
     */
    public DiagramExpose(Context set_context, RecyclerView set_diagram, NestedScrollView set_scroll) {
        context = set_context;
        diagram = set_diagram;
        scroll = set_scroll;
    }



    public Context getContext() { return context; }
    public RecyclerView getDiagram() { return diagram; }

    @Override
    public int getWidth() {
        return diagram.getWidth();
    }

    @Override
    public int getHeight() {
        return diagram.getHeight();
    }




    public String getFolder() { return folder; }
    public void setFolder(String value) { folder = value; }



    public String getNamespace() { return namespace; }

    public Store getStore() { return store; }


    /**
     * register the store and load the model
     */
    public boolean createStore(Store set_store, String set_namespace, String set_folder) {

        store = set_store;
        namespace = set_namespace;
        setFolder(set_folder);

        store.loadLocalModel(this, getFolder());

        return true;
    }


    String selected = "";
    public String getSelected() { return selected; }
    public void setSelected(String value) { selected = value; }


    public void setFocus(String id, boolean expand) {
        setSelected(id);
        redraw(false);

        //Toast.makeText(getContext(), selected, Toast.LENGTH_SHORT).show();
    }


    public void redraw(boolean full_redraw) {

        if(diagram == null) return;
        if (diagram.getAdapter() == null) return;

        diagram.getAdapter().notifyDataSetChanged();

        if (full_redraw) {
            scrollToEnd();
        }
    }


    public void removeTree(UniversalModel model) {
        removeChildren(model);

        UniversalModel source = getStore().findSource(model.getId());
        if (source != null) {
            String targets = source.getTargets();

            targets = DiagramUtil.removeReference(targets, model.getId());

            source.setTargets(targets);
        }

        getStore().removeModel(model.getId());
    }

    private void removeChildren(UniversalModel model) {

        String targets = model.getTargets();

        String[] list = targets.split(",");

        for (String target_id : list) {
            if (!target_id.isEmpty()) {

                UniversalModel target = getStore().findModel(target_id);
                if (target != null) removeChildren(target);

                getStore().removeModel(target_id);
            }//empty
        }//list
    }

    public UniversalModel getRootModel() {
        UniversalModel model = getStore().findModel(getStore().getRootId());
        return model;
    }
    public UniversalModel getSelectedModel() {
        if (getStore() == null) return null;
        return getStore().findModel(getSelected());
    }



    public Cell findCell(UniversalModel model) { return null; }
    public Cell addCell(UniversalModel model) {
        return null;
    }
    public void removeCell(UniversalModel model) {

    }


    public void openCell(Activity activity, String id) {
        UniversalModel model = getStore().findModel(id);
        if (model == null) return;

        String content = model.getContent();
        if (content.isEmpty()) {
            Intent intent = new Intent(activity, UniversalModelViewActivity.class);
            intent.putExtra("title", model.getSubject());
            intent.putExtra("namespace", getNamespace());
            intent.putExtra("folder", getFolder());
            intent.putExtra("id", id);

            activity.startActivity(intent);

            return;
        }

        // open url
        if (DiagramUtil.isRemote(content)) {
            Toast.makeText(activity, R.string.action_load, Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(activity, ReportBrowser.class);
            intent.putExtra("title", model.getSubject());
            intent.putExtra("content", model.getContent());

            activity.startActivity(intent);

            return;
        }

        // search content
        {

            Toast.makeText(activity, R.string.action_load, Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(activity, ReportBrowser.class);
            intent.putExtra("title", model.getSubject());
            intent.putExtra("content", "https://duckduckgo.com/search?q=" + model.getSubject() + "&rpl=1&ia=web");

            activity.startActivity(intent);
        }//search
    }


    public void scrollToEnd() {
        scroll.post(() -> scroll.smoothScrollTo(0, diagram.getMeasuredHeight()));
    }
    public void scrollToTop() {
        scroll.smoothScrollTo(0, 0);
    }



    public void scrollBy(int x, int y) {
        scroll.smoothScrollBy(x, y);
    }


    public void scrollToView(View view) {
        int max = getDiagram().getMeasuredHeight();
        int is = view.getTop();

        // TODO collect experience
        if (max - is > is) return;
        scroll.post(() -> scroll.scrollTo(0, is));
    }


    public void writeModelToView(RecyclerView.ViewHolder set_mv, UniversalModel model, int position) {
        UniversalModelViewHolder mv = (UniversalModelViewHolder) set_mv;

        mv.itemView.setContentDescription(model.getId());

        ConstraintLayout layout = mv.getLayout();
        layout.setContentDescription(model.getId());

        boolean even = position % 2 == 0;



        // hovering
        /*
            mv.getLayout().setOnFocusChangeListener(new View.OnFocusChangeListener() {
                @Override
                public void onFocusChange(View v, boolean hasFocus) {
                    String id1 = v.getContentDescription().toString();

                    message(id);
                }
            });

            mv.getLayout().setOnHoverListener((view1, event) -> {

                String id1 = view1.getContentDescription().toString();


                switch (event.getAction()) {
                    case MotionEvent.ACTION_HOVER_ENTER:
                        message("enter " + id1);
                        break;
                    case MotionEvent.ACTION_HOVER_MOVE:
                        message("move " + id1);
                        break;
                    case MotionEvent.ACTION_HOVER_EXIT:
                        message("exit " + id1);
                        break;
                }
                return false;
            });
             */


        // even/odd


        {
            if (model.getId().equals(getSelected())) {
                mv.itemView.setBackground(AppCompatResources.getDrawable(getContext(), R.drawable.app_rbox_selected));

                //registerForContextMenu(mv.getImage());
            } else {

                if (even) mv.itemView.setBackground(
                        AppCompatResources.getDrawable(getContext(), R.drawable.app_rbox_background));

                else mv.itemView.setBackground(
                        AppCompatResources.getDrawable(getContext(), R.drawable.app_rbox_background_odd));
                //unregisterForContextMenu(mv.getImage());
            }
        }// selection

        {
            if (model.getId().equals(getSelected())) {
                layout.post(() -> {
                    int l = layout.getMeasuredWidth()*3/5;
                    // select
                    Drawable green = AppCompatResources.getDrawable(getContext(), R.drawable.item_dot_green);
                    int t = 23;
                    DiagramUtil.setDBounds(green, 16, l, t);

                    // edit
                    Drawable blue = AppCompatResources.getDrawable(getContext(), R.drawable.item_dot_blue);
                    t = 77;
                    //int il = mv.getImage().getRight() + 16;
                    DiagramUtil.setDBounds(blue, 16, l, t);

                    // location
                    Drawable red = AppCompatResources.getDrawable(getContext(), R.drawable.item_dot_red);
                    t = layout.getMeasuredHeight() - 23;
                    DiagramUtil.setDBounds(red, 16, l, t);


                    // image
                    //Drawable white = AppCompatResources.getDrawable(getContext(), R.drawable.item_dot_white);
                    //l = mv.getImage().getMeasuredWidth()/2;
                    //t = mv.itemView.getMeasuredHeight()/2;
                    //DiagramUtil.setDBounds(white, 32, l, t);



                    layout.getOverlay().clear();
                    layout.getOverlay().add(green);
                    layout.getOverlay().add(blue);
                    layout.getOverlay().add(red);
                    //layout.getOverlay().add(white);
                });
            } else {
                layout.post(() -> {
                    int l = layout.getMeasuredWidth()*3/5;

                    Drawable yellow = AppCompatResources.getDrawable(getContext(), R.drawable.item_dot_yellow);
                    int t = 23;
                    DiagramUtil.setDBounds(yellow, 16, t, l);


                    layout.getOverlay().clear();
                    layout.getOverlay().add(yellow);
                });
            }
        }// overlay




        {

            mv.getDate().setText(model.getDate() + " \uD83D\uDCB1");
            mv.getDate().setContentDescription(model.getId());



            try {
                mv.getType().setText(model.getType());
                mv.getState().setText(model.getState());
            } catch (Exception e) {
                //mv.getType().setText(model.getType());
                //mv.getState().setText(model.getState());
            }


            mv.getType().setContentDescription(model.getId());
            mv.getState().setContentDescription(model.getId());

            //mv.getType().setOnClickListener(editCell());
            //mv.getState().setOnClickListener(editCell());

        }// date, type, state


        {
            mv.getTitle().setContentDescription(model.getId());
            mv.getTitle().setText(model.getTitle());

            mv.getSubject().setContentDescription(model.getId());
            mv.getSubject().setText(model.getSubject());

        }// title, subject


        {
            mv.getContent().setText(model.getContent());
            mv.getSpecs().setText(model.getSpecs());
            mv.getTags().setText(model.getTags());
        }// content, specs, tags


        {
            mv.getOpenLocation().setContentDescription(model.getId());
            mv.getLocation().setContentDescription(model.getId());

            mv.getLocation().setText(model.getLocation());
        }// location


        {
            mv.getImage().setContentDescription(model.getId());
            //expo().setImage(mv.getImage(), model.getSymbol(), getResources().getInteger(R.integer.cell_size_small));

        }// image


    }


    public RecyclerView.Adapter createModelAdapter(ResponsiveModel parent, int layout) {
        return new UniversalModelAdapter(parent, layout);
    }
    public RecyclerView.ViewHolder createModelView(View itemView) {
        return new UniversalModelViewHolder(itemView);
    }





    public class UniversalModelAdapter extends RecyclerView.Adapter {

        ResponsiveModel parent;
        int layout;

        public UniversalModelAdapter(ResponsiveModel set_parent, int set_layout) {
            parent = set_parent;
            layout = set_layout;
        }


        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return createModelView(
                    LayoutInflater.from(getContext()).inflate(layout, parent, false)
            );
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
            UniversalModel model = getStore().getModelAt(position);

            writeModelToView(holder, model, position);
            if (parent != null) parent.customizeModelView(holder, model);
        }

        @Override
        public int getItemCount() {
            return getStore().size();
        }
    }


    public static class UniversalModelViewHolder extends RecyclerView.ViewHolder {

        ConstraintLayout layout;
        public ConstraintLayout getLayout() { return layout; }

        TextView date, type, state;
        public TextView getDate() { return date; }
        public TextView getType() { return type; }
        public TextView getState() { return state; }

        public TextView title, subject;
        public TextView getTitle() { return title; }
        public TextView getSubject() { return subject; }


        TextView content, specs, tags;
        public TextView getContent() { return content; }
        public TextView getSpecs() { return specs; }
        public TextView getTags() { return tags; }


        TextView location;
        public TextView getLocation() { return location; }


        ImageView image;
        public ImageView getImage() { return image; }


        ImageView openLocation;
        public ImageView getOpenLocation() { return openLocation; }

        ImageView section;
        public ImageView getSection() { return section; }


        TextView spacer;
        public TextView getSpacer() { return spacer; }

        public UniversalModelViewHolder(@NonNull View itemView) {
            super(itemView);

            layout = itemView.findViewById(R.id.layout);
            image = itemView.findViewById(R.id.item_image);


            date = itemView.findViewById(R.id.item_date);
            type = itemView.findViewById(R.id.item_type);
            state = itemView.findViewById(R.id.item_state);

            title = itemView.findViewById(R.id.item_title);//quickedit_title
            subject = itemView.findViewById(R.id.item_subject);

            content = itemView.findViewById(R.id.item_content);
            specs = itemView.findViewById(R.id.item_specs);
            tags = itemView.findViewById(R.id.item_tags);

            location = itemView.findViewById(R.id.item_location);
            openLocation = itemView.findViewById(R.id.open_location);

            try {
                section = itemView.findViewById(R.id.section);
                spacer = itemView.findViewById(R.id.spacer);

            } catch (Exception e) {}
        }
    }








    private void scrollToView(UniversalModel model) {
        for (int p=0; p<getDiagram().getChildCount(); p++) {

            View view = getDiagram().getChildAt(p);
            String id = view.getContentDescription().toString();

            if (id.equals(model.getId())) {
                scrollToView(view);
            }
        }
    }

    public void selectAndFocusModel(UniversalModel model) {

        Welcome.speak(model.getSubject());

        setFocus(model.getId(), false);
        redraw(false);

        scrollToView(model);
    }






    @SuppressLint("NotificationPermission")
    public void displayBusy(boolean value) {
        NotificationManager manager = (NotificationManager) getContext().getSystemService(NOTIFICATION_SERVICE);

        if (value) {
            Notification notify = new Notification.Builder(getContext())
                    .setContentTitle(context.getString(R.string.app_name))
                    .setContentText("busy")
                    .setSmallIcon(R.drawable.app_progress_notification)
                    .build();


            notify.flags |= Notification.FLAG_AUTO_CANCEL;
            manager.notify(0, notify);
        } else {
            manager.cancel(0);
        }
    }



    public void setImage(ImageView image, String image_path, int size) {

        if (image_path.isEmpty()) {
            image.setImageDrawable(AppCompatResources.getDrawable(getContext(), R.drawable.ic_app_icon));
            return;
        }

        File home = new File(image.getContext().getFilesDir(), getFolder());
        File symbol = new File(home, image_path);

        int iw, ih;

        if (symbol.exists()) {
            try {
                BitmapDrawable drawable = new BitmapDrawable(symbol.getAbsolutePath());

                int w = drawable.getIntrinsicWidth();
                int h = drawable.getIntrinsicHeight();

                if (w > h) { // landscape
                    ih = size;
                    iw = size * h/w;
                } else {
                    ih = size;
                    iw = size * w/h;
                }

                Bitmap scaled = Bitmap.createScaledBitmap(drawable.getBitmap(), iw, ih, false);

                image.setMinimumWidth(iw);
                image.setMaxWidth(iw);
                image.setMinimumHeight(ih);
                image.setMaxHeight(ih);

                image.setImageBitmap(scaled);

                //getImage().setImageURI();
            } catch (Exception e) {
                // expected
            }
        }
    }



    public void beep() {
        ToneGenerator beep = new ToneGenerator(AudioManager.FLAG_PLAY_SOUND, 80);
        beep.startTone(ToneGenerator.TONE_CDMA_KEYPAD_VOLUME_KEY_LITE, 400);
    }


    public void protocol(String value) {}


    @SuppressLint("NotificationPermission")
    public void notify(boolean value, String title, String subject) {
        NotificationManager manager = (NotificationManager) getContext().getSystemService(NOTIFICATION_SERVICE);

        if (value) {
            Notification notify = new Notification.Builder(getContext())
                    .setContentTitle(title)
                    .setContentText(subject)
                    .setSmallIcon(R.drawable.app_progress_notification)
                    .build();


            notify.flags |= Notification.FLAG_AUTO_CANCEL;
            manager.notify(0, notify);
        } else {
            manager.cancel(0);
        }
    }

}
