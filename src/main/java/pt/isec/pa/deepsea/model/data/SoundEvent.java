package pt.isec.pa.deepsea.model.data;

public enum SoundEvent {
    SHIP_MOVE("ship_move"),
    DRONE_MOVE("drone_move"),
    ANIMAL_HIT("animal_hit"),
    ROCK_HIT("rock_hit"),
    MONSTER_HIT("monster_hit"),
    COLLECT_MINERAL("collect_mineral"),
    COLLECT_ARTIFACT("collect_artifact"),
    DRONE_LOST("drone_lost"),
    GAME_OVER("game_over"),
    VICTORY("victory");

    private final String fileName;

    SoundEvent(String fileName) { this.fileName = fileName; }

    public String fileName() { return fileName; }
}