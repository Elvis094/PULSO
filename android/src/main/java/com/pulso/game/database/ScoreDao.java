package com.pulso.game.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface ScoreDao {

    @Insert
    void insertScore(ScoreEntity score);

    @Query("SELECT * FROM scores ORDER BY score DESC LIMIT 20")
    List<ScoreEntity> getTopScores();

    @Query("SELECT * FROM scores WHERE level = :level ORDER BY score DESC LIMIT 10")
    List<ScoreEntity> getTopScoresByLevel(int level);

    @Query("SELECT MAX(score) FROM scores")
    int getHighScore();
}
