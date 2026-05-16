package com.pulso.game.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "scores")
public class ScoreEntity {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public int level;
    public int score;
    public int pulsos;        // cuántos pulsos usaste
    public int rebotes;       // cuántos rebotes hizo la chispa
    public long timestamp;
    public String fecha;

    public ScoreEntity(int level, int score, int pulsos, int rebotes, long timestamp, String fecha) {
        this.level = level;
        this.score = score;
        this.pulsos = pulsos;
        this.rebotes = rebotes;
        this.timestamp = timestamp;
        this.fecha = fecha;
    }

    // Getters
    public int getId()       { return id; }
    public int getLevel()    { return level; }
    public int getScore()    { return score; }
    public int getPulsos()   { return pulsos; }
    public int getRebotes()  { return rebotes; }
    public long getTimestamp(){ return timestamp; }
    public String getFecha() { return fecha; }
}
