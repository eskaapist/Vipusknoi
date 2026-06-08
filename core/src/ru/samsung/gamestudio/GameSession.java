package ru.samsung.gamestudio;
import com.badlogic.gdx.utils.TimeUtils;


import java.util.ArrayList;


public class GameSession {

    public GameState state;
    long nextSpawnTime;
    public long sessionStartTime;
    long pauseStartTime;
    private int score;
    public int destructedNumber;

    public GameSession() {
    }

    public void startGame() {
        state = GameState.PLAYING;
        score = 0;
        destructedNumber = 0;
        sessionStartTime = TimeUtils.millis();
        nextSpawnTime = sessionStartTime + (long) (GameSettings.STARTING_APPEARANCE_COOL_DOWN
                * getPeriodCoolDown());
    }

    public void pauseGame() {
        state = GameState.PAUSED;
        pauseStartTime = TimeUtils.millis();
    }

    public void resumeGame() {
        state = GameState.PLAYING;
        sessionStartTime += TimeUtils.millis() - pauseStartTime;
    }

    public void endGame() {
        updateScore();
        state = GameState.ENDED;
    }

    public void destructionRegistration() {
        destructedNumber += 1;
    }

    public void updateScore() {
        score = (int) (TimeUtils.millis() - sessionStartTime) / 100 + destructedNumber * 100;
    }

    public int getScore() {
        return score;
    }

    public boolean shouldSpawn() {
        if (nextSpawnTime <= TimeUtils.millis()) {
            nextSpawnTime = TimeUtils.millis() + (long) (GameSettings.STARTING_APPEARANCE_COOL_DOWN
                    * getPeriodCoolDown());
            return true;
        }
        return false;
    }

    private float getPeriodCoolDown() {
        return (float) Math.exp(-0.001 * (TimeUtils.millis() - sessionStartTime + 1) / 1000);
    }
}
