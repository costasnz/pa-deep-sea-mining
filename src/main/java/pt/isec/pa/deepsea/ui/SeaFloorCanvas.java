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
import pt.isec.pa.deepsea.model.state.DeepSeaState;
import pt.isec.pa.deepsea.ui.res.ImageManager;

/**
 * Canvas responsável pela apresentação do fundo do mar (fog-of-war, drone, elementos).
 */
public class SeaFloorCanvas extends Canvas {

    private final DeepSeaManager manager;

    public SeaFloorCanvas(DeepSeaManager manager) {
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
        if (manager.getState() != DeepSeaState.SEAFLOOR) return;
        Direction dir = switch (e.getCode()) {
            case UP, W    -> Direction.UP;
            case DOWN, S  -> Direction.DOWN;
            case LEFT, A  -> Direction.LEFT;
            case RIGHT, D -> Direction.RIGHT;
            default       -> null;
        };
        if (dir != null) {
            manager.moveDrone(dir);
            return;
        }
        switch (e.getCode()) {
            case M      -> manager.collectMineral();
            case F      -> manager.collectArtifact();
            case ESCAPE -> manager.startAscent();
        }
    }

    private void handleMouse(MouseEvent e) {
        requestFocus();
        if (manager.getState() != DeepSeaState.SEAFLOOR) return;

        int cols = manager.getSeaFloorCols();
        int rows = manager.getSeaFloorRows();
        int targetCol = (int) (e.getX() / (getWidth() / cols));
        int targetRow = (int) (e.getY() / (getHeight() / rows));
        int dr = manager.getDroneRow();
        int dc = manager.getDroneCol();

        if (targetRow == dr && targetCol == dc) {
            String el = manager.getSeaFloorElementType(dr, dc);
            if ("MINERAL".equals(el))       manager.collectMineral();
            else if ("ARTIFACT".equals(el)) manager.collectArtifact();
            return;
        }

        int diffR = targetRow - dr;
        int diffC = targetCol - dc;
        Direction dir;
        if (Math.abs(diffR) >= Math.abs(diffC))
            dir = diffR < 0 ? Direction.UP : Direction.DOWN;
        else
            dir = diffC < 0 ? Direction.LEFT : Direction.RIGHT;
        manager.moveDrone(dir);
    }

    public void updateSize(double newWidth, double newHeight) {
        setWidth(newWidth);
        setHeight(newHeight);
        update();
    }

    private void update() {
        setVisible(manager.getState() == DeepSeaState.SEAFLOOR);
        if (!isVisible()) return;

        GraphicsContext gc = getGraphicsContext2D();
        gc.clearRect(0, 0, getWidth(), getHeight());

        int rows = manager.getSeaFloorRows();
        int cols = manager.getSeaFloorCols();
        double cellW = getWidth() / cols;
        double cellH = getHeight() / rows;

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                double x = c * cellW;
                double y = r * cellH;

                if (!manager.isSeaFloorVisited(r, c)) {
                    Image darkImg = ImageManager.getImage("dark");
                    if (darkImg != null) gc.drawImage(darkImg, x, y, cellW, cellH);
                    else { gc.setFill(Color.rgb(5, 5, 20)); gc.fillRect(x, y, cellW, cellH); }
                } else {
                    Image bgImg = ImageManager.getImage("seafloor_empty");
                    if (bgImg != null) gc.drawImage(bgImg, x, y, cellW, cellH);
                    else { gc.setFill(Color.rgb(0, 50, 100)); gc.fillRect(x, y, cellW, cellH); }

                    String el = manager.getSeaFloorElementType(r, c);
                    if ("MINERAL".equals(el)) {
                        Image img = ImageManager.getImage("mineral");
                        if (img != null) gc.drawImage(img, x, y, cellW, cellH);
                        else { gc.setFill(Color.GOLD); gc.fillOval(x + 4, y + 4, cellW - 8, cellH - 8); }
                    } else if ("ARTIFACT".equals(el)) {
                        Image img = ImageManager.getImage("artifact");
                        if (img != null) gc.drawImage(img, x, y, cellW, cellH);
                        else { gc.setFill(Color.CYAN); gc.fillRect(x + 4, y + 4, cellW - 8, cellH - 8); }
                    } else if ("MONSTER".equals(el)) {
                        Image img = ImageManager.getImage("monster");
                        if (img != null) gc.drawImage(img, x, y, cellW, cellH);
                        else { gc.setFill(Color.RED); gc.fillOval(x + 4, y + 4, cellW - 8, cellH - 8); }
                    }
                }

                gc.setStroke(Color.rgb(0, 80, 150, 0.4));
                gc.strokeRect(x, y, cellW, cellH);
            }
        }

        int dr = manager.getDroneRow();
        int dc = manager.getDroneCol();
        if (dr >= 0 && dc >= 0) {
            Image droneImg = ImageManager.getImage("drone");
            if (droneImg != null) {
                gc.drawImage(droneImg, dc * cellW, dr * cellH, cellW, cellH);
            } else {
                gc.setFill(Color.LIME);
                gc.fillRect(dc * cellW + 3, dr * cellH + 3, cellW - 6, cellH - 6);
            }
        }

        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", 13));
        gc.fillText("WASD: mover  |  M: mineral  |  F: artefacto  |  ESC: subir",
                10, getHeight() - 10);
    }
}
