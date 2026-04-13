package com.example.drewnomat2;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import java.util.List;

public class ReminderWorker extends Worker {

    public ReminderWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {

        AppDatabase db = AppDatabase.getDatabase(getApplicationContext());
        WoodDao dao = db.woodDao();

        List<WoodWithDetails> all = dao.getAllWoodNow();

        for (WoodWithDetails w : all) {

            // przypomnienie o pomiarze
            if (!w.measurements.isEmpty()) {
                MeasurementEntity last = w.measurements.get(w.measurements.size() - 1);

                long diffDays = (System.currentTimeMillis() - last.date) / (1000 * 60 * 60 * 24);

                NotificationHelper.send(getApplicationContext(),
                        "Pomiar drewna",
                        "Wykonaj pomiar: " + w.wood.name);

                if (diffDays >= w.wood.measurementFrequencyDays) {
                    NotificationHelper.send(getApplicationContext(),
                            "Pomiar drewna",
                            "Wykonaj pomiar: " + w.wood.name);
                }
            }

            // wykrywanie suchego
            if (!w.wood.isDry && DrynessChecker.isDry(w.measurements)) {
                dao.updateDryStatus(w.wood.id, true);

                NotificationHelper.send(getApplicationContext(),
                        "Drewno suche",
                        w.wood.name + " jest już suche!");
            }

            // trociny
            if (w.wood.inSawdustBag && w.wood.sawdustStartDate != null) {
                long days = (System.currentTimeMillis() - w.wood.sawdustStartDate) / (1000 * 60 * 60 * 24);

                if (days >= 7 && days < 14) {
                    NotificationHelper.send(getApplicationContext(),
                            "Trociny",
                            "Wymień trociny: " + w.wood.name);
                }

                if (days >= 14) {
                    NotificationHelper.send(getApplicationContext(),
                            "Trociny",
                            "Usuń trociny: " + w.wood.name);
                }
            }
        }

        return Result.success();
    }
}
