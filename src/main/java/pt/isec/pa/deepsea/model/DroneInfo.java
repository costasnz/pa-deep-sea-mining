package pt.isec.pa.deepsea.model;

/**
 * DTO imutável com a informação de um drone para consumo pela interface.
 * Evita expor referências para objetos internos do modelo.
 *
 * @param id identificador do drone
 * @param fuel combustível atual
 * @param maxFuel capacidade máxima de combustível
 * @param hullIntegrity integridade atual do casco
 * @param maxHull integridade máxima do casco
 * @param destroyed indica se o drone está destruído
 */
public record DroneInfo(
        int id,
        int fuel,
        int maxFuel,
        int hullIntegrity,
        int maxHull,
        boolean destroyed
) implements java.io.Serializable {

    /**
     * Converte um {@link pt.isec.pa.deepsea.model.data.Drone} num DTO imutável.
     * @param d drone de origem (pode ser {@code null})
     * @return o DTO correspondente, ou {@code null} se {@code d} for {@code null}
     */
    public static DroneInfo convert(pt.isec.pa.deepsea.model.data.Drone d) {
        return d == null ? null : new DroneInfo(
                d.getId(), d.getFuel(), d.getMaxFuel(),
                d.getHullIntegrity(), d.getMaxHull(), d.isDestroyed()
        );
    }

    /**
     * Converte uma lista de drones numa lista de DTOs.
     * @param drones lista de drones
     * @return lista de DTOs correspondente
     */
    public static java.util.List<DroneInfo> convertList(java.util.List<pt.isec.pa.deepsea.model.data.Drone> drones) {
        return drones.stream().map(DroneInfo::convert).toList();
    }
}
