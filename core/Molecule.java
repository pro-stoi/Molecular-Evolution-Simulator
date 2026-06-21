
package com.yourgame.evolution.core;
import com.yourgame.evolution.config.EvolutionConfig;
import java.awt.Color;
import java.awt.Graphics2D;

public class Molecule {
    double x, y;
    int type;
    double fallSpeed; 

    public Molecule(double x, double y, int type) {
        this.x = x;
        this.y = y;
        this.type = type;
        this.fallSpeed = calculateFallSpeed(type);
    }

    private double calculateFallSpeed(int type) {
        // Проверяем, есть ли в массиве множитель для этого типа
        if (type < EvolutionConfig.MOLECULE_FALL_SPEED_MULTIPLIERS.length) {
            return EvolutionConfig.MOLECULE_FALL_SPEED_MULTIPLIERS[type];
        }
        return 1.0; // Значение по умолчанию, если что-то пошло не так
    }

    public void moveDown() {
        y += fallSpeed * EvolutionConfig.FOOD_FALL_SPEED;
    }

    public boolean isBelowScreenBottom() {
        return y > EvolutionConfig.SCREEN_HEIGHT;
    }

    public void draw(Graphics2D g) {
        // Добавляем Color.WHITE пятым элементом в массив
        Color[] colors = {
            Color.RED, 
            Color.GREEN, 
            new Color(80, 150, 255), // Синий
            Color.YELLOW, 
            Color.WHITE  // <--- НОВАЯ (Тип 4: Зрение)
        };
        
        // Чтобы белую еду было лучше видно на темном фоне, можно добавить ей легкое свечение
        if (type == 4) {
            g.setColor(new Color(255, 255, 255, 150)); // Полупрозрачный ореол
            g.fillOval((int) x - 1, (int) y - 1, 7, 7);
        }

        g.setColor(colors[type]);
        g.fillOval((int) x, (int) y, 5, 5);
    }
}