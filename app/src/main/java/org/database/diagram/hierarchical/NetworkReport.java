package org.database.diagram.hierarchical;

import android.os.Bundle;

import org.universal.model.components.Report;
import org.universal.model.meta.UniversalModel;


public class NetworkReport extends Report {




    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }




    /* --------------------------------ExpoDrive-------------------------------- */


    private void findChildren(UniversalModel model, String html) {
        String target = model.getTargets();
        String[] list = target.split(",");

        for (String id : list) {
            if (!id.isEmpty()) {
                UniversalModel t = diagram().getStore().findModel(id);
                if (t != null) {
                    html = append(html, ltrModel(t));

                    findChildren(t, html);
                }
            }
        }
    }
    public String collectModels(String html) {

        html = super.collectModels(html);

        int size = diagram().getStore().size();

        if (size > 0) {
            UniversalModel root = diagram().getStore().getModelAt(0);

            if (root != null) {
                html = append(html, ltrModel(root));
                findChildren(root, html);
            }
        }



        return html;
    }
}
