package pt.isec.pa.deepsea;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import pt.isec.pa.deepsea.model.DeepSeaManager;
import pt.isec.pa.deepsea.ui.RootPane;

/**
 * Ponto de arranque da aplicação JavaFX. Cria a fachada do modelo e abre as
 * duas janelas (principal e segunda janela), ambas a partilhar a mesma fachada.
 */
public class MainJFX extends Application {

    private DeepSeaManager manager;

    @Override
    public void init() throws Exception {
        super.init();
        manager = new DeepSeaManager();
        // Listener de som registado uma única vez (independente do nº de janelas).
        manager.addPropertyChangeListener(DeepSeaManager.PROP_SOUND, evt -> {
            Object v = evt.getNewValue();
            if (v instanceof pt.isec.pa.deepsea.model.data.SoundEvent se) {
                javafx.application.Platform.runLater(
                        () -> pt.isec.pa.deepsea.ui.res.SoundManager.play(se));
            }
        });
    }

    @Override
    public void start(Stage stage) {
        // Janela principal
        RootPane root = new RootPane(manager);
        Scene scene = new Scene(root, 1200, 800);
        stage.setScene(scene);
        stage.setTitle("Deep Sea Mining");
        stage.show();

        // Segunda janela, em tudo semelhante à principal e partilhando a mesma
        // Facade (DeepSeaManager). Como ambas as UIs reagem às mesmas
        // notificações (Property Changes) do modelo, o conteúdo das duas janelas
        // mantém-se sempre em concordância com o estado do jogo, e qualquer uma
        // delas pode ser usada para interagir.
        Stage secondStage = new Stage();
        RootPane secondRoot = new RootPane(manager);
        Scene secondScene = new Scene(secondRoot, 1200, 800);
        secondStage.setScene(secondScene);
        secondStage.setTitle("Deep Sea Mining (2.ª janela)");
        secondStage.setX(stage.getX() + 60);
        secondStage.setY(stage.getY() + 60);
        secondStage.show();
    }
}
