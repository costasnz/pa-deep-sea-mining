package pt.isec.pa.deepsea.ui;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;
import pt.isec.pa.deepsea.model.DeepSeaManager;
import pt.isec.pa.deepsea.model.data.Direction;
import pt.isec.pa.deepsea.model.state.DeepSeaState;

/**
 * Canvas responsável pela apresentação do puzzle 15-peças.
 */
public class PuzzleCanvas extends Canvas {

    private final DeepSeaManager manager;

    public PuzzleCanvas(DeepSeaManager manager) {
        super(800, 600);
        this.manager = manager;
        setFocusTraversable(true);
        registerHandlers();
        update();
    }

    private void registerHandlers() {
        manager.addPropertyChangeListener(DeepSeaManager.PROP_STATE, _ -> update());
        setOnKeyPressed(this::handleKey);
        setOnMouseClicked(this::handleMouse);
    }

    private void handleKey(KeyEvent e) {
        if (manager.getState() != DeepSeaState.PUZZLE) return;
        Direction dir = switch (e.getCode()) {
            case UP, W    -> Direction.UP;
            case DOWN, S  -> Direction.DOWN;
            case LEFT, A  -> Direction.LEFT;
            case RIGHT, D -> Direction.RIGHT;
            default       -> null;
        };
        if (dir != null) manager.slidePuzzle(dir);
    }

    private void handleMouse(MouseEvent e) {
        requestFocus();
        if (manager.getState() != DeepSeaState.PUZZLE) return;

        double boardSize = Math.min(getWidth(), getHeight()) * 0.7;
        double startX = (getWidth() - boardSize) / 2;
        double startY = (getHeight() - boardSize) / 2;
        double cellSize = boardSize / 4;

        int c = (int) ((e.getX() - startX) / cellSize);
        int r = (int) ((e.getY() - startY) / cellSize);
        if (r < 0 || r >= 4 || c < 0 || c >= 4) return;

        int er = manager.getPuzzleEmptyRow();
        int ec = manager.getPuzzleEmptyCol();

        if (r == er - 1 && c == ec)      manager.slidePuzzle(Direction.UP);
        else if (r == er + 1 && c == ec) manager.slidePuzzle(Direction.DOWN);
        else if (r == er && c == ec - 1) manager.slidePuzzle(Direction.LEFT);
        else if (r == er && c == ec + 1) manager.slidePuzzle(Direction.RIGHT);
    }

    public void updateSize(double newWidth, double newHeight) {
        setWidth(newWidth);
        setHeight(newHeight);
        update();
    }

    private void update() {
        setVisible(manager.getState() == DeepSeaState.PUZZLE);
        if (!isVisible()) return;

        GraphicsContext gc = getGraphicsContext2D();
        gc.clearRect(0, 0, getWidth(), getHeight());

        gc.setFill(Color.rgb(10, 10, 40));
        gc.fillRect(0, 0, getWidth(), getHeight());

        gc.setFill(Color.CYAN);
        gc.setFont(Font.font("Arial", 28));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText("PUZZLE DO ARTEFACTO", getWidth() / 2, 50);

        int movesLeft = manager.getPuzzleMovesLeft();
        gc.setFill(movesLeft <= 5 ? Color.RED : Color.WHITE);
        gc.setFont(Font.font("Arial", 20));
        gc.fillText("Movimentos restantes: " + movesLeft, getWidth() / 2, 85);

        double boardSize = Math.min(getWidth(), getHeight()) * 0.7;
        double startX = (getWidth() - boardSize) / 2;
        double startY = (getHeight() - boardSize) / 2;
        double cellSize = boardSize / 4;

        int[][] board = manager.getPuzzleBoard();

        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 4; c++) {
                double x = startX + c * cellSize;
                double y = startY + r * cellSize;
                int val = board[r][c];

                if (val == 0) {
                    gc.setFill(Color.rgb(20, 20, 60));
                    gc.fillRoundRect(x + 2, y + 2, cellSize - 4, cellSize - 4, 12, 12);
                } else {
                    boolean correct = (val == r * 4 + c + 1);
                    gc.setFill(correct ? Color.rgb(0, 150, 80) : Color.rgb(0, 90, 180));
                    gc.fillRoundRect(x + 2, y + 2, cellSize - 4, cellSize - 4, 12, 12);
                    gc.setFill(Color.WHITE);
                    gc.setFont(Font.font("Arial Bold", cellSize * 0.45));
                    gc.setTextAlign(TextAlignment.CENTER);
                    gc.fillText(String.valueOf(val),
                            x + cellSize / 2,
                            y + cellSize / 2 + cellSize * 0.15);
                }

                gc.setStroke(Color.rgb(0, 150, 255));
                gc.setLineWidth(1.5);
                gc.strokeRoundRect(x + 2, y + 2, cellSize - 4, cellSize - 4, 12, 12);
            }
        }

        gc.setFill(Color.LIGHTGRAY);
        gc.setFont(Font.font("Arial", 14));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText("WASD/Setas/Rato para deslizar peças",
                getWidth() / 2, getHeight() - 20);
    }
}
