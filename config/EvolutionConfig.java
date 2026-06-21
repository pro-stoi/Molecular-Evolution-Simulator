
package com.yourgame.evolution.config;

public class EvolutionConfig {
 // --- 1. ОКНО И ГРАФИКА ---
    public static int SCREEN_WIDTH = 1200;
    public static int SCREEN_HEIGHT = 800;
    public static final int CELL_DRAW_SIZE = 5; // Радиус отрисовки клетки

    // --- 2. МИР И ФИЗИКА ---
    public static int INITIAL_CELLS = 3;         // Сколько ботов спавнится в начале
    public static double GRAVITY = 1.5;          // Сила гравитации
    public static double DIFFICULTY = 3.0;       // Сложность (влияет на расход энергии)
    public static double SAFE_ZONE_Y = 0.8;      // Центр безопасной зоны (от 0 до 1)
    public static double SAFE_ZONE_HEIGHT = 0.3; // Ширина безопасной зоны

    // --- 3. ЕДА (МОЛЕКУЛЫ) И ТРУПЫ ---
    public static int FOOD_SPAWN_RATE = 2;       // Скорость появления еды
    public static double FOOD_FALL_SPEED = 2.0;  // Общая скорость падения еды
    public static final double[] MOLECULE_FALL_SPEED_MULTIPLIERS = {1.8, 1.2, 1.5, 1.2,1.0}; // Скорость по типам (Кр, Зл, Сн, Жл,Бел)
    public static double CORPSE_DROP_PERCENT = 0.2; // Какой % еды выпадает из трупа (0.6 = 60%)
    public static double CORPSE_DROP_RANGE = 200.0;  // Радиус разброса еды из трупа

    // --- 4. ПАРАМЕТРЫ ИГРОКА ---
    
    public static double PLAYER_REPRODUCE_COST_ENERGY = 100.0; // Затрата энергии на размножение игрока

    // --- 5. ПАРАМЕТРЫ БОТОВ ---
    public static double BOT_START_ENERGY_MULTIPLIER = 0.2;  // Энергия бота при рождении
    public static double BOT_REPRODUCE_COST_ENERGY = 120.0;  // Затрата энергии на размножение бота

    // --- 6. РАСХОД ЭНЕРГИИ (ЭКОНОМИКА) ---
    public static double ENERGY_BASE_DRAIN = 0.06;     // Базовый расход за тик жизни
    public static double ENERGY_SPEED_COST = 0.02;     // Цена за единицу скорости
    public static double ENERGY_RADIUS_COST = 0.001;   // Цена за радиус сбора
    public static double ENERGY_ZONE_PENALTY = 0.01;   // Штраф за нахождение вне зоны
// --- ПАРАМЕТРЫ ИСТОЩЕНИЯ РОДИТЕЛЯ (ФИКСИРОВАННЫЕ ЗНАЧЕНИЯ) ---
    public static int PARENT_RECIPE_LOSS = 1;        // Сколько уровней прокачки (из recipe) теряет родитель
    public static double PARENT_SPEED_LOSS = 0.0;    // Сколько единиц скорости теряет родитель
    public static double PARENT_AGGR_LOSS = 0;       // Сколько агрессии теряет
    public static double PARENT_VITALITY_LOSS = 0.0; // Сколько живучести
    public static double PARENT_RADIUS_LOSS = 0;     // Сколько радиуса сбора
    
    
    // --- 7. МУТАЦИИ И БОНУСЫ ---
    public static double MUTATION_CHANCE = 0.5;       // Шанс мутации (0.05 = 5%)
    public static double MUTATION_STRENGTH = 0.5;     // Сила мутации
    public static int INITIAL_BREEDING_RATE=10;//начальная стоимость ресурсов размножения
    public static double RECIPE_UPGRADE_STEP=2;//сила с которой прибавляется лучший навык при мутации
    public static double PARENT_TRAIT_LOSS_FACTOR = 0.5;// Какой лучшей характеристики отнимает потомок 
    
    
// --- ПАРАМЕТРЫ НОВОГО ГЕНА (ЗРЕНИЕ) ---

public static double VISION_BOOST = 50.0;           // Бонус к зрению при выборе белого гена
public static double ENERGY_VISION_COST = 0.0005;   // Зрение стоит энергии (чем больше видишь, тем больше тратишь)

// ---ДОБАВЛЕНИЕ БОНУСОВ ПРОКАЧКИ---
public static double BONUS_SPEED =  10;       // бонус скорости
//public static double BONUS_VISION_RANGE =   // бонус обзора
public static double BONUS_COLLECTION =  20;  // бонус сбора
public static double BONUS_PROTECTION =  2;   // бонус защиты
public static double BONUS_AGGRESSION =  10;  // бонус агрессии


//---НАЧАЛЬНЫЕ ЗНАЧЕНИЯ ХАРАКТЕРИСТИК---
public static double PLAYER_START_ENERGY = 250.0;   //начальная энергия при запуске
public static double TRAIT_BOOST_COMMON = 10.0;     // начальная агрессия
public static double TRAIT_BOOST_SPEED = 5.0;       // начальная скорость
public static double TRAIT_BOOST_RADIUS = 30.0;     // начальный радиусу сбора
public static double TRAIT_BOOST_VITALITY = 0.5;    // начальная защита
// public static double TRAIT_BOOST_ENERGY = 10.0;  // Бонус к макс. энергии
public static final double HUNTING_RADIUS=200;      // начальный радиус поиска цели агрессор
public static double INITIAL_VISION_RANGE = 150.0;  //начальны радиус поиска еды
}
