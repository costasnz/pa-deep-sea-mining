package pt.isec.pa.deepsea.model.state;

import pt.isec.pa.deepsea.model.data.GameData;
import pt.isec.pa.deepsea.model.DeepSeaLog;

import java.io.Serializable;

public class GameOverState extends DeepSeaStateAdapter implements Serializable {
    private static final long serialVersionUID = 1L;

    public GameOverState(DeepSeaContext context, GameData data) {
        super(context, data);
        DeepSeaLog.getInstance().log("Partida terminada - Estado: GAMEOVER");
        if (context.consumeSoundEvent() == null) {
            playSound(pt.isec.pa.deepsea.model.data.SoundEvent.GAME_OVER);
        }
    }

    @Override
    public DeepSeaState getState() {
        return DeepSeaState.GAME_OVER;
    }
}
