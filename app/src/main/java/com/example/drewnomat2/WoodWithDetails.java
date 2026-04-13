package com.example.drewnomat2;

import androidx.room.Embedded;
import androidx.room.Relation;

import java.util.List;

public class WoodWithDetails {

    @Embedded
    public WoodEntity wood;

    @Relation(
            parentColumn = "id",
            entityColumn = "woodId"
    )
    public List<MeasurementEntity> measurements;

    @Relation(
            parentColumn = "id",
            entityColumn = "woodId"
    )
    public List<NoteEntity> notes;
}
