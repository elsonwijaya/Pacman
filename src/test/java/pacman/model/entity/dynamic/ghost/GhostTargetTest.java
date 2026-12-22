package pacman.model.entity.dynamic.ghost;

import org.junit.jupiter.api.Test;
import pacman.model.entity.dynamic.ghost.strategy.ClydeChaseStrategy;
import pacman.model.entity.dynamic.ghost.strategy.InkyChaseStrategy;
import pacman.model.entity.dynamic.physics.Direction;
import pacman.model.entity.dynamic.physics.Vector2D;
import pacman.model.factories.GhostFactory;
import pacman.model.factories.RenderableType;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GhostTargetTest {

    @Test
    void inkyTargetsTheFarSideOfPacmanFromBlinky() {
        Ghost blinky = ghost(RenderableType.BLINKY, 100, 100);
        Ghost inky = ghost(RenderableType.INKY, 300, 300);
        inky.update(new Vector2D(200, 200), Direction.RIGHT);

        // two tiles ahead of Pac-Man is (232, 200), and the target is as far beyond it as Blinky is before it
        double expectedX = 2 * 232 - blinky.getPosition().getX();
        double expectedY = 2 * 200 - blinky.getPosition().getY();
        assertPosition(expectedX, expectedY, new InkyChaseStrategy().getTargetPosition(inky));
    }

    @Test
    void clydeChasesFromFarAway() {
        Ghost clyde = ghost(RenderableType.CLYDE, 0, 0);
        clyde.update(new Vector2D(200, 200), Direction.LEFT);

        assertPosition(200, 200, new ClydeChaseStrategy().getTargetPosition(clyde));
    }

    @Test
    void clydeRetreatsToHisCornerWhenClose() {
        Ghost clyde = ghost(RenderableType.CLYDE, 200, 200);
        clyde.update(new Vector2D(210, 210), Direction.LEFT);

        Vector2D corner = clyde.getTargetCorner();
        assertPosition(corner.getX(), corner.getY(), new ClydeChaseStrategy().getTargetPosition(clyde));
    }

    private static Ghost ghost(char type, double x, double y) {
        return (Ghost) new GhostFactory(type).createRenderable(new Vector2D(x, y));
    }

    private static void assertPosition(double x, double y, Vector2D actual) {
        assertEquals(x, actual.getX(), 1e-9);
        assertEquals(y, actual.getY(), 1e-9);
    }
}
