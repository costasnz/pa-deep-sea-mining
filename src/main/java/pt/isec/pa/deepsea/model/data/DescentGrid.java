package pt.isec.pa.deepsea.model.data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Represents the descent/ascent trench grid for a specific surface position.
 * Contains lateral rocks (generated once at construction) and obstacles
 * (marine animals, streams) that are regenerated each launch.
 */
public class DescentGrid implements Serializable {
    private final int rows;
    private final int cols;
    private final IGridElement[][] grid;
    private final List<Obstacle> obstacles;
    private final Random random;

    public DescentGrid(){
        this.rows = IGameConstants.DESCENT_ROWS;
        this.cols = IGameConstants.DESCENT_COLS;
        this.grid = new IGridElement[rows][cols];
        this.obstacles = new ArrayList<>();
        this.random = new Random();

        if(IGameConstants.DEFENSE_MODE){
            generateDefenseMode();
        } else {
            generateRocks();
        }
    }

    public int getRows(){
        return rows;
    }

    public int getCols(){
        return cols;
    }

    /**
     * Returns the element at the given position, or null if out of bounds or empty.
     */
    public IGridElement getElementat(int row, int col){
        if(row < 0 || row >= rows || col < 0 || col >= cols) return null;
        return grid[row][col];
    }

    public boolean isRock(int row, int col){
        if(row < 0 || row >= rows || col < 0 || col >= cols) return false;
        return grid[row][col] instanceof Rock;
    }

    public List<Obstacle> getObstacles(){
        return obstacles;
    }

    private void generateRocks(){
        int maxRocksPerRow = cols / 2;

        int leftCount = random.nextInt(3) + 1;
        int rightCount = random.nextInt(3) + 1;

        if (leftCount + rightCount > maxRocksPerRow){
            rightCount = maxRocksPerRow - leftCount;
            if (rightCount < 1){
                rightCount = 1;
                leftCount = maxRocksPerRow - 1;
            }
        }

        for(int row = 0; row < rows; row++){
            if (row > 0){

                int deltaLeft = random.nextInt(3) - 1;
                int deltaRight = random.nextInt(3) - 1;

                int newLeft = leftCount + deltaLeft;
                int newRight = rightCount + deltaRight;

                if (newLeft < 1) newLeft = 1;
                if (newRight < 1) newRight = 1;

                if(newLeft + newRight > maxRocksPerRow){
                    if (deltaLeft > 0 && deltaRight > 0){
                        newRight = maxRocksPerRow - newLeft;
                        if(newRight < 1){
                            newRight = 1;
                            newLeft = maxRocksPerRow - 1;
                        }
                    } else if (deltaLeft > 0) {
                        newLeft = maxRocksPerRow - newRight;
                    } else {
                        newRight = maxRocksPerRow - newLeft;
                    }
                }

                leftCount = newLeft;
                rightCount = newRight;
            }

            for(int col = 0; col < leftCount; col++){
                grid[row][col] = new Rock();
            }

            for(int col = cols - rightCount; col < cols; col++){
                grid[row][col] = new Rock();
            }
        }
    }

    /**
     * Regenerates obstacles on water cells. Uses random retry to find empty
     * positions instead of building a temporary list of all water cells.
     */
    public void generateObstacles() {
        for (Obstacle obs : obstacles) {
            grid[obs.getRow()][obs.getCol()] = null;
        }
        obstacles.clear();

        int target = random.nextInt(IGameConstants.MAX_OBSTACLES) + 1;
        int placed = 0;
        int attempts = 0;
        int maxAttempts = rows * cols * 3;

        while (placed < target && attempts < maxAttempts) {
            int r = random.nextInt(rows);
            int c = random.nextInt(cols);
            attempts++;

            if (grid[r][c] != null) continue;

            Obstacle obs = random.nextBoolean()
                    ? new MarineAnimal(r, c)
                    : new Stream(r, c);

            grid[r][c] = obs;
            obstacles.add(obs);
            placed++;
        }
    }

    private void generateDefenseMode(){
        for(int row = 0; row < rows; row++){
            grid[row][0] = new Rock();
            grid[row][cols - 1] = new Rock();
        }

        int centerCol = cols / 2;
        int animalRow = rows / 3;
        int currentRow = (rows * 2) / 3;

        MarineAnimal animal = new MarineAnimal(animalRow, centerCol);
        Stream stream = new Stream(currentRow, centerCol);

        grid[animalRow][centerCol] = animal;
        grid[currentRow][centerCol] = stream;

        obstacles.add(animal);
        obstacles.add(stream);
    }
}
