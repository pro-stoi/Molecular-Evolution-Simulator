
package com.yourgame.evolution.core;

import com.yourgame.evolution.audio.SoundGenerator;
import com.yourgame.evolution.audio.SoundManager;
import com.yourgame.evolution.config.EvolutionConfig;
import static com.yourgame.evolution.config.EvolutionConfig.DIFFICULTY;
import static com.yourgame.evolution.config.EvolutionConfig.GRAVITY;
import static com.yourgame.evolution.config.EvolutionConfig.SAFE_ZONE_Y;
import static com.yourgame.evolution.config.EvolutionConfig.SCREEN_HEIGHT;
import static com.yourgame.evolution.config.EvolutionConfig.SCREEN_WIDTH;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Random;

//import java.util.List и java.awt.Point; 

/**
 * Представляет отдельную клетку в симуляции.
 * Управляет передвижением, потреблением энергии, питанием, размножением и атакой.
 */
public class Cell {
    int pp=0,oo=0;//мусор для проверки удалить
    
    
  
    
    
    
    // --- Позиция и энергия ---
    public double x, y;
    public double energy;
    public double maxEnergy; // Максимальная энергия (берется из ДНК)

    // --- Инвентарь и ДНК ---
    public int[] inventory = new int[5]; // Молекулы, собранные клеткой
    public DNA dna;                      // Генетический код клетки

    // --- Состояние клетки ---
    public int age = 0;                  // Возраст клетки (в кадрах симуляции)
    private final Random random = new Random();
    private Cell playerCell;
    
    private double currentAngle = -Math.PI / 2; // Изначально смотрим вверх;
    // --- Конструкторы ---

    /**
     * Конструктор для создания начальных клеток (игрока, ботов).
     * @param x Координата X.
     * @param y Координата Y.
     * @param dna Объект ДНК для этой клетки.
     */
    
    private java.util.List<Point> positionHistory = new ArrayList<>();
private final int MAX_HISTORY = 30; // Длина "памяти" для хвоста


    
    public Cell(double x, double y, DNA dna) {
        this(x, y, dna, dna.maxEnergy); // Рождается с полной энергией
    }

    /**
     * Конструктор для создания клеток с заданной начальной энергией (например, для потомков).
     * @param x Координата X.
     * @param y Координата Y.
     * @param dna Объект ДНК.
     * @param initialEnergy Начальный запас энергии.
     */
    public Cell(double x, double y, DNA dna, double initialEnergy) {
        this.x = x;
        this.y = y;
        this.dna = dna;
        this.energy = Math.min(initialEnergy, dna.maxEnergy); // Энергия не может быть больше максимальной
        this.maxEnergy = dna.maxEnergy; // Устанавливаем максимальную энергию из ДНК
        
        // Обнуляем инвентарь при создании
        for (int i = 0; i < 5; i++) this.inventory[i] = 0;
    }

    // --- Логика жизни клетки ---

    /**
     * Проверяет, достаточно ли ресурсов для размножения.
     * @return true, если можно размножаться.
     */
    public boolean canReproduce() {
        for (int i = 0; i < 5; i++) if (inventory[i] < dna.recipe[i]) return false;
        return energy > EvolutionConfig.BOT_REPRODUCE_COST_ENERGY; // Достаточно энергии для "родов"
    }

    /**
     * Автоматическое размножение (для ботов). Выбирает самый распространенный ресурс как "ген" для потомка.
     * @return Новый потомок.
     */
    public Cell reproduce() {
        int diet = 0; // Тип ресурса для специализации
        for (int i = 1; i < 5; i++) if (inventory[i] > inventory[diet]) diet = i;
        return createChild(diet);
    }

    /**
     * Ручное размножение (для игрока). Использует выбранный игроком ген.
     * @param trait Тип гена, который будет усилен.
     * @return Новый потомок.
     */
    public Cell reproduceManual(int trait) {
        return createChild(trait);
    }

