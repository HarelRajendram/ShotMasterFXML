package com.mycompany.shotmasterfxml;

import java.net.URL;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

/**
 * Plays one-shot sound effects for ball kicks, goals, and missed shots.
 */
public final class SoundEffectManager {

    public static final String KICK_SOUND = "/com/mycompany/shotmasterfxml/Sounds/ballKick.mp3";
    public static final String GOAL_CELEBRATION_SOUND = "/com/mycompany/shotmasterfxml/Sounds/goooooaall.mp3";
    public static final String OUT_OF_SHOTS_BOO_SOUND = "/com/mycompany/shotmasterfxml/Sounds/crowd-boo.mp3";

    private static double volume = 0.65;

    private SoundEffectManager() {
    }

    /**
     * Plays the ball kick sound effect.
     */
    public static void playKick() {
        playEffect(KICK_SOUND);
    }

    /**
     * Plays the goal celebration sound effect.
     */
    public static void playGoalCelebration() {
        playEffect(GOAL_CELEBRATION_SOUND);
    }

    /**
     * Plays the crowd boo sound effect when out of shots.
     */
    public static void playOutOfShotsBoo() {
        playEffect(OUT_OF_SHOTS_BOO_SOUND);
    }

    /**
     * Plays a sound effect from the given class path resource path and disposes the player when finished.
     *
     * @param resourcePath class path path to the audio file
     */
    public static void playEffect(String resourcePath) {
        if (resourcePath == null || resourcePath.isBlank()) {
            return;
        }

        URL url = SoundEffectManager.class.getResource(resourcePath);
        if (url == null) {
            System.err.println("Could not find sound effect file: " + resourcePath);
            return;
        }

        MediaPlayer sfxPlayer = new MediaPlayer(new Media(url.toExternalForm()));
        sfxPlayer.setVolume(volume);
        sfxPlayer.setOnEndOfMedia(sfxPlayer::dispose);
        sfxPlayer.setOnError(sfxPlayer::dispose);
        sfxPlayer.play();
    }

    /**
     * Sets the sound effect volume clamped between {@code 0.0} and {@code 1.0}.
     *
     * @param newVolume desired sound effect volume
     */
    public static void setVolume(double newVolume) {
        volume = Math.max(0.0, Math.min(1.0, newVolume));
    }

    /**
     * Returns the current sound effect volume between {@code 0.0} and {@code 1.0}.
     *
     * @return current sound effect volume
     */
    public static double getVolume() {
        return volume;
    }
}
