package com.example.myapplication;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;
import java.io.FileOutputStream;
import java.io.IOException;

public class BackupWorker extends Worker {
    public BackupWorker(@NonNull Context c, @NonNull WorkerParameters p) {
        super(c, p);
    }

    @NonNull @Override
    public Result doWork() {
        String notes = getApplicationContext()
                .getSharedPreferences("notes_prefs", Context.MODE_PRIVATE)
                .getString("notes", "");
        try (FileOutputStream out = getApplicationContext()
                .openFileOutput("backup.txt", Context.MODE_PRIVATE)) {
            out.write(notes.getBytes());
            return Result.success();
        } catch (IOException e) {
            return Result.retry();
        }
    }
}