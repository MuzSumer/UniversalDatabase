package org.universal.model.data;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import org.universal.model.meta.ResponsiveModel;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

public class DataExchange {

    BackupModel callback;
    Context context;
    public DataExchange(BackupModel callback) {
        this.callback = callback;

        context = callback.getActivity();
    }

    //Zips the entire contents of a directory (e.g. files/cart/) into a single ZIP file.
    public void compressFolder(String folder) {
        try {
            // 1. Pack the "cart" folder (contains index.xml, 101.png, 102.png, etc.)
            File zipFile = packFolder(folder);

            // 2. Open Android share sheet
            sharePackedFolder(zipFile);
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(context, "Export failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }




    // pack the content of the folder to a zip
    public File packFolder(String folderName) throws Exception {
        File sourceDir;

        if (folderName.isEmpty()) sourceDir = context.getFilesDir();
        else sourceDir = new File(context.getFilesDir(), folderName);

        if (!sourceDir.exists() || !sourceDir.isDirectory()) {
            throw new IllegalArgumentException("Source folder does not exist: " + sourceDir.getAbsolutePath());
        }

        // Target output zip file in cache directory
        File cacheDir = new File(context.getCacheDir(), "exports");
        if (!cacheDir.exists()) cacheDir.mkdirs();

        String name = "files";
        if (!folderName.isEmpty()) name = folderName;

        File zipFile = new File(cacheDir, name + "_export.zip");
        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(zipFile))) {
            File[] files = sourceDir.listFiles();
            if (files != null) {
                byte[] buffer = new byte[8192];
                for (File file : files) {
                    if (file.isFile()) {
                        ZipEntry entry = new ZipEntry(file.getName());
                        zos.putNextEntry(entry);

                        try (FileInputStream fis = new FileInputStream(file)) {
                            int length;
                            while ((length = fis.read(buffer)) > 0) {
                                zos.write(buffer, 0, length);
                            }
                        }
                        zos.closeEntry();
                    }
                }
            }
        }
        return zipFile;
    }


    // Shares the generated ZIP file using FileProvider.
    public void sharePackedFolder(File zipFile) {
        Uri fileUri = FileProvider.getUriForFile(
                context,
                context.getPackageName() + ".fileprovider",
                zipFile
        );

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("application/zip");
        shareIntent.putExtra(Intent.EXTRA_STREAM, fileUri);
        shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

        callback.backup(shareIntent);

    }



    // Unpacks an incoming ZIP InputStream/Uri into the destination directory (e.g. files/cart/).
    public boolean unpackZip(Uri zipUri, String targetFolderName) {
        File targetDir;
        if (targetFolderName.isEmpty()) targetDir = context.getFilesDir();
        else targetDir = new File(context.getFilesDir(), targetFolderName);

        if (!targetDir.exists()) {
            targetDir.mkdirs();
        }

        byte[] buffer = new byte[8192];
        try (InputStream inputStream = context.getContentResolver().openInputStream(zipUri);
             ZipInputStream zis = new ZipInputStream(inputStream)) {

            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                String fileName = entry.getName();
                File destFile = new File(targetDir, fileName);

                // Security check to prevent Zip Slip vulnerability
                if (!destFile.getCanonicalPath().startsWith(targetDir.getCanonicalPath())) {
                    //Log.e(TAG, "Zip Slip attempt blocked: " + fileName);
                    continue;
                }

                if (entry.isDirectory()) {
                    destFile.mkdirs();
                } else {
                    File parent = destFile.getParentFile();
                    if (parent != null && !parent.exists()) parent.mkdirs();

                    try (FileOutputStream fos = new FileOutputStream(destFile)) {
                        int len;
                        while ((len = zis.read(buffer)) > 0) {
                            fos.write(buffer, 0, len);
                        }
                    }
                }
                zis.closeEntry();
            }
            return true;

        } catch (Exception e) {
            //Log.e(TAG, "Failed to unpack zip file", e);
            return false;
        }
    }

}
