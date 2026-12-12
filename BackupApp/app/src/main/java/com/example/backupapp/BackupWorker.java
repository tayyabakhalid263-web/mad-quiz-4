package com.example.backupapp;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.work.Data;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class BackupWorker extends Worker {

    public BackupWorker(@NonNull Context c, @NonNull WorkerParameters p) {
        super(c, p);
    }

    @NonNull
    @Override
    public Result doWork() {
        // 1. notes read karo
        SharedPreferences prefs = getApplicationContext()
                .getSharedPreferences(MainActivity.PREFS, Context.MODE_PRIVATE);
        String notes = prefs.getString(MainActivity.KEY_NOTES, "");

        // 2. backup.txt me likho
        try {
            File file = new File(getApplicationContext().getFilesDir(), "backup.txt");
            FileOutputStream out = new FileOutputStream(file);
            out.write(notes.getBytes());
            out.close();

            Data output = new Data.Builder()
                    .putString("path", file.getAbsolutePath())
                    .build();

            // 3. sab theek to success
            return Result.success(output);
        } catch (IOException e) {
            e.printStackTrace();
            // likhne me masla aya to dobara try karo
            return Result.retry();
        }
    }
}
