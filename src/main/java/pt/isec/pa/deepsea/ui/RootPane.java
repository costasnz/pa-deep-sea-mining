package pt.isec.pa.deepsea.ui;

import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import pt.isec.pa.deepsea.model.DeepSeaManager;
import pt.isec.pa.deepsea.model.state.DeepSeaState;

import java.io.File;

/**
 * Componente raiz da interface gráfica do jogo "Deep Sea Mining".
 *
 * <p>Organiza a janela principal em três áreas:
 * <ul>
 *   <li>Topo: {@link MenuBar} com os menus Game e Log.</li>
 *   <li>Centro: {@link StackPane} com as várias views ({@link SurfaceCanvas},
 *       {@link DescentCanvas}, {@link SeaFloorCanvas}, {@link PuzzleCanvas},
 *       {@link WorkshopPane}, {@link GameOverPane}).</li>
 *   <li>Direita: {@link InfoPanel} lateral.</li>
 * </ul></p>
 */
public class RootPane extends BorderPane {

    private final DeepSeaManager manager;

    private SurfaceCanvas  surfaceCanvas;
    private DescentCanvas  descentCanvas;
    private SeaFloorCanvas seaFloorCanvas;
    private PuzzleCanvas   puzzleCanvas;
    private WorkshopPane   workshopPane;
    private GameOverPane   gameOverPane;
    private InfoPanel      infoPanel;
    private LogWindow      logWindow;

    private Menu openRecentMenu;
    private final RecentGames recentGames = new RecentGames();

    public RootPane(DeepSeaManager manager) {
        this.manager = manager;
        createViews();
        registerHandlers();
        update();
    }

    private void createViews() {
        setTop(createMenuBar());

        surfaceCanvas  = new SurfaceCanvas(manager);
        descentCanvas  = new DescentCanvas(manager);
        seaFloorCanvas = new SeaFloorCanvas(manager);
        puzzleCanvas   = new PuzzleCanvas(manager);
        workshopPane   = new WorkshopPane(manager);
        gameOverPane   = new GameOverPane(manager);

        StackPane gameStack = new StackPane(
                surfaceCanvas, descentCanvas, seaFloorCanvas, puzzleCanvas,
                workshopPane, gameOverPane
        );
        setCenter(gameStack);

        gameStack.widthProperty().addListener(_ -> resizeCanvases(gameStack.getWidth(), gameStack.getHeight()));
        gameStack.heightProperty().addListener(_ -> resizeCanvases(gameStack.getWidth(), gameStack.getHeight()));

        infoPanel = new InfoPanel(manager);
        setRight(infoPanel);

        logWindow = new LogWindow(manager);
    }

    private MenuBar createMenuBar() {
        Menu gameMenu = new Menu("Game");
        MenuItem newGame = new MenuItem("New");
        MenuItem open    = new MenuItem("Open...");
        openRecentMenu   = new Menu("Open recent");
        MenuItem saveAs  = new MenuItem("Save as...");
        MenuItem exit    = new MenuItem("Exit");

        gameMenu.getItems().addAll(
                newGame, open, openRecentMenu,
                new SeparatorMenuItem(), saveAs,
                new SeparatorMenuItem(), exit
        );

        Menu logMenu = new Menu("Log");
        MenuItem showHide  = new MenuItem("Show/Hide");
        MenuItem saveLogs  = new MenuItem("Save logs");
        MenuItem clearLogs = new MenuItem("Clear logs");
        logMenu.getItems().addAll(showHide, saveLogs, clearLogs);

        rebuildRecentMenu();

        newGame.setOnAction(e -> manager.newGame());

        open.setOnAction(e -> {
            FileChooser fc = buildFileChooser("Open game");
            File file = fc.showOpenDialog(getScene().getWindow());
            if (file != null) {
                if (!manager.load(file)) {
                    new Alert(Alert.AlertType.ERROR, "Erro ao carregar o jogo.").showAndWait();
                } else {
                    addRecentFile(file.getAbsolutePath());
                }
            }
        });

        saveAs.setOnAction(e -> {
            FileChooser fc = buildFileChooser("Save game");
            File file = fc.showSaveDialog(getScene().getWindow());
            if (file != null) {
                if (!manager.save(file)) {
                    new Alert(Alert.AlertType.ERROR, "Erro ao gravar o jogo.").showAndWait();
                } else {
                    addRecentFile(file.getAbsolutePath());
                }
            }
        });

        exit.setOnAction(e -> ((Stage) getScene().getWindow()).close());

        showHide.setOnAction(e -> {
            if (logWindow.isShowing()) logWindow.hide();
            else logWindow.show();
        });

        saveLogs.setOnAction(e -> {
            FileChooser fc = new FileChooser();
            fc.setTitle("Save logs");
            fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Text files", "*.txt"));
            File file = fc.showSaveDialog(getScene().getWindow());
            if (file != null) {
                try {
                    manager.saveLogs(file);
                } catch (Exception ex) {
                    new Alert(Alert.AlertType.ERROR, ex.getMessage()).showAndWait();
                }
            }
        });

        clearLogs.setOnAction(e -> manager.clearLogs());

        return new MenuBar(gameMenu, logMenu);
    }

    private void registerHandlers() {
        manager.addPropertyChangeListener(DeepSeaManager.PROP_STATE, _ -> update());
    }

    private void update() {
        // A visibilidade de cada componente é decidida pelo próprio componente,
        // no respetivo update(), em função do estado obtido da fachada. O
        // RootPane não controla a visibilidade das vistas.
    }

    private void resizeCanvases(double w, double h) {
        surfaceCanvas.updateSize(w, h);
        descentCanvas.updateSize(w, h);
        seaFloorCanvas.updateSize(w, h);
        puzzleCanvas.updateSize(w, h);
    }

    private FileChooser buildFileChooser(String title) {
        FileChooser fc = new FileChooser();
        fc.setTitle(title);
        fc.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Deep Sea Mining save", "*.dsm")
        );
        return fc;
    }

    // ============================================================
    // OPEN RECENT
    // ============================================================

    private void addRecentFile(String path) {
        recentGames.add(path);
        rebuildRecentMenu();
    }

    private void rebuildRecentMenu() {
        openRecentMenu.getItems().clear();
        var paths = recentGames.getPaths();
        if (paths.isEmpty()) {
            MenuItem empty = new MenuItem("(vazio)");
            empty.setDisable(true);
            openRecentMenu.getItems().add(empty);
            return;
        }
        for (String p : paths) {
            MenuItem item = new MenuItem(p);
            item.setOnAction(e -> {
                File f = new File(p);
                if (!manager.load(f)) {
                    new Alert(Alert.AlertType.ERROR, "Erro ao carregar o jogo.").showAndWait();
                } else {
                    addRecentFile(p);
                }
            });
            openRecentMenu.getItems().add(item);
        }
    }
}
