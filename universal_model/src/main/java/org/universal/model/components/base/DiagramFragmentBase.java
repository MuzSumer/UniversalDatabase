package org.universal.model.components.base;

import android.content.res.Resources;
import android.view.ContextMenu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.universal.model.R;
import org.universal.model.data.AndroidXMLConnector;
import org.universal.model.dialog.EditorFolder;
import org.universal.model.dialog.EditorProperties;
import org.universal.model.impl.DiagramExpose;
import org.universal.model.impl.DiagramStore;
import org.universal.model.meta.ResponsiveModel;
import org.universal.model.meta.UniversalDiagram;
import org.universal.model.meta.UniversalModel;
import org.universal.model.meta.UniversalStore;

import java.util.ArrayList;
import java.util.Arrays;

public abstract class DiagramFragmentBase extends Fragment implements ResponsiveModel {

    protected DiagramExpose diagram;

    public UniversalDiagram diagram() {
        return diagram;
    }

    TextView info;

    public void setInfo(View view, String value) {
        if (view == null || value == null) return;
        try {
            info = view.findViewById(R.id.textView);
            if (info != null) {
                info.setText(value);
            }
        } catch (Exception e) {}
    }

    /**
     * Creates and initializes a UniversalDiagram instance.
     *
     * @param root        an existing exposé
     * @param view        content view
     * @param folder      folder or empty
     * @param namespace   "temp.xml"
     * @param set_version "*"
     * @param viewModel   layout resource id, e.g., R.layout.um_view_simple
     * @return initialized UniversalDiagram
     */
    protected UniversalDiagram createDiagram(
            DiagramExpose root, View view,
            String folder, String namespace, String set_version,
            int viewModel) {

        RecyclerView recyclerView = null;
        if (view != null) {
            try {
                recyclerView = view.findViewById(R.id.diagram);
            } catch (Exception e) {}
        }

        if (root == null) {
            diagram = new DiagramExpose(getContext(), recyclerView);
            UniversalStore store = new DiagramStore(diagram,
                    new AndroidXMLConnector(set_version), folder, namespace);
            diagram.from(store);
        } else {
            diagram = root;
            folder = root.getFolder();
            namespace = root.getNamespace();
        }

        if (view != null && recyclerView != null && diagram != null && diagram.getDiagram() != null) {
            try {
                registerActions(view);
                setInfo(view, getString(R.string.diagram_notice1));

                LinearLayoutManager manager = new LinearLayoutManager(getContext());
                diagram.getDiagram().setLayoutManager(manager);
                diagram.getDiagram().setAdapter(
                        diagram.createModelAdapter(DiagramFragmentBase.this, viewModel)
                );
            } catch (Exception e) {}
        }

        return diagram();
    }

    public void submitModel(UniversalModel model) {
        if (diagram() != null && diagram().getStore() != null) {
            diagram().getStore().saveModel(diagram());
            diagram().redraw(false);
        }
    }

    public void submitNewModel(UniversalModel model) {
        if (diagram() != null && diagram().getStore() != null && model != null) {
            diagram().getStore().addModel(model);
            diagram().getStore().saveModel(diagram());
            diagram().redraw(true);
            diagram().selectAndFocusModel(model);
        }
    }

    @Override
    public void customizeModelView(RecyclerView.ViewHolder set_mv, UniversalModel model) {
        if (set_mv == null || model == null) return;
        DiagramExpose.UniversalModelViewHolder mv = (DiagramExpose.UniversalModelViewHolder) set_mv;

        if (mv.getSubject() != null) {
            String subject = (model.getSubject() != null ? model.getSubject() : "") + " " + (model.getContent() != null ? model.getContent() : "");
            mv.getSubject().setText(subject.trim());
        }

        if (mv.getImage() != null) {
            unregisterForContextMenu(mv.getImage());
            if (diagram() != null) {
                UniversalModel focused = diagram().getSelectedModel();
                if (focused != null && model.getId() != null && model.getId().equals(focused.getId())) {
                    registerForContextMenu(mv.getImage());
                }
            }
        }
    }

    protected String body() {
        StringBuilder body = new StringBuilder("<username>\n\n");
        if (diagram() != null && diagram().getStore() != null) {
            for (UniversalModel model : diagram().getStore().getModels()) {
                if (model != null && model.getSubject() != null) {
                    body.append("\n").append(model.getSubject());
                }
            }
        }
        return body.toString();
    }

    @Override
    public void restoreLastState() {}

    @Override
    public void manage() {}

    public void selectModel(UniversalModel model) {}

    public void openModel(UniversalModel model) {}

    public void editModel(UniversalModel model) {
        editModelInternalDialog(model);
    }

    public void performAction(String action) {}

    public void registerActions(View view) {
        if (view == null) return;

        View addBtn = view.findViewById(R.id.record_add);
        if (addBtn != null) {
            addBtn.setOnClickListener(v -> performAction("add"));
        }

        View removeBtn = view.findViewById(R.id.record_remove);
        if (removeBtn != null) {
            removeBtn.setOnClickListener(v -> performAction("remove"));
        }

        View shareBtn = view.findViewById(R.id.record_share);
        if (shareBtn != null) {
            shareBtn.setOnClickListener(v -> performAction("share"));
        }

        View searchBtn = view.findViewById(R.id.record_search);
        if (searchBtn != null) {
            searchBtn.setOnClickListener(v -> performAction("search"));
        }
    }