    /**
     * Общий метод для создания потомка. Обрабатывает траты энергии родителя,
     * обнуление инвентаря и создание новой клетки с половиной энергии.
     * @param trait Тип гена для специализации потомка.
     * @return Новый потомок.
     */
  

private Cell createChild(int trait) {
    // 1. Траты энергии (твоя база)
    double energyCost = this.energy * 0.5;
    this.energy -= energyCost;
    ////////////////////////////////////
     int maxTraitIndex = 0;
    for (int i = 1; i < 5; i++) {
        if (this.dna.recipe[i] > this.dna.recipe[maxTraitIndex]) {
            maxTraitIndex = i;
        }
    }
    
     this.dna.recipe[maxTraitIndex] = Math.max(1, this.dna.recipe[maxTraitIndex] - EvolutionConfig.PARENT_RECIPE_LOSS);

    // Уменьшаем саму физическую характеристику родителя
    switch (maxTraitIndex) {
        case 0: // Сила/Агрессия
            
            //System.out.println("Сила/Агрессия   "+trait+"   "+this.dna.aggression);
            this.dna.aggression = Math.max(0, this.dna.aggression - EvolutionConfig.PARENT_AGGR_LOSS);//System.out.println("Сила/Агрессия   "+trait+"   "+this.dna.aggression);
            break;
            
        case 1: // Живучесть
            //System.out.println("Живучесть   "+trait+"   "+this.dna.vitality);
            this.dna.vitality = Math.max(0.1, this.dna.vitality - EvolutionConfig.PARENT_VITALITY_LOSS);//System.out.println("Живучесть   "+trait+"   "+this.dna.vitality);
            break;
        case 2: // Скорость
            //System.out.println("Скорость  "+trait+"   "+this.dna.speed);
            this.dna.speed = Math.max(0.5, this.dna.speed - EvolutionConfig.PARENT_SPEED_LOSS);//System.out.println("Скорость  "+trait+"   "+this.dna.speed);
            break;
        case 3: // Радиус сбора
            //System.out.println("Радиус сбора   "+trait+"   "+this.dna.collectRadius);
            this.dna.collectRadius = Math.max(10, this.dna.collectRadius - EvolutionConfig.PARENT_RADIUS_LOSS);//System.out.println("Радиус сбора   "+trait+"   "+this.dna.collectRadius);
            break;
    }
    
    
    
    
/////////////////////////////////////////////
    // 3. Создаем ДНК для потомка (он получает бонусы, пока родитель теряет)
    DNA childDNA = dna.copy(trait);

    // 4. Начальная энергия потомка
    double childInitialEnergy = Math.min(energyCost, childDNA.maxEnergy * 0.8);
    
    childInitialEnergy = Math.max(10, childInitialEnergy);
    
    //System.out.println(trait+"   "+childInitialEnergy );/////////////////////////////////////////////////////////////////////

    // 5. СОЗДАЕМ ПОТОМКА (Рюкзак обнуляется в конструкторе или здесь)
    Cell child = new Cell(x + random.nextInt(20) - 10, y + 20, childDNA, childInitialEnergy);

    // 6. РОДИТЕЛЬ ОБНУЛЯЕТ РЮКЗАК
    // Теперь родитель пустой и слабый в своей основной ветке — 
    // это дает шанс другим генам проявиться при следующем сборе еды.
    for (int i = 0; i < 5; i++) {
        this.inventory[i] = 0;
    }
// ЗВУК КУЙИНЬ
    SoundGenerator.playBirth();

    return child;
}

