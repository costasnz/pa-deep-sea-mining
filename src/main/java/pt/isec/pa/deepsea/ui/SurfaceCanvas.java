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
 * Canvas que apresenta a grelha de superfície (movimentação do navio).
 *
 * <p>Segue o modelo MVC@PA: regista listeners de {@link DeepSeaManager} para
 * notificações via Property Changes e redesenha-se em {@link #update()}.</p>
 */
public class SurfaceCanvas extends Canvas {

    private static final int ROWS = IGameConstants.SURFACE_ROWS;
    private static final int COLS = IGameConstants.SURFACE_COLS;

    private final DeepSeaManager manager;

    public SurfaceCanvas(DeepSeaManager manager) {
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
        if (manager.getState() != DeepSeaState.SURFACE) return;
        switch (e.getCode()) {
            case UP, W           -> manager.navigate(Direction.UP);
            case DOWN, S         -> manager.navigate(Direction.DOWN);
            case LEFT, A         -> manager.navigate(Direction.LEFT);
            case RIGHT, D        -> manager.navigate(Direction.RIGHT);
            case O               -> manager.openWorkshop();
            case DIGIT1, NUMPAD1 -> manager.launchDrone(1);
            case DIGIT2, NUMPAD2 -> manager.launchDrone(2);
            case DIGIT3, NUMPAD3 -> manager.launchDrone(3);
            case L               -> launchFirstAvailableDrone();
        }
    }

    private void launchFirstAvailableDrone() {
        for (var d : manager.getShipDrones()) {
            if (!d.destroyed()) {
                manager.launchDrone(d.id());
                return;
            }
        }
    }

    private void handleMouse(MouseEvent e) {
        requestFocus();
        if (manager.getState() != DeepSeaState.SURFACE) return;

        int targetCol = (int) (e.getX() / (getWidth() / COLS));
        int targetRow = (int) (e.getY() / (getHeight() / ROWS));
        Direction dir = stepToward(manager.getShipRow(), manager.getShipCol(), targetRow, targetCol);
        if (dir != null) manager.navigate(dir);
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
        boolean visible = (manager.getState() == DeepSeaState.SURFACE);
        setVisible(visible);
        if (!visible) return;

        GraphicsContext gc = getGraphicsContext2D();
        double w = getWidth();
        double h = getHeight();
        double cellW = w / COLS;
        double cellH = h / ROWS;

        gc.clearRect(0, 0, w, h);
        gc.setFill(Color.rgb(10, 30, 60));
        gc.fillRect(0, 0, w, h);

        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                double x = c * cellW;
                double y = r * cellH;

                if (manager.hasArtifactBelow(r, c)) {
                    // tint dourado para destacar a célula
                    gc.setFill(Color.rgb(180, 140, 20, 0.55));
                    gc.fillRect(x, y, cellW, cellH);
                    Image artifactIcon = ImageManager.getImage("artifact");
                    if (artifactIcon != null) {
                        gc.drawImage(artifactIcon, x, y, cellW, cellH);
                    }
                    // contorno dourado evidente
                    gc.setStroke(Color.GOLD);
                    gc.setLineWidth(2);
                    gc.strokeRect(x + 1, y + 1, cellW - 2, cellH - 2);
                    gc.setLineWidth(1);
                } else {
                    Image waterImg = ImageManager.getImage("water");
                    if (waterImg != null) {
                        gc.drawImage(waterImg, x, y, cellW, cellH);
                    } else {
                        gc.setFill(Color.rgb(15, 40, 80));
                        gc.fillRect(x, y, cellW, cellH);
                    }
                }

                gc.setStroke(Color.rgb(100, 150, 200, 0.2));
                gc.strokeRect(x, y, cellW, cellH);
            }
        }

        int shipR = manager.getShipRow();
        int shipC = manager.getShipCol();

        Image shipImg = ImageManager.getImage("ship");
        if (shipImg != null) {
            gc.drawImage(shipImg, shipC * cellW, shipR * cellH, cellW, cellH);
        } else {
            gc.setFill(Color.WHITE);
            gc.fillRect(shipC * cellW + 2, shipR * cellH + 2, cellW - 4, cellH - 4);
            gc.setFill(Color.BLACK);
            gc.setFont(Font.font("Monospace", 10));
            gc.fillText("N", shipC * cellW + cellW / 3, shipR * cellH + cellH / 1.5);
        }

        gc.setFill(Color.WHITE.deriveColor(0, 1, 1, 0.6));
        gc.setFont(Font.font("Monospace", 11));
        gc.fillText("WASD/Setas: mover | O: oficina | 1/2/3 ou L: lançar drone", 10, h - 10);
    }
}
