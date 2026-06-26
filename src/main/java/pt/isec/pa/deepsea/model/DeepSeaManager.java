package pt.isec.pa.deepsea.model;

import pt.isec.pa.deepsea.model.data.*;
import pt.isec.pa.deepsea.model.state.*;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.io.*;
import java.util.List;

/**
 * Fachada do modelo de dados (padrão Facade).
 *
 * <p>É a única porta de entrada da interface para o modelo. Expõe os getters
 * necessários à apresentação, as ações do jogador (que delega na máquina de
 * estados) e a gravação/abertura de jogos. Nenhum método devolve referências
 * para objetos internos: só tipos primitivos, enumerações ou {@code record}s
 * imutáveis.</p>
 *
 * <p>Notifica a interface por {@code PropertyChangeSupport} através de três
 * propriedades: {@link #PROP_STATE} (estado do modelo), {@link #PROP_LOG}
 * (novas mensagens de log) e {@link #PROP_SOUND} (eventos sonoros).</p>
 */
public class DeepSeaManager {

    /** Propriedade notificada quando o estado do modelo muda. */
    public static final String PROP_STATE = "_state_";
    /** Propriedade notificada quando há novas mensagens de log. */
    public static final String PROP_LOG   = "_log_";
    /** Propriedade notificada quando o modelo sinaliza um evento sonoro. */
    public static final String PROP_SOUND = "_sound_";

    private DeepSeaContext fsm;
    private final PropertyChangeSupport pcs = new PropertyChangeSupport(this);

    /** Cria a fachada com um jogo novo e liga-se às notificações do log. */
    public DeepSeaManager() {
        this.fsm = new DeepSeaContext();
        DeepSeaLog.getInstance().addPropertyChangeListener(
                evt -> pcs.firePropertyChange(PROP_LOG, null, null)
        );
    }

    // LISTENERS

    /**
     * Regista um observador para uma propriedade específica.
     * @param prop nome da propriedade ({@link #PROP_STATE}, {@link #PROP_LOG} ou {@link #PROP_SOUND})
     * @param l observador
     */
    public void addPropertyChangeListener(String prop, PropertyChangeListener l) {
        pcs.addPropertyChangeListener(prop, l);
    }

    /**
     * Regista um observador para todas as propriedades.
     * @param l observador
     */
    public void addPropertyChangeListener(PropertyChangeListener l) {
        pcs.addPropertyChangeListener(l);
    }

    /**
     * Notifica os observadores de uma alteração ao modelo: dispara sempre
     * {@link #PROP_STATE} e, se o modelo tiver sinalizado um evento sonoro
     * pendente, dispara também {@link #PROP_SOUND} com esse evento.
     */
    private void notifyChanges() {
        pcs.firePropertyChange(PROP_STATE, null, null);
        pt.isec.pa.deepsea.model.data.SoundEvent sound = fsm.consumeSoundEvent();
        if (sound != null) {
            pcs.firePropertyChange(PROP_SOUND, null, sound);
        }
    }

    /**
     * A partir daqui seguem-se os getters de leitura do estado do modelo
     * (navio, drone, grelhas, puzzle). Todos delegam na fachada da FSM e
     * devolvem apenas tipos primitivos, enumerações ou coleções imutáveis.
     */
    // GETTERS

    public DeepSeaState getState()     { return fsm.getState(); }
    public int getShipFuel()           { return fsm.getShipFuel(); }
    public int getShipRow()            { return fsm.getShipRow(); }
    public int getShipCol()            { return fsm.getShipCol(); }
    public int getDroneFuel()          { return fsm.getDroneFuel(); }
    public int getDroneHull()          { return fsm.getDroneIntegrity(); }
    public int getShipMinerals()       { return fsm.getShipMinerals(); }
    public int getActiveDroneId()      { return fsm.getActiveDroneId(); }
    public int getDroneMaxFuel()       { return fsm.getDroneMaxFuel(); }
    public int getDroneMaxHull()       { return fsm.getDroneMaxHull(); }
    public boolean hasArtifactBelow(int r, int c) { return fsm.hasArtifactBelow(r, c); }
    public String getDescentElementType(int r, int c) { return fsm.getDescentElementType(r, c); }
    public int getDroneCount()         { return fsm.getDroneCount(); }
    public int getArtifactCount()      { return fsm.getArtifactCount(); }
    public int getCarriedMinerals()    { return fsm.getCarriedMinerals(); }
    public int getDroneRow()           { return fsm.getDroneRow(); }
    public int getDroneCol()           { return fsm.getDroneCol(); }
    public int getPuzzleMovesLeft()    { return fsm.getPuzzleMovesLeft(); }
    public int[][] getPuzzleBoard()    { return fsm.getPuzzleBoard(); }
    public int getPuzzleEmptyRow()     { return fsm.getPuzzleEmptyRow(); }
    public int getPuzzleEmptyCol()     { return fsm.getPuzzleEmptyCol(); }
    public int getSeaFloorRows()       { return fsm.getSeaFloorRows(); }
    public int getSeaFloorCols()       { return fsm.getSeaFloorCols(); }

