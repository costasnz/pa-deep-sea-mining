package pt.isec.pa.deepsea.model.data;

public interface IGameConstants {
    int SURFACE_ROWS = 30;
    int SURFACE_COLS = 15;
    int DESCENT_ROWS = 20;
    int DESCENT_COLS = 10;
    int SEAFLOOR_ROWS = 10;
    int SEAFLOOR_COLS = 10;
    int NUM_ARTIFACTS = 5;
    int MAX_OBSTACLES = 8;
    int MAX_MONSTERS = 5;
    boolean DEFENSE_MODE = false;
    int OBSTACLE_START_ID = 1001;
    int PUZZLE_MAX_MOVES = 60;


    int SHIP_INITIAL_FUEL = 1000;
    int NUM_DRONES = 3;

    int DRONE_INITIAL_FUEL = 200;
    int DRONE_MAX_FUEL = 200;
    int DRONE_MAX_HULL = 100;
    int DRONE_REPAIR_FUEL_COST = 50;

    int UPGRADE_FUEL_BONUS = 50;
    int UPGRADE_HULL_BONUS = 25;
    int UPGRADE_FUEL_COST_MINERALS = 5;
    int UPGRADE_HULL_COST_MINERALS = 5;

    int FUEL_MOVE_SHIP = 5;
    int FUEL_MOVE_DRONE = 2;
    int FUEL_MOVE_DRONE_CURRENT = 4;
    int FUEL_COLLECT_MINERAL_PCT = 1;
    String LOG_FILENAME = "deepsea_log.txt";
    /** Ficheiro de texto persistente com a lista dos últimos jogos (Open recent). */
    String RECENT_FILENAME = "deepsea_recent.txt";
}