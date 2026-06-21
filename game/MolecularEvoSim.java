/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.yourgame.evolution.game;
import static com.yourgame.evolution.config.EvolutionConfig.*; 
import com.yourgame.evolution.core.Cell;
import com.yourgame.evolution.core.DNA;
import com.yourgame.evolution.core.Molecule;
import com.yourgame.evolution.config.EvolutionConfig; // Импортируем настройки
import com.yourgame.evolution.ui.GodModePanel; // Ваш UI класс

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Random;

/**
 * Основной класс игры, отвечающий за игровую петлю, отрисовку и ввод.
 */
public class MolecularEvoSim extends JPanel {
 private boolean isUpgraded = false; // Флаг, определяющий состояние "апгрейда"

    private int totalDeaths = 0;
    private int maxGeneration = 1;
    
    private final ArrayList<Cell> cells = new ArrayList<>();
   private final ArrayList<Molecule> molecules = new ArrayList<>();
    private Cell playerCell;
    private final Random random = new Random();
    private final boolean[] keys = new boolean[256]; // Состояние клавиш

    // --- Ссылки на UI элементы ---
    private GodModePanel godModePanel; // Панель настроек
    private JButton restartButton;     // Кнопка рестарта

    public MolecularEvoSim() {
        setFocusable(true);
        addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) { if(e.getKeyCode() < 256) keys[e.getKeyCode()] = true; handlePlayerInput(e); }
            public void keyReleased(KeyEvent e) { if(e.getKeyCode() < 256) keys[e.getKeyCode()] = false; }
        });
        // Запускаем игровую петлю
        new Timer(30, e -> {
            updateLogic();
            repaint();
        }).start();
    }

    /**
     * Инициализирует симуляцию: создает игрока, ботов, очищает мир.
     */
    public void initSimulation() {
        synchronized (cells) {
            cells.clear();
            molecules.clear();
            
            // Создаем игрока
            DNA playerDNA = new DNA();
            // Можно здесь добавить начальные настройки игрока, если они отличаются
            playerCell = new Cell(EvolutionConfig.SCREEN_WIDTH / 2, EvolutionConfig.SCREEN_HEIGHT / 2, playerDNA, EvolutionConfig.PLAYER_START_ENERGY);
            cells.add(playerCell);
            
            // Создаем ботов
            for (int i = 0; i < EvolutionConfig.INITIAL_CELLS; i++) {
                DNA botDNA = new DNA();
                // Можно добавить мутации или разные стартовые параметры для ботов
                Cell bot = new Cell(random.nextInt(EvolutionConfig.SCREEN_WIDTH), random.nextInt(EvolutionConfig.SCREEN_HEIGHT), botDNA);
                cells.add(bot);
            }     
        }
    }

    
    private void handlePlayerInput(KeyEvent e) {
        // --- Управление движением ---
        // (Передаем нажатые клавиши в класс игрока для обработки)
        
        // --- Эволюция (Выбор гена) ---
        if (playerCell != null && playerCell.canReproduce()) {
            int trait = -1;
            if (e.getKeyCode() == KeyEvent.VK_1) trait = 0; // Красный
            if (e.getKeyCode() == KeyEvent.VK_2) trait = 1; // Зеленый
            if (e.getKeyCode() == KeyEvent.VK_3) trait = 2; // Синий
            if (e.getKeyCode() == KeyEvent.VK_4) trait = 3; // Желтый
            if (e.getKeyCode() == KeyEvent.VK_5) trait = 4; // Желтый
            if (trait != -1) {
                synchronized (cells) {
                    Cell nextPlayer = playerCell.reproduceManual(trait); // Создаем потомка
                    spawnCorpse(playerCell); // Старая клетка распадается
                    cells.remove(playerCell); // Удаляем старого игрока
                    playerCell = nextPlayer;  // Назначаем нового игроком
                    cells.add(playerCell);    // Добавляем нового в мир
                }
            }
        }
    }

    /**
     * Основной цикл обновления состояния мира.
     */
    private void updateLogic() {
        synchronized (cells) {
            // --- Спавн еды ---
            for (int i = 0; i < EvolutionConfig.FOOD_SPAWN_RATE; i++) {
                int type = random.nextInt(5);
                molecules.add(new Molecule(random.nextInt(EvolutionConfig.SCREEN_WIDTH), -50, type)); // Появляется за экраном
                
            }

            // --- Движение и удаление старой еды ---
          Iterator<Molecule> it = molecules.iterator();
            while (it.hasNext()) {
                  Molecule mol = it.next();
                            mol.moveDown();                     // Перемещение молекулы вниз
             if (mol.isBelowScreenBottom()) {    // Проверка нахождения за пределами экрана
            it.remove();                    // Безопасное удаление молекулы
    }
}

            // --- Обновление клеток ---
            Iterator<Cell> cIt = cells.iterator();
            ArrayList<Cell> offspring = new ArrayList<>(); // Список для новых клеток (потомков)
            
            while (cIt.hasNext()) {
                Cell c = cIt.next();
                
                // Обрабатываем движение игрока (если он существует)
                if (c == playerCell) updatePlayerMovement();
                
                c.update(molecules, cells); // Обновляем состояние клетки (энергия, позиция, еда)

                // Удаляем мертвые клетки
                if (c.energy <= 0) {
                     totalDeaths++; // Считаем смерть
                    com.yourgame.evolution.audio.SoundGenerator.playExplosion();
                    
                    spawnCorpse(c); // Оставляем труп с едой
                    if (c == playerCell) playerCell = null; // Если умер игрок
                    cIt.remove();
                } 
                // Автоматическое размножение ботов
                else if (c != playerCell && c.canReproduce()) {
                    offspring.add(c.reproduce());
                }
            }
            cells.addAll(offspring); // Добавляем новых потомков в мир
        }
    }
    public String getBestCellStats() {
        if (cells.isEmpty()) return "Нет данных";
        
        Cell best = cells.get(0);
        for (Cell c : cells) {
            if (c.age > best.age) best = c;
        }

        // Определяем его лучший навык для вывода
        String trait = "Универсал";
        int maxR = 0;
        for(int i=0; i<5; i++) {
            if(best.dna.recipe[i] > best.dna.recipe[maxR]) maxR = i;
        }
        switch(maxR) {
            case 0: trait = "Агрессор"; break;
            case 1: trait = "Живучий"; break;
            case 2: trait = "Бегун"; break;
            case 3: trait = "Сборщик"; break;
            case 4: trait = "Зрячий"; break;
        }

        return String.format("Возраст: %d | Ген: %s | Пок: %d", 
                best.age / 60, trait, best.dna.generation); 
                // делим возраст на 60, чтобы получить "секунды" жизни
    }

    /**
     * Обновляет позицию клетки игрока на основе нажатых клавиш.
     */
    private void updatePlayerMovement() {
        if (playerCell == null) return;
        double moveSpeed = playerCell.dna.speed; // Скорость игрока берется из его ДНК
        
        // Плавное управление (используем буфер клавиш)
        if (keys[KeyEvent.VK_UP] || keys[KeyEvent.VK_W]) playerCell.y -= moveSpeed;
        if (keys[KeyEvent.VK_DOWN] || keys[KeyEvent.VK_S]) playerCell.y += moveSpeed;
        if (keys[KeyEvent.VK_LEFT] || keys[KeyEvent.VK_A]) playerCell.x -= moveSpeed;
        if (keys[KeyEvent.VK_RIGHT] || keys[KeyEvent.VK_D]) playerCell.x += moveSpeed;
    }

    /**
     * Создает "труп" из погибшей клетки, разбрасывая молекулы.
     * @param c Погибшая клетка.
     */
    private void spawnCorpse(Cell c) {
        for (int i = 0; i < 4; i++) {
            // Сколько молекул выпадет: половина от рецепта + половина от того, что было накоплено
            int toDrop = (int)((c.dna.recipe[i] + c.inventory[i]) * EvolutionConfig.CORPSE_DROP_PERCENT);
            for (int j = 0; j < toDrop; j++) {
                double rx = c.x + (random.nextDouble() * EvolutionConfig.CORPSE_DROP_RANGE - EvolutionConfig.CORPSE_DROP_RANGE / 2);
                double ry = c.y + (random.nextDouble() * EvolutionConfig.CORPSE_DROP_RANGE - EvolutionConfig.CORPSE_DROP_RANGE / 2);
                molecules.add(new Molecule(rx, ry, i));
            }
        }
    }
    
    
  
    

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // --- ВИЗУАЛЬНЫЙ ГРАДИЕНТ ФОНА (Вертикальный: Опасно-Безопасно-Опасно) ---
        // Используем настройки из EvolutionConfig
        double[] fractions = {0.0f, EvolutionConfig.SAFE_ZONE_Y, 1.0f};
        Color[] colors = {
            new Color(100, 20, 20),  // Верх (опасно)
            new Color(10, 20, 40),   // Середина (безопасно)
            new Color(100, 20, 20)   // Низ (опасно)
        };
       
         LinearGradientPaint bg = new LinearGradientPaint(0, 0, 0, EvolutionConfig.SCREEN_HEIGHT,
             new float[]{0.0f, 1.0f},
             new Color[]{new Color(100, 20, 20), new Color(10, 20, 40)});
        
        g2d.setPaint(bg);
        g2d.fillRect(0, 0, getWidth(), getHeight());

        // --- Отрисовка объектов ---
        synchronized (cells) {
            for (Molecule m : molecules) m.draw(g2d);
            for (Cell c : cells) c.draw(g2d);
            
            // Подсветка клетки игрока
            if (playerCell != null) {
                g2d.setColor(new Color(255, 255, 255, 150)); // Белый полупрозрачный контур
                g2d.setStroke(new BasicStroke(2));
                g2d.drawOval((int)playerCell.x - 30, (int)playerCell.y - 30, 60, 60);
            }
        }
    
         
       
        drawHUD(g2d); // Отрисовка HUD
    }
    
    

    /**
     * Отрисовывает HUD (информацию на экране).
     * @param g Объект Graphics2D.
     */
    private void drawHUD(Graphics2D g) {
        // Фон для HUD
        g.setColor(new Color(0, 0, 0, 180));
        g.fillRect(10, 10, 250, 140);
        
        g.setColor(Color.WHITE);
        if (playerCell != null) {
            g.drawString("ПОКОЛЕНИЕ: " + playerCell.dna.generation, 20, 30);
            // Отображение рецепта и собранных молекул
            g.drawString("1.СИЛА (Кр): " + playerCell.inventory[0] + "/" + playerCell.dna.recipe[0], 20, 50);
            g.drawString("2.ЖИЗНЬ (Зл): " + playerCell.inventory[1] + "/" + playerCell.dna.recipe[1], 20, 65);
            g.drawString("3.СКОР (Сн): " + playerCell.inventory[2] + "/" + playerCell.dna.recipe[2], 20, 80);
            g.drawString("4.СБОР (Жл): " + playerCell.inventory[3] + "/" + playerCell.dna.recipe[3], 20, 95);
            g.drawString("5.ЗРЕНИЕ (Бел): " + playerCell.inventory[4] + "/" + playerCell.dna.recipe[4], 20, 110);
            // Сообщение о готовности к эволюции
            
            
            
            if (playerCell.canReproduce()) {
                g.setColor(Color.green);
                g.drawString("ЭВОЛЮЦИЯ ГОТОВА (1-5)!", 20, 125);
            }
        } else {
            // Сообщение о гибели игрока
            g.setColor(Color.RED);
            g.setFont(new Font("Arial", Font.BOLD, 20));
            g.drawString("ВЫ ПОГИБЛИ!", 20, 30);
            g.drawString("НАЖМИТЕ РЕСТАРТ", 20, 55);
            g.drawString("ИЛИ НАБЛЮДАЙТЕ", 20, 75);
        }
        
       
    }
    
    
    
    

    // --- Сеттеры для UI ---
    public void setGodModePanel(GodModePanel panel) {
        this.godModePanel = panel;
        // Здесь можно было бы привязать слушателей к кнопкам панели,
        // но для простоты сделаем это в main.
    }

    public void setRestartButton(JButton button) {//кнопка рестарта
        
        this.restartButton = button;
        restartButton.addActionListener(e -> {
            ///////////////
            cells.clear();             // Очистка списка клеток
            molecules.clear();         // Очистка списка молекул
            initSimulation(); 
            godModePanel.applySettings();
            
            ///////////////
            
            // При нажатии рестарта применяем настройки и перезапускаем симуляцию
            if (godModePanel != null) {
                 // Применяем настройки из полей ввода
            }
            
            playerCell.energy = EvolutionConfig.PLAYER_START_ENERGY; // Восстанавливаем энергию игрока
            playerCell.inventory = new int[5]; // Очищаем инвентарь игрока
            // Важно: Нужно сбросить состояние клавиш, чтобы игрок не двигался сразу после рестарта
            for(int i = 0; i < keys.length; i++) keys[i] = false;
            requestFocusInWindow(); // Передаем фокус на панель игры
        });
    }
    
    
    // --- Геттеры для доступа к данным (для UI) ---
      public int getTotalDeaths() { return totalDeaths; }
    public int getMaxGeneration() { return maxGeneration; }
    
    // Не забудьте обновлять maxGeneration в методе, где рождаются клетки!
    public void spawnChild(Cell child) {
        if (child.dna.generation > maxGeneration) maxGeneration = child.dna.generation;
        cells.add(child);
    }
    public Cell getPlayerCell() { return playerCell; }
    public DNA getPlayerDNA() { return playerCell != null ? playerCell.dna : null; }
    public int getCellsCount() { return cells.size(); }
    public int getMoleculesCount() { return molecules.size(); } 
    
    
}
