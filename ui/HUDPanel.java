
package com.yourgame.evolution.ui;

import com.yourgame.evolution.game.MolecularEvoSim;

import javax.swing.*;
import java.awt.*;

public class HUDPanel extends JPanel {
    private JLabel statsLabel;
    private JLabel bestCellLabel;
    private long startTime;
    private long endTime = 0;
    private boolean running = true;

    public HUDPanel() {
        // Устанавливаем темный фон и сетку в 2 строки
        setBackground(new Color(20, 20, 20));
        setLayout(new GridLayout(2, 1, 0, 5));
        setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        // Инициализация первой строки
        statsLabel = new JLabel("Загрузка статистики...");
        statsLabel.setFont(new Font("Monospaced", Font.BOLD, 14));
        statsLabel.setForeground(Color.CYAN);
        statsLabel.setHorizontalAlignment(SwingConstants.CENTER);
        add(statsLabel);

        // Инициализация второй строки (САМОЕ ВАЖНОЕ - не забыть new!)
        bestCellLabel = new JLabel("Ожидание данных о лучшей клетке...");
        bestCellLabel.setFont(new Font("Monospaced", Font.PLAIN, 12));
        bestCellLabel.setForeground(Color.ORANGE);
        bestCellLabel.setHorizontalAlignment(SwingConstants.CENTER);
        add(bestCellLabel);

        startTime = System.currentTimeMillis();
    }

    public void update(int cellCount, int foodCount, int deaths, int maxGen, String bestStats) {
        // Проверка на запуск таймера
        if (cellCount == 0 && running) {
            running = false;
            endTime = System.currentTimeMillis();
        }

        long current = running ? System.currentTimeMillis() : endTime;
        long diff = (current - startTime) / 1000;
        String timeStr = String.format("%02d:%02d", diff / 60, diff % 60);

        // Безопасное обновление текста (проверка на null не помешает)
        if (statsLabel != null) {
            statsLabel.setText(String.format(
                "КЛЕТОК: %-3d | ЕДА: %-3d | СМЕРТЕЙ: %-4d | МАКС. ПОКОЛЕНИЕ: %-3d | ВРЕМЯ: %s", 
                cellCount, foodCount, deaths, maxGen, timeStr
            ));
            
            if (!running) statsLabel.setForeground(Color.RED);
            else statsLabel.setForeground(Color.CYAN);
        }

        if (bestCellLabel != null) {
            bestCellLabel.setText("САМЫЙ УДАЧНЫЙ: [ " + (bestStats != null ? bestStats : "---") + " ]");
        }
    }

    public void resetTimer() {
        startTime = System.currentTimeMillis();
        running = true;
        endTime = 0;
    }
}