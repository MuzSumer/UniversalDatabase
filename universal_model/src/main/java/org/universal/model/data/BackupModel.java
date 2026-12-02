package org.universal.model.data;

import android.app.Activity;
import android.content.Intent;

public interface BackupModel {

    Activity getActivity();

    void restore(String folder);
    void backup(Intent intent);
}
