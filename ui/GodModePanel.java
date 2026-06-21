

package com.yourgame.evolution.ui;

import com.yourgame.evolution.config.EvolutionConfig;
import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class GodModePanel extends JPanel {
    // Хранилище для полей, чтобы не плодить переменные
    private final Map<String, JTextField> fields = new HashMap<>();
    private JPanel gridPanel;

    public GodModePanel() {
        setPreferredSize(new Dimension(350, 0));
        setBackground(new Color(45, 45, 45));
        setBorder(BorderFactory.createTitledBorder(null, " РЕЖИМ БОГА ", 0, 0, null, Color.WHITE));
        setLayout(new BorderLayout());

        // Панель-сетка: 2 столбика параметров (каждый столбик это пара Метка+Поле)
        // Итого 4 колонки: [Метка][Поле] | [Метка][Поле]
        gridPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        gridPanel.setBackground(new Color(45, 45, 45));
        gridPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        setupAllFields(); // МЕСТО ДЛЯ ДОБАВЛЕНИЯ НОВЫХ ПОЛЕЙ

        add(new JScrollPane(gridPanel), BorderLayout.CENTER);
        
        JButton applyBtn = new JButton("ПРИМЕНИТЬ НАСТРОЙКИ");
        applyBtn.addActionListener(e -> applySettings());
        add(applyBtn, BorderLayout.SOUTH);
    }

    /**
     * МЕСТО ДЛЯ ДОБАВЛЕНИЯ НОВЫХ ПАРАМЕТРОВ
     * Просто вызывайте addSetting(Название, Значение)
     */
    private void setupAllFields() {
        gridPanel.removeAll();
        // СТОЛБИК 1 и 2 заполняются по очереди:
        addSetting("Еда скорость", EvolutionConfig.FOOD_FALL_SPEED);
        addSetting("Еда спавн", EvolutionConfig.FOOD_SPAWN_RATE);
        addSetting("Гравитация", EvolutionConfig.GRAVITY);
        addSetting("Сложность", EvolutionConfig.DIFFICULTY);
        addSetting("Зона Y", EvolutionConfig.SAFE_ZONE_Y);
        addSetting("Зона Высота", EvolutionConfig.SAFE_ZONE_HEIGHT);
        addSetting("Выпадение %", EvolutionConfig.CORPSE_DROP_PERCENT);
        addSetting("Разброс", EvolutionConfig.CORPSE_DROP_RANGE);
        addSetting("Мутация %", EvolutionConfig.MUTATION_CHANCE);
        addSetting("Мутация Сила", EvolutionConfig.MUTATION_STRENGTH);
        addSetting("Расход База", EvolutionConfig.ENERGY_BASE_DRAIN);
        addSetting("Расход Скорость", EvolutionConfig.ENERGY_SPEED_COST);
        
        addSetting("Расходует очко навыка", EvolutionConfig.PARENT_RECIPE_LOSS);
        addSetting("Ускоритель размножения", EvolutionConfig.INITIAL_BREEDING_RATE);
        addSetting("Апгрейд навык +",EvolutionConfig.RECIPE_UPGRADE_STEP);
    }

    private void addSetting(String name, double value) {
        JPanel container = new JPanel(new BorderLayout());

        container.setBackground(new Color(45, 45, 45));
        
        JLabel label = new JLabel(name);
        label.setForeground(new Color(200, 200, 200));
        label.setFont(new Font("Arial", Font.PLAIN, 11));
        
        JTextField field = new JTextField(String.valueOf(value), 5);
        fields.put(name, field);
        
        container.add(label, BorderLayout.NORTH);
        container.add(field, BorderLayout.CENTER);
        gridPanel.add(container);
    }

    public void applySettings() {
        try {
            EvolutionConfig.FOOD_FALL_SPEED = getVal("Еда скорость");
            EvolutionConfig.FOOD_SPAWN_RATE = (int) getVal("Еда спавн");
            EvolutionConfig.GRAVITY = getVal("Гравитация");
            EvolutionConfig.DIFFICULTY = getVal("Сложность");
            EvolutionConfig.SAFE_ZONE_Y = getVal("Зона Y");
            EvolutionConfig.SAFE_ZONE_HEIGHT = getVal("Зона Высота");
            EvolutionConfig.CORPSE_DROP_PERCENT = getVal("Выпадение %");
            EvolutionConfig.CORPSE_DROP_RANGE = getVal("Разброс");
            EvolutionConfig.MUTATION_CHANCE = getVal("Мутация %");
            EvolutionConfig.MUTATION_STRENGTH = getVal("Мутация Сила");
            EvolutionConfig.ENERGY_BASE_DRAIN = getVal("Расход База");
            EvolutionConfig.ENERGY_SPEED_COST = getVal("Расход Скорость");
            
            EvolutionConfig.PARENT_RECIPE_LOSS = (int) getVal("Расходует очко навыка");
            EvolutionConfig.INITIAL_BREEDING_RATE=(int) getVal("Ускоритель размножения");
            EvolutionConfig.RECIPE_UPGRADE_STEP=(int) getVal("Апгрейд навык +");
            System.out.println("Настройки применены!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Ошибка в числах!");
        }
    }

    private double getVal(String name) {
        return Double.parseDouble(fields.get(name).getText().replace(',', '.'));
    }
}
