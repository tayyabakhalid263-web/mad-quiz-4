package com.example.backupapp;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.work.Constraints;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkInfo;
import androidx.work.WorkManager;

import java.util.List;
import java.util.concurrent.TimeUnit;

public class MainActivity extends AppCompatActivity {

    public static final String PREFS = "notes_prefs";
    public static final String KEY_NOTES = "notes";
    private static final String DAILY_NAME = "daily_backup";

    private EditText etNotes;
    private TextView tvState;
    private WorkManager workManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etNotes = findViewById(R.id.etNotes);
        Button btnBackup = findViewById(R.id.btnBackup);
        Button btnDaily = findViewById(R.id.btnDaily);
        tvState = findViewById(R.id.tvState);

        workManager = WorkManager.getInstance(this);

        // purane notes wapis dikhao
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        etNotes.setText(prefs.getString(KEY_NOTES, ""));

        // Task 4: button se enqueue
        btnBackup.setOnClickListener(v -> {
            saveNotes();

            OneTimeWorkRequest request = new OneTimeWorkRequest.Builder(BackupWorker.class).build();
            workManager.enqueue(request);

            // Task 5: WorkInfo observe karo
            workManager.getWorkInfoByIdLiveData(request.getId()).observe(this, info -> {
                if (info != null) {
                    tvState.setText("Status: " + info.getState().name());
                }
            });
        });

        // Task 6: daily periodic request
        btnDaily.setOnClickListener(v -> {
            saveNotes();

            // Bonus: sirf charging ke waqt chale
            Constraints constraints = new Constraints.Builder()
                    .setRequiresCharging(true)
                    .build();

            PeriodicWorkRequest daily = new PeriodicWorkRequest.Builder(
                    BackupWorker.class, 1, TimeUnit.DAYS)
                    .setConstraints(constraints)
                    .build();

            workManager.enqueueUniquePeriodicWork(
                    DAILY_NAME, ExistingPeriodicWorkPolicy.UPDATE, daily);

            workManager.getWorkInfosForUniqueWorkLiveData(DAILY_NAME).observe(this, list -> {
                showFirstState(list);
            });
        });
    }

    private void saveNotes() {
        String text = etNotes.getText().toString();
        getSharedPreferences(PREFS, MODE_PRIVATE)
                .edit()
                .putString(KEY_NOTES, text)
                .apply();
    }

    private void showFirstState(List<WorkInfo> list) {
        if (list != null && !list.isEmpty()) {
            tvState.setText("Daily backup: " + list.get(0).getState().name());
        }
    }
}
