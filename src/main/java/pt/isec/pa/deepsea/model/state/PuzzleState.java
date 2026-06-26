package pt.isec.pa.deepsea.model.state;

import pt.isec.pa.deepsea.model.data.Artifact;
import pt.isec.pa.deepsea.model.data.DescentGrid;
import pt.isec.pa.deepsea.model.data.Direction;
import pt.isec.pa.deepsea.model.data.Drone;
import pt.isec.pa.deepsea.model.data.GameData;
import pt.isec.pa.deepsea.model.data.IGridElement;
import pt.isec.pa.deepsea.model.data.SeaFloorGrid;
import pt.isec.pa.deepsea.model.data.Ship;
import pt.isec.pa.deepsea.model.DeepSeaLog;

import java.io.Serializable;

public class PuzzleState extends DeepSeaStateAdapter implements Serializable {

    public PuzzleState(DeepSeaContext context, GameData data) {
        super(context, data);
        data.getPuzzle().reset();
    }

    @Override
    public boolean slidePuzzle(Direction dir) {
        var puzzle = data.getPuzzle();
        puzzle.slide(dir);

        if (puzzle.isSolved()) {
            Ship ship = data.getShip();
            SeaFloorGrid sf = data.getSurfaceGrid().getSeaFloorGrid(ship.getRow(), ship.getCol());
            Drone drone = data.getActiveDrone();
            IGridElement el = sf.getElementAt(drone.getRow(), drone.getCol());
            if (el instanceof Artifact a) {
                drone.addArtifact(a);
                sf.removeElement(drone.getRow(), drone.getCol());
                DeepSeaLog.getInstance().log("Artefacto #" + a.getId() + " recolhido pelo drone " + drone.getId());
                playSound(pt.isec.pa.deepsea.model.data.SoundEvent.COLLECT_ARTIFACT);
            }
            changeState(DeepSeaState.SEAFLOOR);
            DeepSeaLog.getInstance().log("Puzzle resolvido com sucesso!");
        } else if (puzzle.getMovesLeft() <= 0) {
            Ship ship = data.getShip();
            DescentGrid dg = data.getSurfaceGrid().getDescentGrid(ship.getRow(), ship.getCol());
            data.getActiveDrone().setPosition(dg.getRows() - 1, dg.getCols() / 2);
            changeState(DeepSeaState.ASCENT);
            DeepSeaLog.getInstance().log("Puzzle falhou: movimentos esgotados.");
        }
        return true;
    }

    @Override
    public DeepSeaState getState() { return DeepSeaState.PUZZLE; }
}