    /**
     * Обновляет состояние клетки на каждом кадре симуляции.
     * @param food Список всех молекул еды в мире.
     * @param others Список всех других клеток в мире.
     */
 public void update(ArrayList<Molecule> food, ArrayList<Cell> others) {
    // 1. Запоминаем старую позицию В САМОМ НАЧАЛЕ
    double oldX = x;
    double oldY = y;
    
    age++;

    // --- РАСЧЕТ ЭНЕРГИИ (ТОЛЬКО ОДИН РАЗ) ---
    double environmentalCost = calculateEnvironmentalCost();
    
    // Базовый расход, расход от скорости, зрения и радиуса (из EvolutionConfig)
    double baseDrain = EvolutionConfig.ENERGY_BASE_DRAIN / dna.vitality;
    double speedDrain = dna.speed * EvolutionConfig.ENERGY_SPEED_COST;
    double visionDrain = dna.visionRange * EvolutionConfig.ENERGY_VISION_COST;
    double radiusDrain = dna.collectRadius * EvolutionConfig.ENERGY_RADIUS_COST;

    double totalCost = (baseDrain + speedDrain + visionDrain + radiusDrain + environmentalCost);
    
    // Применяем общую сложность
    totalCost *= EvolutionConfig.DIFFICULTY;

    // ВЫЧИТАЕМ ЭНЕРГИЮ ЕДИНОЖДЫ
    energy -= totalCost;

    // Ограничение максимума
    if (energy > dna.maxEnergy) energy = dna.maxEnergy;

    // --- ФИЗИКА И ДВИЖЕНИЕ ---
    
    // Гравитация
    y += EvolutionConfig.GRAVITY;

    // Логика передвижения (бот или игрок)
    if (this != playerCell) { 
        moveBot(food, others);
    }

    // Сбор еды и атака
    collectFood(food);
    attackOthers(others);

    // Границы экрана
    x = (x + EvolutionConfig.SCREEN_WIDTH) % EvolutionConfig.SCREEN_WIDTH;
    y = Math.max(0, Math.min(EvolutionConfig.SCREEN_HEIGHT - 10, y));

    // --- ЛОГИКА ПОВОРОТА И ХВОСТА (В КОНЦЕ, КОГДА КООРДИНАТЫ ИЗМЕНИЛИСЬ) ---
    
    double moveX = x - oldX;
    double moveY = y - oldY;

    // Проверка на "телепортацию" через край экрана (чтобы хвост не дергался)
    if (Math.abs(moveX) < EvolutionConfig.SCREEN_WIDTH / 2.0) {
        if (Math.abs(moveX) > 0.1 || Math.abs(moveY) > 0.1) {
            // Если движемся - плавно поворачиваемся по направлению движения
            double targetAngle = Math.atan2(moveY, moveX);
            // Плавность поворота (0.2)
            currentAngle += (targetAngle - currentAngle) * 0.2;
        } else {
            // Если стоим - плавно смотрим вверх (на падающую еду)
            double targetAngle = -Math.PI / 2; 
            currentAngle += (targetAngle - currentAngle) * 0.05;
        }
    }

    // Запись истории для хвоста
    positionHistory.add(0, new Point((int)x, (int)y));
    if (positionHistory.size() > MAX_HISTORY) {
        positionHistory.remove(positionHistory.size() - 1);
    }    
}

    
    /**
     * Рассчитывает стоимость жизни из-за окружающей среды (градиент сложности).
     * @return Стоимость в единицах энергии.
     */
    private double calculateEnvironmentalCost() {
        // Вертикальный градиент: центр безопасен (0), края опасны (DIFFICULTY)
        double centerY = SCREEN_HEIGHT * SAFE_ZONE_Y; // Позиция безопасной зоны
        double distFromCenter = Math.abs(y - centerY) / (SCREEN_HEIGHT / 2.0); // Дистанция от центра (0.0 - 1.0)
        distFromCenter = Math.max(0, distFromCenter - 0.5); // Нормализуем, чтобы 0.5 был безопасным краем
        
        // Параболическая зависимость: чем дальше от центра, тем больше штраф
        double gradCost = distFromCenter * distFromCenter * DIFFICULTY; 
        return gradCost;
    }
    
