package com.example.madlab.db;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "notes")
public class NoteEntity {
    @PrimaryKey(autoGenerate = true)
    public int id;
    
    public String type; // Enums are stored as strings
    public String content;
    public int x;
    public int y;
    public float rotation;
    
    public NoteEntity() {}

    public NoteEntity(String type, String content, int x, int y, float rotation) {
        this.type = type;
        this.content = content;
        this.x = x;
        this.y = y;
        this.rotation = rotation;
    }
}
