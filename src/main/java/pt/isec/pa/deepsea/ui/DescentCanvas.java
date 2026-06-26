package pt.isec.pa.deepsea.ui;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import pt.isec.pa.deepsea.model.DeepSeaManager;
import pt.isec.pa.deepsea.model.data.Direction;
import pt.isec.pa.deepsea.model.data.IGameConstants;
import pt.isec.pa.deepsea.model.state.DeepSeaState;
import pt.isec.pa.deepsea.ui.res.ImageManager;

/**
 * Canvas que apresenta a grelha de descida/subida do drone através do fosso.
 */
public class DescentCanvas extends Canvas {

    private static final int ROWS = IGameConstants.DESCENT_ROWS;
    private static final int COLS = IGameConstants.DESCENT_COLS;

    private final DeepSeaManager manager;

    public DescentCanvas(DeepSeaManager manager) {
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
        DeepSeaState state = manager.getState();
        if (state != DeepSeaState.DESCENT && state != DeepSeaState.ASCENT) return;
        switch (e.getCode()) {
            case UP, W    -> manager.moveDrone(Direction.UP);
            case DOWN, S  -> manager.moveDrone(Direction.DOWN);
            case LEFT, A  -> manager.moveDrone(Direction.LEFT);
            case RIGHT, D -> manager.moveDrone(Direction.RIGHT);
        }
    }

    private void handleMouse(MouseEvent e) {
        requestFocus();
        DeepSeaState state = manager.getState();
        if (state != DeepSeaState.DESCENT && state != DeepSeaState.ASCENT) return;

        int targetCol = (int) (e.getX() / (getWidth() / COLS));
        int targetRow = (int) (e.getY() / (getHeight() / ROWS));
        Direction dir = stepToward(manager.getDroneRow(), manager.getDroneCol(), targetRow, targetCol);
        if (dir != null) manager.moveDrone(dir);
    }

    private static Direction stepToward(int fromR, int fromC, int toR, int toC) {
        int dr = toR - fromR;
        int dc = toC - fromC;
        if (dr == 0 && dc == 0) return null;
        if (Math.abs(dr) >= Math.abs(dc))
            return dr < 0 ? Direction.UP : Direction.DOWN;
        return dc < 0 ? Direction.LEFT : Direction.RIGHT;
    }

    public void updateSize(double newWidth, double newHeight) {
        setWidth(newWidth);
        setHeight(newHeight);
        update();
    }

    private void update() {
        DeepSeaState state = manager.getState();
        boolean visible = (state == DeepSeaState.DESCENT || state == DeepSeaState.ASCENT);
        setVisible(visible);
        if (!visible) return;

        GraphicsContext gc = getGraphicsContext2D();
        double w = getWidth();
        double h = getHeight();
        gc.clearRect(0, 0, w, h);
        double cellW = w / COLS;
        double cellH = h / ROWS;

        gc.setFill(Color.rgb(5, 15, 40));
        gc.fillRect(0, 0, w, h);

        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                double x = c * cellW;
                double y = r * cellH;
                String element = manager.getDescentElementType(r, c);

                if ("ROCK".equals(element)) {
                    Image rockImg = ImageManager.getImage("rock");
                    if (rockImg != null) gc.drawImage(rockImg, x, y, cellW, cellH);
                    else { gc.setFill(Color.rgb(80, 60, 40)); gc.fillRect(x, y, cellW, cellH); }
                } else if ("ANIMAL".equals(element)) {
                    Image animalImg = ImageManager.getImage("animal");
                    if (animalImg != null) gc.drawImage(animalImg, x, y, cellW, cellH);
                    else {
                        gc.setFill(Color.CRIMSON.deriveColor(0, 1, 1, 0.7));
                        gc.fillOval(x + 2, y + 2, cellW - 4, cellH - 4);
                    }
                } else if ("STREAM".equals(element)) {
                    Image streamImg = ImageManager.getImage("stream");
                    if (streamImg != null) gc.drawImage(streamImg, x, y, cellW, cellH);
                    else {
                        gc.setFill(Color.CYAN.deriveColor(0, 1, 1, 0.3));
                        gc.fillRect(x, y, cellW, cellH);
                    }
                } else {
                    gc.setFill(Color.rgb(10, 30, 70, 0.5));
                    gc.fillRect(x, y, cellW, cellH);
                }

                gc.setStroke(Color.rgb(50, 80, 120, 0.15));
                gc.strokeRect(x, y, cellW, cellH);
            }
        }

        int droneR = manager.getDroneRow();
        int droneC = manager.getDroneCol();
        if (droneR >= 0 && droneC >= 0) {
            Image droneImg = ImageManager.getImage("drone");
            if (droneImg != null) {
                gc.drawImage(droneImg, droneC * cellW, droneR * cellH, cellW, cellH);
            } else {
                gc.setFill(Color.LIMEGREEN);
                gc.fillOval(droneC * cellW + 2, droneR * cellH + 2, cellW - 4, cellH - 4);
            }
        }

        String phase = (state == DeepSeaState.DESCENT) ? "DESCIDA" : "SUBIDA";
        gc.setFill(Color.WHITE.deriveColor(0, 1, 1, 0.7));
        gc.setFont(Font.font("Monospace", 14));
        gc.fillText(phase, 10, 20);
        gc.setFont(Font.font("Monospace", 11));
        gc.fillText("WASD/Setas: mover drone", 10, h - 10);
    }
}