    /**
     * Обрабатывает движение клетки (если это бот).
     * @param food Список еды.
     * @param others Список других клеток.
     */
    private void moveBot(ArrayList<Molecule> food, ArrayList<Cell> others) {
        Object target = null;
    double dMin = this.dna.visionRange; // ВОТ ОНО! Теперь дальность зависит от ДНК

    for (Molecule m : food) {
        double d = Math.hypot(m.x - x, m.y - y);
        if (d < dMin) {
            dMin = d;
            target = m;
        }
    }
        // 1. Поиск еды
        for (Molecule m : food) {
            double d = Math.hypot(m.x - x, m.y - y);
            if (d < dMin) {
                dMin = d;
                target = m;
            }
        }

        // 2. Поиск врага (если агрессивен)
        if (dna.aggression > 20) {
            for (Cell other : others) {
                if (other != this && other.energy > 0 && other.dna.vitality > 0) { // Ищем живых, не самих себя
                    double d = Math.hypot(other.x - x, other.y - y);
                    if (d < dMin * 0.8) { // Видит врагов чуть хуже, чем еду
                        dMin = d;
                        target = other;
                    }
                }
            }
        }

        // 3. Движение к цели
        if (target != null) {
            double tx = (target instanceof Molecule) ? ((Molecule)target).x : ((Cell)target).x;
            double ty = (target instanceof Molecule) ? ((Molecule)target).y : ((Cell)target).y;
            double angle = Math.atan2(ty - y, tx - x);
            
            // Боты плавают медленнее игрока
            x += Math.cos(angle) * (dna.speed * 0.7);
            y += Math.sin(angle) * (dna.speed * 0.7);
        } else {
            // Бесцельное движение (дрейф)
            x += random.nextGaussian() * 0.5;
            y += random.nextGaussian() * 0.5;
        }
    }
    
    /**
     * Обрабатывает сбор еды вокруг клетки.
     * @param food Список молекул еды.
     */
    private void collectFood(ArrayList<Molecule> food) {
        Iterator<Molecule> it = food.iterator();
        while(it.hasNext()) {
            Molecule m = it.next();
            if (Math.hypot(m.x - x, m.y - y) < dna.collectRadius) {
                
                inventory[m.type]++;
                energy += 12 * dna.vitality; // Виталити повышает эффективность еды
                 // ЗВУК ТЫНЬ (для каждого типа свой)
                SoundGenerator.playEat(m.type);
                it.remove(); // Удаляем съеденную молекулу
                // Можно выйти из цикла, если клетка съедает только одну молекулу за раз
                // break; 
            }
        }
    }
    
