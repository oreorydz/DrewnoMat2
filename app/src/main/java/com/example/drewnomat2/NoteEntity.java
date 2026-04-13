package com.example.drewnomat2;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "note",
        foreignKeys = @ForeignKey(
                entity = WoodEntity.class,
                parentColumns = "id",
                childColumns = "woodId",
                onDelete = ForeignKey.CASCADE
        ),
        indices = {@Index("woodId")}
)
public class NoteEntity {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public int woodId;

    public String content;

    public long date;
}
