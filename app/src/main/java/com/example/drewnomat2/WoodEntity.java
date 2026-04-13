package com.example.drewnomat2;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "wood")
public class WoodEntity {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String name; // np. "buk", "jabłoń"

    public String type; // owocowe/liściaste/iglaste

    public int initialWeight; // g

    public Float initialMoisture; // nullable

    public String photoPath;

    public long createdAt;

    public boolean inSawdustBag;

    public int measurementFrequencyDays; // np. co ile dni

    public boolean isDry; // oznaczenie suchego drewna

    public Long sawdustStartDate; // kiedy wrzucone do worka
}
