package com.foldphone;

import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

/** Plays the game's own music discs, only for you. */
class MusicApp extends App {
    private static final String[] NAMES = {"Cat", "Blocks", "Chirp", "Far", "Mall", "Mellohi", "Stal", "Strad",
            "Ward", "Pigstep", "Otherside"};
    private static int track;
    private static SimpleSoundInstance sound;

    static String title() {
        return NAMES[track];
    }

    static boolean playing() {
        return sound != null && Minecraft.getInstance().getSoundManager().isActive(sound);
    }

    static void stop() {
        if (sound != null) Minecraft.getInstance().getSoundManager().stop(sound);
        sound = null;
    }

    static void toggle() {
        if (playing()) stop();
        else play();
    }

    private static void play() {
        stop();
        Minecraft mc = Minecraft.getInstance();
        mc.getMusicManager().stopPlaying();
        Identifier id = Identifier.withDefaultNamespace("music_disc." + NAMES[track].toLowerCase(Locale.ROOT));
        sound = SimpleSoundInstance.forUI(SoundEvent.createVariableRangeEvent(id), 1.0f, 0.6f);
        mc.getSoundManager().play(sound);
    }

    private static void skip(int by) {
        boolean was = playing();
        stop();
        track = Math.floorMod(track + by, NAMES.length);
        if (was) play();
    }

    @Override
    boolean key(int key) {
        if (key == 32) toggle();
        return key == 32;
    }

    @Override
    protected void render() {
        title("Music");
        int cx = x + w / 2;
        Icon.MUSIC.draw(g, cx - 36, y + 26, 72);
        big(title(), cx, y + 108, 1.5f, 0xFFFFFFFF);
        small(playing() ? "Playing" : "Stopped", cx, y + 126, 0xFFBFD0FF);
        button(cx - 24, y + 140, 48, 20, playing() ? "Stop" : "Play", 0xFFE0456B, MusicApp::toggle);
        button(cx - 50, y + 142, 22, 16, "<", 0xFF3A3F4D, () -> skip(-1));
        button(cx + 28, y + 142, 22, 16, ">", 0xFF3A3F4D, () -> skip(1));
    }
}
