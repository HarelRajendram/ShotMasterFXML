package com.mycompany.shotmasterfxml;

import java.net.URL;
import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

public final class SoundEffectManager {

    public static final String KICK_SOUND = "/com/mycompany/shotmasterfxml/Sounds/ballKick.mp3";
    public static final String GOAL_CELEBRATION_SOUND = "/com/mycompany/shotmasterfxml/Sounds/goooooaall.mp3";
    public static final String OUT_OF_SHOTS_BOO_SOUND = "/com/mycompany/shotmasterfxml/Sounds/crowd-boo.mp3";

    private static double volume = 0.65;

    private SoundEffectManager() {
    }

    public static void playKick() {
        playEffect(KICK_SOUND);
    }

    public static void playGoalCelebration() {
        playEffect(GOAL_CELEBRATION_SOUND);
    }

    public static void playOutOfShotsBoo() {
        playEffect(OUT_OF_SHOTS_BOO_SOUND);
    }

    public static void playEffect(String resourcePath) {
        if (resourcePath == null || resourcePath.isBlank()) {
            return;
        }

        URL url = SoundEffectManager.class.getResource(resourcePath);
        if (url == null) {
            System.err.println("Could not find sound effect file: " + resourcePath);
            return;
        }

        String lower = resourcePath.toLowerCase();
        if (lower.endsWith(".wav") || lower.endsWith(".aif") || lower.endsWith(".aiff")) {
            AudioClip clip = new AudioClip(url.toExternalForm());
            clip.setVolume(volume);
            clip.play();
        } else {
            MediaPlayer sfxPlayer = new MediaPlayer(new Media(url.toExternalForm()));
            sfxPlayer.setVolume(volume);
            sfxPlayer.setOnEndOfMedia(sfxPlayer::dispose);
            sfxPlayer.setOnError(sfxPlayer::dispose);
            sfxPlayer.play();
        }
    }

    public static void setVolume(double newVolume) {
        volume = Math.max(0.0, Math.min(1.0, newVolume));
    }

    public static double getVolume() {
        return volume;
    }
}