    public void editModelDialog(UniversalModel model, String[] array_types, String[] array_states) {
        if (model == null || array_types == null || array_states == null) return;
        ArrayList<String> types = new ArrayList<>(Arrays.asList(array_types));
        ArrayList<String> states = new ArrayList<>(Arrays.asList(array_states));

        EditorProperties editor = new EditorProperties(diagram(), DiagramFragmentBase.this, model,
                types, states);
        editor.show(getChildFragmentManager(), "");
    }

    public void editModelInternalDialog(UniversalModel model) {
        if (model == null) return;
        Resources res = getResources();

        String[] array_type = res.getStringArray(org.universal.model.R.array.types);
        ArrayList<String> types = new ArrayList<>(Arrays.asList(array_type));

        String[] array_state = res.getStringArray(org.universal.model.R.array.states);
        ArrayList<String> states = new ArrayList<>(Arrays.asList(array_state));

        EditorProperties editor = new EditorProperties(diagram(), DiagramFragmentBase.this, model,
                types, states);
        editor.show(getChildFragmentManager(), "");
    }

    public void editFolderDialog(UniversalModel model) {
        if (model == null) return;
        EditorFolder add = new EditorFolder(diagram(), DiagramFragmentBase.this, model);
        add.show(getChildFragmentManager(), "");
    }

    private class CellSelect implements View.OnClickListener {
        @Override
        public void onClick(View v) {
            if (v == null || v.getContentDescription() == null || diagram() == null || diagram().getStore() == null) return;
            String id = v.getContentDescription().toString();
            UniversalModel model = diagram().getStore().findModel(id);
            if (model == null) return;

            boolean focused = id.equals(diagram().getSelected());
            if (!focused) {
                diagram().selectAndFocusModel(model);
            }
            selectModel(model);
        }
    }

    private class CellEdit implements View.OnClickListener {
        @Override
        public void onClick(View v) {
            if (v == null || v.getContentDescription() == null || diagram() == null || diagram().getStore() == null) return;
            String id = v.getContentDescription().toString();
            UniversalModel model = diagram().getStore().findModel(id);
            if (model == null) return;

            UniversalModel focused = diagram().getSelectedModel();
            if (focused == null) {
                diagram().selectAndFocusModel(model);
                return;
            }

            boolean isFocused = model.getId() != null && model.getId().equals(focused.getId());
            if (!isFocused) {
                diagram().selectAndFocusModel(model);
                return;
            }

            editModel(model);
        }
    }

    private class CellOpen implements View.OnClickListener {
        @Override
        public void onClick(View v) {
            if (v == null || v.getContentDescription() == null || diagram() == null || diagram().getStore() == null) return;
            String id = v.getContentDescription().toString();
            UniversalModel model = diagram().getStore().findModel(id);
            if (model == null) return;

            UniversalModel focused = diagram().getSelectedModel();
            if (focused == null) {
                diagram().selectAndFocusModel(model);
                return;
            }

            boolean isFocused = model.getId() != null && model.getId().equals(focused.getId());
            if (!isFocused) {
                diagram().selectAndFocusModel(model);
                return;
            }

            openModel(model);
        }
    }

    private final CellSelect selectCell = new CellSelect();
    private final CellEdit editCell = new CellEdit();
    private final CellOpen openCell = new CellOpen();

    public View.OnClickListener selectCell() {
        return selectCell;
    }

    public View.OnClickListener openCell() {
        return openCell;
    }

    public View.OnClickListener editCell() {
        return editCell;
    }

    public int findPosition(String id) {
        int found = -1;
        if (id == null || diagram() == null || diagram().getStore() == null) return found;
        int p = 0;
        for (UniversalModel model : diagram().getStore().getModels()) {
            if (model != null && id.equals(model.getId())) {
                if (found < 0) {
                    found = p;
                }
            }
            p++;
        }
        return found;
    }

    @Override
    public void onCreateContextMenu(@NonNull ContextMenu menu, @NonNull View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        menu.add(0, v.getId(), 0, getString(R.string.diagram_selected_up));
        menu.add(0, v.getId(), 0, getString(R.string.diagram_selected_down));
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        if (diagram() == null || diagram().getStore() == null || diagram().getSelected() == null) return false;
        UniversalModel source = diagram().getStore().findModel(diagram().getSelected());
        if (source == null) {
            if (getContext() != null) {
                Toast.makeText(getContext(), getString(R.string.diagram_select_one), Toast.LENGTH_SHORT).show();
            }
            return false;
        }

        int p0 = findPosition(diagram().getSelected());
        CharSequence title = item.getTitle();
        if (title != null && title.equals(getString(R.string.diagram_selected_up))) {
            int p1 = p0 - 1;
            if (p1 < 0) {
                return false;
            }

            UniversalModel older = diagram().getStore().getModelAt(p1);
            if (older != null) {
                diagram().getStore().swapModel(source, older);
                diagram().setSelected(older.getId());
                diagram().getStore().saveModel(diagram());
                diagram().redraw(true);
                diagram().setFocus(diagram().getSelected(), false);
            }
            return true;
        }

        if (title != null && title.equals(getString(R.string.diagram_selected_down))) {
            int p1 = p0 + 1;
            if (p1 > diagram().getStore().size() - 1) {
                return false;
            }

            UniversalModel younger = diagram().getStore().getModelAt(p1);
            if (younger != null) {
                diagram().getStore().swapModel(source, younger);
                diagram().setSelected(younger.getId());
                diagram().getStore().saveModel(diagram());
                diagram().redraw(true);
                diagram().setFocus(diagram().getSelected(), false);
            }
            return true;
        }

        return super.onContextItemSelected(item);
    }
}
