package pt.isec.pa.deepsea.model.state;

import pt.isec.pa.deepsea.model.data.GameData;

public enum DeepSeaState {
    SURFACE,
    WORKSHOP,
    DESCENT,
    ASCENT,
    SEAFLOOR,
    PUZZLE,
    GAME_OVER;

    // Factory method
    public IDeepSeaState createState(DeepSeaContext context, GameData data) {
        return switch (this) {
            case SURFACE -> new SurfaceState(context, data);
            case WORKSHOP -> new WorkshopState(context, data);
            case DESCENT -> new DescentState(context, data);
            case ASCENT -> new AscentState(context, data);
            case SEAFLOOR -> new SeaFloorState(context, data);
            case PUZZLE -> new PuzzleState(context, data);
            case GAME_OVER -> new GameOverState(context, data);
        };
    }
}