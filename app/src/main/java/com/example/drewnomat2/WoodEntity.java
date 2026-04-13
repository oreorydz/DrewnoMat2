package com.example.drewnomat2;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "wood")
public class WoodEntity {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String name;

    public String type;

    public int initialWeight;

    public Float initialMoisture;

//    public String photoPath;

    public long createdAt;

    public boolean inSawdustBag;

    public int measurementFrequencyDays;

    public boolean isDry;

    public Long sawdustStartDate;
}