    public boolean isSeaFloorVisited(int r, int c) { return fsm.isSeaFloorVisited(r, c); }
    public String getSeaFloorElementType(int r, int c) { return fsm.getSeaFloorElementType(r, c); }

    public List<DroneInfo> getShipDrones() { return fsm.getShipDrones(); }

    /**
     * A partir daqui seguem-se as ações do jogador. Cada ação é encaminhada
     * para o estado atual da FSM e, no fim, são disparadas as notificações
     * para a interface através de {@link #notifyChanges()}.
     */
    // AÇÕES

    public boolean navigate(Direction dir) {
        boolean result = fsm.navigate(dir);
        notifyChanges();
        return result;
    }

    public boolean openWorkshop() {
        boolean result = fsm.openWorkshop();
        notifyChanges();
        return result;
    }

    public boolean launchDrone(int id) {
        boolean result = fsm.launchDrone(id);
        notifyChanges();
        return result;
    }

    public boolean selectDrone(int id) {
        boolean result = fsm.selectDrone(id);
        notifyChanges();
        return result;
    }

    public boolean moveDrone(Direction dir) {
        boolean result = fsm.moveDrone(dir);
        notifyChanges();
        return result;
    }

    public boolean collectMineral() {
        boolean result = fsm.collectMineral();
        notifyChanges();
        return result;
    }

    public boolean collectArtifact() {
        boolean result = fsm.collectArtifact();
        notifyChanges();
        return result;
    }

    public boolean startAscent() {
        boolean result = fsm.startAscent();
        notifyChanges();
        return result;
    }

    public boolean slidePuzzle(Direction dir) {
        boolean result = fsm.slidePuzzle(dir);
        notifyChanges();
        return result;
    }

    public boolean refuelDrone(int amount) {
        boolean result = fsm.refuelDrone(amount);
        notifyChanges();
        return result;
    }

    public boolean repairDrone() {
        boolean result = fsm.repairDrone();
        notifyChanges();
        return result;
    }

    public boolean upgradeFuel(int cost) {
        boolean result = fsm.upgradeFuel(cost);
        notifyChanges();
        return result;
    }

    public boolean upgradeHull(int cost) {
        boolean result = fsm.upgradeHull(cost);
        notifyChanges();
        return result;
    }

    public boolean exitWorkshop() {
        boolean result = fsm.exitWorkshop();
        notifyChanges();
        return result;
    }

    // LOGS (acesso via Facade)

    /** @return cópia das mensagens de log atualmente registadas. */
    public java.util.List<String> getLogMessages() {
        return DeepSeaLog.getInstance().getLogMessages();
    }

    /**
     * Grava todas as mensagens de log para um ficheiro de texto.
     * @param file ficheiro de destino
     * @throws java.io.IOException se a escrita falhar
     */
    public void saveLogs(java.io.File file) throws java.io.IOException {
        DeepSeaLog.getInstance().saveToFile(file.getAbsolutePath());
    }

    /** Limpa todas as mensagens de log e notifica a interface. */
    public void clearLogs() {
        DeepSeaLog.getInstance().clear();
        pcs.firePropertyChange(PROP_LOG, null, null);
    }

    // NOVO JOGO / PERSISTÊNCIA

    /** Inicia um jogo novo, reiniciando o contador de IDs de obstáculos. */
    public void newGame() {
        // Reinicia o contador de IDs de obstáculos antes de gerar um novo jogo,
        // para que cada jogo comece a numerar a partir do valor base.
        pt.isec.pa.deepsea.model.data.Obstacle.resetIdCounter();
        this.fsm = new DeepSeaContext();
        notifyChanges();
    }

    /**
     * Grava o jogo atual num ficheiro, por serialização.
     * @param file ficheiro de destino
     * @return {@code true} se a gravação teve sucesso
     */
    public boolean save(File file) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
            oos.writeObject(fsm);
        } catch (Exception e) {
            DeepSeaLog.getInstance().log("Erro ao gravar o jogo: " + e.getMessage());
            return false;
        }
        return true;
    }

    /**
     * Abre um jogo previamente gravado a partir de um ficheiro.
     * @param file ficheiro a abrir
     * @return {@code true} se a abertura teve sucesso
     */
    public boolean load(File file) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            fsm = (DeepSeaContext) ois.readObject();
        } catch (Exception e) {
            DeepSeaLog.getInstance().log("Erro ao carregar o jogo: " + e.getMessage());
            return false;
        }
        notifyChanges();
        return true;
    }
}
