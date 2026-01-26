package universal.database.diagram;

import android.os.Bundle;

import universal.model.components.UMReport;
import universal.model.meta.UMUniversalModel;


public class NetworkReport extends UMReport {




    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }




    /* --------------------------------ExpoDrive-------------------------------- */


    private void findChildren(UMUniversalModel model, String html) {
        String target = model.getTargets();
        String[] list = target.split(",");

        for (String id : list) {
            if (!id.isEmpty()) {
                UMUniversalModel t = expo().getStore().findModel(id);
                if (t != null) {
                    html = append(html, ltrModel(t));

                    findChildren(t, html);
                }
            }
        }
    }
    public String collectModels(String html) {

        html = super.collectModels(html);

        int size = expo().getStore().size();

        if (size > 0) {
            UMUniversalModel root = expo().getStore().getModelAt(0);

            if (root != null) {
                html = append(html, ltrModel(root));
                findChildren(root, html);
            }
        }



        return html;
    }
}
