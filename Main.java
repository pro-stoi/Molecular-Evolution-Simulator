package com.yourgame.evolution;


import com.yourgame.evolution.config.EvolutionConfig;
import com.yourgame.evolution.game.MolecularEvoSim;
import com.yourgame.evolution.ui.GodModePanel;
import com.yourgame.evolution.ui.HUDPanel; // Не забудьте создать этот класс из прошлого ответа

import javax.swing.*;
import java.awt.*;

/**
 • Главный класс приложения.
 */
public class Main {

    public static void main(String[] args) {
        // 1. Создаем главное окно
        JFrame frame = new JFrame("Molecular Evolution Simulator");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        // 2. Инициализируем компоненты
        MolecularEvoSim gamePanel = new MolecularEvoSim();
        GodModePanel godModePanel = new GodModePanel();
        HUDPanel hudPanel = new HUDPanel(); // Верхняя панель со временем и статами
        
        // 3. Создаем кнопку Рестарт (разместим её под настройками)
        JButton restartButton = new JButton("СБРОС СИМУЛЯЦИИ");
        restartButton.setFont(new Font("Arial", Font.BOLD, 14));
        restartButton.setBackground(new Color(100, 30, 30));
        restartButton.setForeground(Color.WHITE);
        restartButton.setFocusable(false);

        // 4. Левая панель: Настройки + Кнопка рестарта внизу
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.add(godModePanel, BorderLayout.CENTER);
        leftPanel.add(restartButton, BorderLayout.SOUTH);

        // 5. Комнуем всё в главное окно
        frame.add(hudPanel, BorderLayout.NORTH);  // Статистика сверху
        frame.add(leftPanel, BorderLayout.WEST); // Настройки слева
        frame.add(gamePanel, BorderLayout.CENTER); // Игра по центру

        // 6. Настраиваем размеры
        // Ширина = Конфиг + ширина боковой панели (350)
        frame.setSize(EvolutionConfig.SCREEN_WIDTH + 350, EvolutionConfig.SCREEN_HEIGHT + 100);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        // 7. СВЯЗКА ЛОГИКИ
        gamePanel.setGodModePanel(godModePanel);
        gamePanel.setRestartButton(restartButton);

        // Добавляем обновление HUD по таймеру
       new Timer(100, e -> {
    hudPanel.update(
        gamePanel.getCellsCount(), 
        gamePanel.getMoleculesCount(),
        gamePanel.getTotalDeaths(),
        gamePanel.getMaxGeneration(),
        gamePanel.getBestCellStats()
    );
}).start();
        

        // Добавляем сброс таймера при нажатии рестарта
        restartButton.addActionListener(e -> {
            hudPanel.resetTimer();
        });

        // 8. Запуск
        gamePanel.initSimulation();
        gamePanel.requestFocusInWindow();
    }
}
