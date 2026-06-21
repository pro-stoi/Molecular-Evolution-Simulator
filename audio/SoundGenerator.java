/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.yourgame.evolution.audio;

import javax.sound.sampled.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SoundGenerator {
    private static final int SAMPLE_RATE = 44100;
    private static final ExecutorService soundPool = Executors.newCachedThreadPool();

    private static void playRaw(byte[] buf) {
        soundPool.execute(() -> {
            try {
                // Используем 8-битную дорожку
                AudioFormat af = new AudioFormat(SAMPLE_RATE, 8, 1, true, false);
                SourceDataLine sdl = AudioSystem.getSourceDataLine(af);
                sdl.open(af);
                sdl.start();
                sdl.write(buf, 0, buf.length);
                sdl.drain();
                sdl.close();
            } catch (Exception e) { e.printStackTrace(); }
        });
    }

    // ТЫНЬ — Звук поедания (Сделан тише и выше по тону)
    public static void playEat(int type) {
        int duration = 800; // Очень коротко
        byte[] buf = new byte[duration];
        double freq = 1200 + (type * 200); // Высокий кристальный звук
        for (int i = 0; i < buf.length; i++) {
            double angle = i / (SAMPLE_RATE / freq) * 2.0 * Math.PI;
            // Умножаем на 30 вместо 127 (это примерно 25% громкости)
            buf[i] = (byte) (Math.sin(angle) * 30 * (1.0 - (double) i / duration));
        }
        playRaw(buf);
    }

    // КУЙИНЬ — Звук рождения (Сделан громче и длиннее)
    public static void playBirth() {
        int duration = 6000; // Длительность увеличена
        byte[] buf = new byte[duration];
        for (int i = 0; i < buf.length; i++) {
            double progress = (double) i / duration;
            // Частота скользит от 300 до 1200 Гц
            double freq = 300 + (900 * Math.pow(progress, 2)); 
            double angle = i / (SAMPLE_RATE / freq) * 2.0 * Math.PI;
            // ГРОМКОСТЬ ТУТ: 110 (почти максимум)
            buf[i] = (byte) (Math.sin(angle) * 110 * (1.0 - progress));
        }
        playRaw(buf);
    }

    // БРРРРЫНЬ — Звук взрыва (Громкий и басовый)
    public static void playExplosion() {
        int duration = 10000;
        byte[] buf = new byte[duration];
        for (int i = 0; i < buf.length; i++) {
            double progress = (double) i / duration;
            double freq = 150 * (1.0 - progress); // Низкий бас
            double noise = (Math.random() * 2.0 - 1.0) * 40; // Хруст
            double angle = i / (SAMPLE_RATE / Math.max(1, freq)) * 2.0 * Math.PI;
            // ГРОМКОСТЬ ТУТ: 90
            buf[i] = (byte) ((Math.sin(angle) * 70 + noise) * (1.0 - progress));
        }
        playRaw(buf);
    }

    // ШУХ — Звук атаки (Средняя громкость, очень резкий)
    public static void playAttack() {
        int duration = 1500;
        byte[] buf = new byte[duration];
        for (int i = 0; i < buf.length; i++) {
            double progress = (double) i / duration;
            // Белый шум с резким затуханием
            // ГРОМКОСТЬ ТУТ: 60
            buf[i] = (byte) ((Math.random() * 2.0 - 1.0) * 60 * (1.0 - progress));
        }
        playRaw(buf);
    }
}