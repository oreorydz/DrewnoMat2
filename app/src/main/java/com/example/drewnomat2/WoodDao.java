package com.example.drewnomat2;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;

import java.util.List;

@Dao
public interface WoodDao {

    @Insert
    long insertWood(WoodEntity wood);

    @Insert
    void insertMeasurement(MeasurementEntity measurement);

    @Insert
    void insertNote(NoteEntity note);

    @Query("SELECT * FROM wood ORDER BY isDry DESC, createdAt DESC")
    LiveData<List<WoodEntity>> getAllWood();

    @Transaction
    @Query("SELECT * FROM wood")
    List<WoodWithDetails> getAllWoodNow();

    @Transaction
    @Query("SELECT * FROM wood WHERE id = :woodId")
    LiveData<WoodWithDetails> getWoodDetails(int woodId);

    @Query("UPDATE wood SET isDry = :isDry WHERE id = :woodId")
    void updateDryStatus(int woodId, boolean isDry);

    @Query("UPDATE wood SET measurementFrequencyDays = :freq WHERE id = :woodId")
    void updateFrequency(int woodId, int freq);
}
