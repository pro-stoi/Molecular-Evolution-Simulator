
package com.yourgame.evolution.audio;


import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

public class SoundManager {
    private static final Map<String, Clip> sounds = new HashMap<>();

    // Метод для предварительной загрузки (вызывается один раз при старте)
    public static void loadSounds() {
        String[] soundFiles = {
            "eat_0.wav", "eat_1.wav", "eat_2.wav", "eat_3.wav", "eat_4.wav", // звуки тынь
            "birth.wav",     // куйинь
            "explosion.wav", // бррррынь
            "attack.wav"     // шух-шух
        };

        for (String fileName : soundFiles) {
            try {
                // Путь к папке со звуками (создайте папку res/sounds в проекте)
                File soundFile = new File("res/sounds/" + fileName);
                if (!soundFile.exists()) {
                    System.out.println("Звук не найден: " + fileName);
                    continue;
                }

                AudioInputStream ais = AudioSystem.getAudioInputStream(soundFile);
                Clip clip = AudioSystem.getClip();
                clip.open(ais);
                sounds.put(fileName, clip);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    // Универсальный метод проигрывания
    public static void play(String name) {
        Clip clip = sounds.get(name);
        if (clip != null) {
            clip.setFramePosition(0); // Перематываем на начало
            clip.start();
        }
    }

    // Специальный метод для атаки (чтобы звук мог накладываться или повторяться)
    public static void playAttack() {
        play("attack.wav");
    }
}