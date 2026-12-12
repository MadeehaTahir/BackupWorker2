package com.example.myapplication;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import com.example.myapplication.R;

import java.util.concurrent.TimeUnit;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        EditText notes = findViewById(R.id.notes);
        TextView status = findViewById(R.id.status);
        WorkManager wm = WorkManager.getInstance(this);
        notes.setText(getSharedPreferences("notes_prefs", MODE_PRIVATE)
                .getString("notes", ""));

        // Task 4 + 6: button se daily work enqueue
        findViewById(R.id.backup).setOnClickListener(v -> {
            getSharedPreferences("notes_prefs", MODE_PRIVATE).edit()
                    .putString("notes", notes.getText().toString()).apply();

            PeriodicWorkRequest request = new PeriodicWorkRequest.Builder(
                    com.example.notesbackup.BackupWorker.class, 1, TimeUnit.DAYS).build();

            wm.enqueueUniquePeriodicWork("backup",
                    ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE, request);
        });

        // Task 5: state TextView mein
        wm.getWorkInfosForUniqueWorkLiveData("backup").observe(this, list -> {
            if (list != null && !list.isEmpty()) {
                status.setText("State: " + list.get(0).getState().name());
            }
        });
    }
}