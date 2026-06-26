package pt.isec.pa.deepsea.ui.res;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.scene.media.AudioClip;
import pt.isec.pa.deepsea.model.data.SoundEvent;

import java.net.URL;
import java.util.EnumMap;
import java.util.Map;

/**
 * Gere a reprodução de efeitos sonoros da aplicação.
 *
 * <p>Os ficheiros de áudio são carregados (em cache) a partir de
 * {@code src/main/resources/sounds/}, com o nome dado por
 * {@link SoundEvent#fileName()} e extensão {@code .wav}. O carregamento é
 * robusto: se um ficheiro não existir, o evento é simplesmente ignorado, sem
 * lançar exceções nem interromper o jogo.</p>
 *
 * <p>A ativação/desativação do som é controlada por uma <em>property</em> do
 * JavaFX Beans do tipo {@code boolean} ({@link #enabledProperty()}).</p>
 */
public final class SoundManager {

    private static final String BASE_PATH = "/sounds/";
    private static final String EXTENSION = ".wav";

    private static final BooleanProperty enabled = new SimpleBooleanProperty(true);
    private static final Map<SoundEvent, AudioClip> cache = new EnumMap<>(SoundEvent.class);

    private SoundManager() {}

    /** @return property booleana que liga/desliga os sons. */
    public static BooleanProperty enabledProperty() {
        return enabled;
    }

    /** @return {@code true} se os sons estão ativos. */
    public static boolean isEnabled() {
        return enabled.get();
    }

    /** Liga ou desliga os sons. */
    public static void setEnabled(boolean value) {
        enabled.set(value);
    }

    /**
     * Reproduz o efeito sonoro associado ao evento.
     * Se o ficheiro não existir ou o som estiver desligado, não faz nada.
     *
     * @param event evento sonoro a reproduzir
     */
    public static void play(SoundEvent event) {
        if (event == null || !enabled.get()) return;
        AudioClip clip = cache.computeIfAbsent(event, SoundManager::load);
        if (clip != null) clip.play();
    }

    private static AudioClip load(SoundEvent event) {
        String path = BASE_PATH + event.fileName() + EXTENSION;
        URL url = SoundManager.class.getResource(path);
        if (url == null) return null;
        try {
            return new AudioClip(url.toExternalForm());
        } catch (Exception e) {
            return null;
        }
    }
}