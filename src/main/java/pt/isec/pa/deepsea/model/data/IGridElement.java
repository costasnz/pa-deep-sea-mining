package pt.isec.pa.deepsea.model.data;

import java.io.Serializable;

/**
 * Marker interface for any element that can occupy a grid cell.
 * Implemented by Rock, Mineral, Artifact, Obstacle (and its subclasses), Monster.
 */
public interface IGridElement extends Serializable {
}
