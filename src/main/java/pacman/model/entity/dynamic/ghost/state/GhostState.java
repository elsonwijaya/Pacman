package pacman.model.entity.dynamic.ghost.state;

import pacman.model.entity.dynamic.ghost.Ghost;
import pacman.model.entity.dynamic.ghost.GhostMode;
import pacman.model.entity.dynamic.physics.Vector2D;

public interface GhostState {
    void enterState(Ghost ghost);
    void handlePowerPelletEaten(Ghost ghost);
    void handleFrightenedDone(Ghost ghost, GhostMode resumeMode);
    void handleStateChange(Ghost ghost, GhostMode nextMode);

    static GhostState forMode(GhostMode mode) {
        return switch (mode) {
            case CHASE -> new ChaseState();
            case SCATTER -> new ScatterState();
            case FRIGHTENED -> new FrightenedState();
        };
    }
}
