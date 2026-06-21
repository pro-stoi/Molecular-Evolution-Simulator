
package com.yourgame.evolution.core; // Пример пакета

import java.util.ArrayList;
import java.util.Random;
import com.yourgame.evolution.config.EvolutionConfig;
import java.util.Random;

public class DNA {
    
      public int generation = 1;
    
    public double speed = EvolutionConfig.TRAIT_BOOST_SPEED;
    public double collectRadius = EvolutionConfig.TRAIT_BOOST_RADIUS;
    public double aggression = EvolutionConfig.TRAIT_BOOST_COMMON;
    public double vitality = EvolutionConfig.TRAIT_BOOST_VITALITY;
    public double maxEnergy = EvolutionConfig.PLAYER_START_ENERGY;
     public double visionRange;

    
    
    public double r = 250, g = 250, b = 250;
    public int[] recipe = new int[5];
   

    private final Random random = new Random();

    public DNA() {
        // Начальная стоимость размножения (можно тоже в конфиг)
       
        this.visionRange = EvolutionConfig.INITIAL_VISION_RANGE;
for (int i = 0; i < 5; i++) recipe[i] = EvolutionConfig.INITIAL_BREEDING_RATE; // Теперь 5 ресурсов
    }

    /**
     * Расчитывает расход энергии за один тик.
     * Эту функцию должен вызывать класс клетки (Cell) в своем методе update().
     */
    public double calculateEnergyDrain() {
        // Базовый расход + цена за скорость + цена за радиус
        double drain = 1;
        drain += (this.speed * EvolutionConfig.ENERGY_SPEED_COST);
        drain += (this.collectRadius * EvolutionConfig.ENERGY_RADIUS_COST);

        // Жизнеспособность (vitality) снижает общий расход
        // Если vitality = 0.5, то расход уменьшается, если 1.0 - сильно уменьшается
        drain /= (1.0 + this.vitality); 
        
        return Math.max(0.001, drain); // Тратится минимум крошечка энергии
        
        
    }

    public DNA copy(int trait) {
        DNA child = new DNA();
        child.recipe = this.recipe.clone();
        child.speed = this.speed;
        child.collectRadius = this.collectRadius;
        child.aggression = this.aggression;
        child.vitality = this.vitality;
        child.maxEnergy = this.maxEnergy;
        child.r = this.r;
        child.g = this.g;
        child.b = this.b;
        child.generation = this.generation + 1;

        // Повышаем стоимость размножения по этому типу
        child.recipe[trait]+=EvolutionConfig.RECIPE_UPGRADE_STEP;;

        // Применяем бонусы на основе настроек из конфига
        switch (trait) {
        // Пример для DNA.java (внутри switch(trait))
case 0: // КРАСНЫЙ (Агрессия)
    this.r = Math.min(255, this.r + 40); // Сильный рывок в красный
    this.g = Math.max(0, this.g - 30);   // Убираем лишнюю зелень
    this.b = Math.max(0, this.b - 30);   // Убираем лишнюю синеву
    break;
case 1: // ЗЕЛЕНЫЙ (Живучесть)
    this.g = Math.min(255, this.g + 40);
    this.r = Math.max(0, this.r - 30);
    this.b = Math.max(0, this.b - 30);
    break;
case 2: // СИНИЙ (Скорость)
    this.b = Math.min(255, this.b + 40);
    this.r = Math.max(0, this.r - 30);
    this.g = Math.max(0, this.g - 30);
    break;
case 3: // ЖЕЛТЫЙ (Сбор)
    this.r = Math.min(255, this.r + 30); // Желтый = Красный + Зеленый
    this.g = Math.min(255, this.g + 30);
    this.b = Math.max(0, this.b - 50);   // Синий полностью подавляем
    
case 4: // БЕЛЫЙ ГЕН (Зрение)
    child.visionRange += EvolutionConfig.VISION_BOOST;
    // Белый цвет — это максимум всех каналов
    child.r = Math.min(255, child.r + 40);
    child.g = Math.min(255, child.g + 40);
    child.b = Math.min(255, child.b + 40);
    
    break;
        }
        //бонусы для мутации 
        // --- Общая случайная мутация ---
     if (random.nextDouble() < EvolutionConfig.MUTATION_CHANCE) {
    double strength = EvolutionConfig.MUTATION_STRENGTH;

    // Мутация скорости
    child.speed += (random.nextDouble() - 0.5) * strength * EvolutionConfig.BONUS_SPEED; //добавляет 10 при улучшении навыков
    child.speed = Math.max(0.1, child.speed); // Минимальная скорость

    // Мутация радиуса сбора
    child.collectRadius += (random.nextDouble() - 0.5) * strength * EvolutionConfig.BONUS_COLLECTION;//20
    child.collectRadius = Math.max(5, child.collectRadius); // Минимальный радиус сбора

    // Мутация жизнестойкости
    child.vitality += (random.nextDouble() - 0.5) * strength * EvolutionConfig.BONUS_PROTECTION;//  2
    child.vitality = Math.max(0.01, child.vitality); // Минимальная жизнестойкость

    // Мутация максимального уровня энергии
    child.maxEnergy += (random.nextDouble() - 0.5) * strength * 50;
    child.maxEnergy = Math.max(10, child.maxEnergy); // Минимальный запас энергии

    // Новая характеристика: агрессия
    child.aggression = this.aggression + (random.nextDouble() - 0.5) * strength * EvolutionConfig.BONUS_AGGRESSION; // Мутация агрессии 10
    child.aggression = Math.max(0, child.aggression); // Агрессия не может быть отрицательной
    //System.out.println(child.aggression+"   ");
}
//EvolutionConfig.BONUS_VISION_RANGE   # бонус обзора
    
        return child;
    }
}


