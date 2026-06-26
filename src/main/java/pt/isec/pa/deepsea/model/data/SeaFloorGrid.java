package pt.isec.pa.deepsea.model.data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Represents the sea floor grid for a specific surface position.
 * Implements fog-of-war: cells start unvisited (dark) and are
 * revealed when the drone visits them.
 * Contains minerals, artifacts, and monsters.
 */
public class SeaFloorGrid implements Serializable {
    private final int rows;
    private final int cols;
    private final IGridElement[][] grid;
    private final boolean[][] visited;
    private final List<Monster> monsters;
    private final Random random;


    public SeaFloorGrid(){
        this.rows = IGameConstants.SEAFLOOR_ROWS;
        this.cols = IGameConstants.SEAFLOOR_COLS;
        this.grid = new IGridElement[rows][cols];
        this.visited = new boolean[rows][cols];
        this.monsters = new ArrayList<>();
        this.random = new Random();
    }
    public void removeElement(int row, int col) {
        if (row >= 0 && row < rows && col >= 0 && col < cols) {
            grid[row][col] = null;
        }
    }


    public int getRows(){
        return rows;
    }

    public int getCols(){
        return cols;
    }

    public boolean isVisited(int row, int col){
        if (row < 0 || row >= rows || col < 0 || col >= cols){
            return false;
        }
        return visited[row][col];
    }

    public IGridElement getElementAt(int row, int col){
        if(row < 0 || row >= rows || col < 0 || col >= cols){
            return null;
        }
        return grid[row][col];
    }

    public List<Monster> getMonsters(){
        return monsters;
    }


    public void reveal(int row, int col){
        if ( row >= 0 && row < rows && col >= 0 && col < cols){
            visited[row][col] = true;
        }
    }

    public void placeArtifacts(List<Artifact> artifacs){
        for(Artifact a : artifacs){
            int r = a.getSeaFloorRow();
            int c = a.getSeaFloorCol();
            if ( r >= 0 && r < rows && c >= 0 && c < cols){
                grid[r][c] = a;
            }
        }
    }

    /**
     * Randomly places minerals on empty cells using random retry.
     */
    public void placeMinerals(){
        int target = random.nextInt(4) + 3;
        int placed = 0;
        int attempts = 0;
        int maxAttempts = rows * cols * 3;

        while (placed < target && attempts < maxAttempts) {
            int r = random.nextInt(rows);
            int c = random.nextInt(cols);
            attempts++;

            if (grid[r][c] != null) continue;

            int quantity = random.nextInt(5) + 1;
            grid[r][c] = new Mineral(r, c, quantity);
            placed++;
        }
    }

    /**
     * Places a single mineral with a specific quantity at a given position.
     * Used when redepositing resources from a lost drone.
     * @return true if placed, false if position is invalid or occupied
     */
    public boolean placeMineral(int row, int col, int quantity) {
        if (row < 0 || row >= rows || col < 0 || col >= cols) return false;
        if (grid[row][col] != null) return false;
        if (quantity <= 0) return false;
        grid[row][col] = new Mineral(row, col, quantity);
        return true;
    }

    /**
     * Regenerates monsters on unvisited empty cells using random retry.
     */
    public void generateMonsters(){
        for(Monster m : monsters){
            grid[m.getRow()][m.getCol()] = null;
        }
        monsters.clear();

        int target = random.nextInt(IGameConstants.MAX_MONSTERS) + 1;
        int placed = 0;
        int attempts = 0;
        int maxAttempts = rows * cols * 3;

        while (placed < target && attempts < maxAttempts) {
            int r = random.nextInt(rows);
            int c = random.nextInt(cols);
            attempts++;

            if (visited[r][c]) continue;
            if (grid[r][c] != null) continue;

            Monster m = new Monster(r, c);
            grid[r][c] = m;
            monsters.add(m);
            placed++;
        }
    }


    public void resetVisibility(){
        for(int r = 0; r < rows; r++){
            for(int c = 0; c < cols; c++){
                visited[r][c] = false;
            }
        }
    }

    public void generateDefenseMode(){
        for(int r = 0; r < rows; r++){
            for(int c = 0; c < cols; c++){
                visited[r][c] = true;
            }
        }

        Monster m = new Monster(1, 1);
        grid[1][1] = m;
        monsters.add(m);

        grid[2][3] = new Mineral(2, 3, 1);
        grid[rows - 2][cols - 3] = new Mineral(rows - 2, cols - 3, 5);
    }
}
