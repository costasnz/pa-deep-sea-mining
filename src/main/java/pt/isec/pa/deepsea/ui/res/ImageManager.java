package pt.isec.pa.deepsea.ui.res;

import javafx.scene.image.Image;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Multiton utility for loading and caching {@link Image} objects from
 * {@code src/main/resources/images/}.
 *
 * <p>Images are loaded once and reused — avoids redundant disk I/O during
 * canvas repaints.</p>
 *
 * <p>Usage:
 * <pre>
 *   Image img = ImageManager.getImage("ship");   // loads images/ship.png
 * </pre>
 * </p>
 */
public class ImageManager {

    private static final String BASE_PATH = "/images/";
    private static final String EXTENSION = ".png";

    /** Cache: image name → Image instance */
    private static final Map<String, Image> cache = new HashMap<>();

    // Prevent instantiation
    private ImageManager() {}

    /**
     * Returns the {@link Image} for the given name, loading it on first access.
     *
     * @param name image file name without extension (e.g. {@code "ship"})
     * @return the loaded {@link Image}, or {@code null} if the resource is not found
     */
    public static Image getImage(String name) {
        return cache.computeIfAbsent(name, ImageManager::load);
    }

    /**
     Loads an image from the resources folder.

     * @param name image name without extension
     * @return loaded {@link Image} or {@code null} on failure
     */
    private static Image load(String name) {
        String path = BASE_PATH + name + EXTENSION;
        try {
            var stream = ImageManager.class.getResourceAsStream(path);
            Objects.requireNonNull(stream, "Image not found: " + path);
            return new Image(stream);
        } catch (Exception e) {
            pt.isec.pa.deepsea.model.DeepSeaLog.getInstance()
                    .log("[ImageManager] Could not load image: " + path);
            return null;
        }
    }

    /*
     * Clears the image cache (call if resources change at runtime).
     */
    public static void clearCache() {
        cache.clear();
    }
}