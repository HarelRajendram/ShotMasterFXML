package com.mycompany.shotmasterfxml;

import java.net.URL;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

/*
@author
*/
public final class MusicManager {

    private static MediaPlayer player;
    private static String currentTrack;
    private static double volume = 0.17;

    private MusicManager() {
    }

    public static void play(String resourcePath) {
        if (player != null
                && resourcePath.equals(currentTrack)
                && player.getStatus() == MediaPlayer.Status.PLAYING) {
            return;
        }

        stop();

        URL url = MusicManager.class.getResource(resourcePath);
        if (url == null) {
            System.err.println("Could not find audio file: " + resourcePath);
            return;
        }

        player = new MediaPlayer(new Media(url.toExternalForm()));
        player.setCycleCount(MediaPlayer.INDEFINITE);
        player.setVolume(volume);
        player.play();
        currentTrack = resourcePath;
    }

    public static void stop() {
        if (player != null) {
            try {
                MediaPlayer.Status status = player.getStatus();
                if (status == MediaPlayer.Status.PLAYING
                        || status == MediaPlayer.Status.PAUSED
                        || status == MediaPlayer.Status.READY) {
                    player.stop();
                }
                player.dispose();
            } catch (Exception ignored) {
            } finally {
                player = null;
                currentTrack = null;
            }
        }
    }

    public static void setVolume(double newVolume) {
        volume = Math.max(0, Math.min(1, newVolume));
        if (player != null) {
            player.setVolume(volume);
        }
    }
}