    /**
     * Обрабатывает атаку клетки на другие клетки.///////////////////////////////////////////////АТАКА КЛЕТКИ///////////////////////////////////////////
     * @param others Список других клеток.
     */
    private void attackOthers(ArrayList<Cell> others) {
        if (dna.aggression > 21) { // Атакует только если агрессия высокая
            for (Cell other : others) {
                if (other != this && other.energy > 0 && Math.hypot(other.x - x, other.y - y) < 10) {
                    
                    if (this.energy > other.energy * 0.30) {//// Атакуем, если наша клетка значительно сильнее (например, на 10% больше энергии)
                          // ЗВУК ШУХ-ШУХ
                        SoundGenerator.playAttack();
                        this.energy += other.energy * 0.9;
// Забираем часть энергии и ресурсов
                        for (int i = 0; i < 5; i++) this.inventory[i] += other.inventory[i] * 0.9;//забираем часть ресурсов
                        other.energy = -5; // Убиваем другую клетку
                        // Можем выйти, если клетка атакует только одну цель за раз
                        // break; 
                    }
                }
            }
        }
    }

    
    
    
    public void draw(Graphics2D g) {
    // --- ПАРАМЕТРЫ ИЗ ДНК ---
    // Теперь чем больше vitality, тем больше сегментов хвоста
    int numSegments = (int) (dna.vitality * 5); 
    numSegments = Math.max(1, Math.min(6, numSegments)); // от 1 до 6 шариков
    
    float speedScale = (float) (dna.speed / 5.0);
    float radiusScale = (float) (dna.collectRadius / 50.0);
    float aggressionScale = (float) (dna.aggression / 100.0);

    // --- 1. РИСУЕМ ХВОСТ (Как у змейки) ---
    // Мы берем точки из истории с шагом в 4-5 кадров
    g.setColor(new Color((int)dna.r, (int)dna.g, (int)dna.b, 150));
    for (int i = 1; i <= numSegments; i++) {
        int historyIndex = i * 5; // Задержка между сегментами
        if (historyIndex < positionHistory.size()) {
            Point p = positionHistory.get(historyIndex);
            int size = 18 - (i * 2); // Каждый следующий сегмент чуть меньше
            g.fillOval(p.x - size/2, p.y - size/2, size, size);
        }
    }

    // --- 2. РИСУЕМ ГОЛОВУ (С поворотом) ---
    AffineTransform old = g.getTransform();
    g.translate(x, y);
    g.rotate(currentAngle + Math.PI/2);

    // НОГИ (Размер от радиуса сбора, синева от скорости)
    int legBlue = Math.min(10, (int)(speedScale * 255));
    
    //System.out.println(legBlue+"   "+speedScale);
    g.setColor(new Color(50, 50, Math.max(100, legBlue), 200));
    int legSize = (int) (8 + (12 * radiusScale));
    g.fillOval(-15 - legSize/2, -5, legSize, legSize); // Левая
    g.fillOval(15 - legSize/2, -5, legSize, legSize);  // Правая

    // ТЕЛО
    g.setColor(new Color((int)dna.r, (int)dna.g, (int)dna.b, 255));
    g.fillOval(-12, -12, 24, 24);

    // РОГ (Белый и контрастный)
    if (dna.aggression > 20) {
        int hornLen = (int) (10 + dna.aggression / 5);
        g.setColor(Color.WHITE);
        int[] xp = {-4, 4, 0};
        int[] yp = {-12, -12, -12 - hornLen};
        g.fillPolygon(xp, yp, 3);
    }

    g.setTransform(old);

    
    
    
    ///
  // Нахождение среднего арифметического
//double meanValue = (dna.aggression + dna.vitality + dna.speed + dna.collectRadius) / 4.0;



    double aggression = (dna.aggression*30)/300;
    double vitality = (dna.vitality*600)/300;
    double speed = (dna.speed*60)/300;
    double collectRadius = (dna.visionRange*2)/300;
    //System.out.println(aggression+"  "+vitality+"  "+speed+"  "+collectRadius);
// Старое состояние характеристик
   

   
  // --- 3. ИНДИКАТОР ЭНЕРГИИ ---
    g.setColor(new Color(0,0,0,100));
    g.fillRect((int)x - 12, (int)y - 30, 24, 4);
    g.setColor(Color.GREEN);
    g.fillRect((int)x - 12, (int)y - 30, (int)(24 * (energy/maxEnergy)), 4);
    
    
// Индикатор агрессии
g.setColor(new Color(0,0,0,100));
g.fillRect((int)x - 12, (int)y - 49, 24, 2); // Серый фон длина полоски
g.setColor(Color.RED);
g.fillRect((int)x - 12, (int)y - 49, (int)aggression*6, 2); //длина цвета индикатора

// Индикатор защиты
g.setColor(new Color(0,0,0,100));
g.fillRect((int)x - 12, (int)y - 46, 24, 2); // Серый фон длина полоски
g.setColor(Color.ORANGE);
g.fillRect((int)x - 12, (int)y - 46, (int)vitality*6, 2); //длина цвета индикатора

// Индикатор скорости
g.setColor(new Color(0,0,0,100));
g.fillRect((int)x - 12, (int)y - 43, 24, 2); // Серый фон длина полоски
g.setColor(Color.BLUE);
g.fillRect((int)x - 12, (int)y - 43, (int)speed*6, 2); //длина цвета индикатора

// Индикатор сбора
g.setColor(new Color(0,0,0,100));
g.fillRect((int)x - 12, (int)y - 40, 24, 2); // Серый фон длина полоски
g.setColor(Color.yellow);
g.fillRect((int)x - 12, (int)y - 40, (int)collectRadius*6, 2); ///длина цвета индикатора

   //System.out.println(" "+(int)shiftCollection+"  "+(int)shiftSpeed+"  "+(int)shiftVitality+"  "+(int)shiftAggression);
   
   
}
   
   
    
   
  
}

