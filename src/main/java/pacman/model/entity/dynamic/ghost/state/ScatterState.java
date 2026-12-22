package pacman.model.entity.dynamic.ghost.state;

import pacman.model.entity.dynamic.ghost.Ghost;
import pacman.model.entity.dynamic.ghost.GhostMode;
import pacman.model.entity.dynamic.physics.Vector2D;

public class ScatterState implements GhostState {
    @Override
    public void enterState(Ghost ghost) {
        ghost.setGhostMode(GhostMode.SCATTER);
    }

    @Override
    public void handlePowerPelletEaten(Ghost ghost) {
        ghost.setGhostState(new FrightenedState());
    }

    @Override
    public void handleFrightenedDone(Ghost ghost, GhostMode resumeMode) {
        //None
    }

    @Override
    public void handleStateChange(Ghost ghost, GhostMode nextMode) {
        ghost.setGhostState(GhostState.forMode(nextMode));
    }
}
