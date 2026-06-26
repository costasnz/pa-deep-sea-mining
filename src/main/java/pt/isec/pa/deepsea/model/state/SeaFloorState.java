package pt.isec.pa.deepsea.model.state;

import pt.isec.pa.deepsea.model.data.*;
import pt.isec.pa.deepsea.model.DeepSeaLog;
import java.io.Serializable;

public class SeaFloorState extends DeepSeaStateAdapter implements Serializable {

    private static final long serialVersionUID = 1L;

    public SeaFloorState(DeepSeaContext context, GameData data) {
        super(context, data);
    }

    @Override
    public DeepSeaState getState() { return DeepSeaState.SEAFLOOR; }

    @Override
    public boolean moveDrone(Direction dir) {
        Drone drone = data.getActiveDrone();
        if (drone == null) return false;

        // Calcula nova posição
        int newRow = drone.getRow();
        int newCol = drone.getCol();
        switch (dir) {
            case UP    -> newRow--;
            case DOWN  -> newRow++;
            case LEFT  -> newCol--;
            case RIGHT -> newCol++;
        }

        SeaFloorGrid grid = data.getSeaFloorGrid();

        // Verifica limites
        if (newRow < 0 || newRow >= grid.getRows() ||
                newCol < 0 || newCol >= grid.getCols()) {
            return false;
        }

        // Move o drone
        drone.setPosition(newRow, newCol);

        // Revela célula (fog-of-war)
        grid.reveal(newRow, newCol);

        // Consome fuel
        drone.consumeFuel(1);
        playSound(pt.isec.pa.deepsea.model.data.SoundEvent.DRONE_MOVE);
        DeepSeaLog.getInstance().log("Drone moveu para (" + newRow + "," + newCol + ")");

        // Verifica monstro
        IGridElement element = grid.getElementAt(newRow, newCol);
        if (element instanceof Monster) {
            drone.takeDamage(1);
            playSound(pt.isec.pa.deepsea.model.data.SoundEvent.MONSTER_HIT);
            DeepSeaLog.getInstance().log("Drone atacado por monstro! Hull: " + drone.getHullIntegrity());
        }

        // Verifica se o drone foi perdido (casco destruído ou sem combustível).
        // Se ainda existirem drones de reserva no navio, o jogo continua;
        // só termina quando não restam drones disponíveis.
        if (drone.isDestroyed() || drone.getFuel() <= 0) {
            loseDroneOnSeaFloor(drone, grid);
        }

        return true;
    }

    /**
     * Trata a perda do drone no fundo do mar (casco destruído ou sem combustível).
     *
     * <p>Os minérios e artefactos transportados são novamente dispostos no fundo
     * em posições sorteadas, a grelha volta a estar em escuridão, o drone é
     * removido do navio e o jogo prossegue para a superfície — ou termina, caso
     * já não existam drones disponíveis.</p>
     */
    private void loseDroneOnSeaFloor(Drone drone, SeaFloorGrid sf) {
        Ship ship = data.getShip();
        String reason = drone.isDestroyed() ? "casco destruído" : "sem combustível";
        DeepSeaLog.getInstance().log("Drone " + drone.getId() + " perdido no fundo: " + reason);
        playSound(pt.isec.pa.deepsea.model.data.SoundEvent.DRONE_LOST);

        redepositResources(drone, sf);
        sf.resetVisibility();

        ship.removeDrone(drone);
        data.setActiveDrone(null);

        if (ship.getActiveDroneCount() <= 0) {
            DeepSeaLog.getInstance().log("Todos os drones perdidos — GAME OVER");
            changeState(DeepSeaState.GAME_OVER);
        } else {
            changeState(DeepSeaState.SURFACE);
        }
    }

    /**
     * Volta a dispor no fundo os recursos transportados pelo drone perdido,
     * em posições sorteadas que não colidam com elementos já existentes.
     */
    private void redepositResources(Drone drone, SeaFloorGrid sf) {
        java.util.Random random = new java.util.Random();
        int maxAttempts = sf.getRows() * sf.getCols() * 3;

        for (Artifact a : drone.getCarriedArtifacts()) {
            int r, c, attempts = 0;
            do {
                r = random.nextInt(sf.getRows());
                c = random.nextInt(sf.getCols());
                attempts++;
            } while (sf.getElementAt(r, c) != null && attempts < maxAttempts);

            a.setSeaFloorPosition(r, c);
            sf.placeArtifacts(java.util.List.of(a));
            DeepSeaLog.getInstance().log("Artefacto #" + a.getId() + " redepositado em (" + r + "," + c + ")");
        }

        int minerals = drone.getCarriedMinerals();
        if (minerals > 0) {
            int r, c, attempts = 0;
            do {
                r = random.nextInt(sf.getRows());
                c = random.nextInt(sf.getCols());
                attempts++;
            } while (sf.getElementAt(r, c) != null && attempts < maxAttempts);
            sf.placeMineral(r, c, minerals);
        }

        drone.clearCargo();
    }

    @Override
    public boolean collectMineral() {
        Drone drone = data.getActiveDrone();
        if (drone == null) return false;

        SeaFloorGrid sfGrid = data.getSeaFloorGrid();
        IGridElement element = sfGrid.getElementAt(drone.getRow(), drone.getCol());

        if (!(element instanceof Mineral mineral)) return false;

        // Adiciona mineral ao drone e limpa da grelha
        drone.addMinerals(mineral.getQuantity());
        sfGrid.removeElement(drone.getRow(), drone.getCol());

        DeepSeaLog.getInstance().log("Minério recolhido! Quantidade: " + mineral.getQuantity());
        playSound(pt.isec.pa.deepsea.model.data.SoundEvent.COLLECT_MINERAL);
        return true;
    }

    @Override
    public boolean collectArtifact() {
        Drone drone = data.getActiveDrone();
        if (drone == null) return false;

        SeaFloorGrid sfGrid = data.getSeaFloorGrid();
        IGridElement element = sfGrid.getElementAt(drone.getRow(), drone.getCol());

        if (!(element instanceof Artifact)) return false;

        context.changeState(DeepSeaState.PUZZLE);
        DeepSeaLog.getInstance().log("Artefacto encontrado! Iniciando puzzle.");
        return true;
    }

    @Override
    public boolean startAscent() {
        Ship ship = data.getShip();
        DescentGrid dg = data.getSurfaceGrid()
                .getDescentGrid(ship.getRow(), ship.getCol());
        Drone drone = data.getActiveDrone();

        // Reposicionar no fundo do fosso (centro) antes de iniciar a subida
        // senão a subida começava em coordenadas do seafloor e podia cair dentro de um obstáculo do fosso.
        drone.setPosition(dg.getRows() - 1, dg.getCols() / 2);

        changeState(DeepSeaState.ASCENT);
        DeepSeaLog.getInstance().log("Drone inicia subida.");
        return true;
    }
}