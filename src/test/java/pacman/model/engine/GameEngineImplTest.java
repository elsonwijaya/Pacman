package pacman.model.engine;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pacman.model.engine.observer.GameState;
import pacman.model.entity.Renderable;
import pacman.model.entity.dynamic.ghost.Ghost;
import pacman.model.entity.dynamic.ghost.GhostMode;
import pacman.model.entity.dynamic.ghost.GhostType;
import pacman.model.entity.dynamic.physics.Vector2D;
import pacman.model.entity.dynamic.player.Pacman;
import pacman.model.entity.staticentity.collectable.Collectable;
import pacman.model.entity.staticentity.collectable.PowerPellet;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Plays the game without a window, on a map that keeps the ghosts away from Pac-Man.
 * Test levels have 4s of scatter, 2s of chase and 3s of frightened, at 30 ticks a second.
 */
class GameEngineImplTest {

    private static final int SCATTER_TICKS = 4 * 30;
    private static final int CHASE_TICKS = 2 * 30;
    private static final int FRIGHTENED_TICKS = 3 * 30;

    private final List<GameState> states = new ArrayList<>();
    private GameEngineImpl engine;

    @BeforeEach
    void startGame() {
        engine = new GameEngineImpl("/test-config.json");
        engine.registerObserver(states::add);
        engine.startGame();
        skipReadyScreen();
    }

    @Test
    void ghostsAlternateBetweenScatterAndChase() {
        assertModeLasts(GhostMode.SCATTER, SCATTER_TICKS);
        assertModeLasts(GhostMode.CHASE, CHASE_TICKS);
        assertModeLasts(GhostMode.SCATTER, SCATTER_TICKS);
        assertModeLasts(GhostMode.CHASE, CHASE_TICKS);
    }

    @Test
    void chaseResumesWhereItStoppedAfterAPowerPellet() {
        tick(SCATTER_TICKS + 20);
        eatPowerPellet();

        assertModeLasts(GhostMode.FRIGHTENED, FRIGHTENED_TICKS);
        assertModeLasts(GhostMode.CHASE, CHASE_TICKS - 20);
        assertModeLasts(GhostMode.SCATTER, SCATTER_TICKS);
        assertModeLasts(GhostMode.CHASE, CHASE_TICKS);
    }

    @Test
    void eatenGhostRejoinsTheOthers() {
        tick(SCATTER_TICKS + 20);
        eatPowerPellet();
        tick(10);
        Ghost eaten = ghost(GhostType.PINKY);
        eaten.collideWith(engine.getCurrentLevel(), pacman());

        assertEquals(GhostMode.CHASE, eaten.getGhostMode());
        tick(FRIGHTENED_TICKS - 10);
        assertModeLasts(GhostMode.CHASE, CHASE_TICKS - 20);
        assertModeLasts(GhostMode.SCATTER, SCATTER_TICKS);
    }

    @Test
    void losingALifeRestartsTheGhostTimers() {
        tick(SCATTER_TICKS + 20);
        eatPowerPellet();
        tick(10);
        engine.getCurrentLevel().handleLoseLife();
        skipReadyScreen();

        assertModeLasts(GhostMode.SCATTER, SCATTER_TICKS);
        assertModeLasts(GhostMode.CHASE, CHASE_TICKS);
    }

    @Test
    void frightenedGhostsUseTheirConfiguredSpeed() {
        Ghost blinky = ghost(GhostType.BLINKY);
        assertEquals(1.5, distanceMovedInOneTick(blinky), 1e-9);
        eatPowerPellet();
        assertEquals(1.0, distanceMovedInOneTick(blinky), 1e-9);
        tick(FRIGHTENED_TICKS);
        assertEquals(1.5, distanceMovedInOneTick(blinky), 1e-9);
    }

    @Test
    void livesCarryOverToTheNextLevel() {
        engine.getCurrentLevel().handleLoseLife();
        assertEquals(2, engine.getCurrentLevel().getNumLives());

        var firstLevel = engine.getCurrentLevel();
        for (Renderable renderable : List.copyOf(engine.getRenderables())) {
            if (renderable instanceof Collectable collectable) {
                eat(collectable);
            }
        }
        tick(1);

        assertEquals(false, firstLevel == engine.getCurrentLevel());
        assertEquals(2, engine.getCurrentLevel().getNumLives());
    }

    @Test
    void gameOverIsAnnouncedOnce() {
        for (int life = 0; life < 3; life++) {
            engine.getCurrentLevel().handleLoseLife();
            skipReadyScreen();
        }
        tick(50);

        assertEquals(1, states.stream().filter(state -> state == GameState.GAME_OVER).count());
    }

    private void skipReadyScreen() {
        tick(101);
    }

    private void tick(int times) {
        for (int i = 0; i < times; i++) {
            engine.tick();
        }
    }

    private void assertModeLasts(GhostMode mode, int ticks) {
        for (int i = 0; i < ticks; i++) {
            engine.tick();
            for (Ghost ghost : ghosts()) {
                assertEquals(mode, ghost.getGhostMode(), ghost.getGhostType() + " on tick " + i);
            }
        }
    }

    private double distanceMovedInOneTick(Ghost ghost) {
        Vector2D before = ghost.getPosition();
        engine.tick();
        return Vector2D.calculateEuclideanDistance(before, ghost.getPosition());
    }

    private void eatPowerPellet() {
        eat(find(PowerPellet.class).get(0));
    }

    private void eat(Collectable collectable) {
        engine.getCurrentLevel().collect(collectable);
        collectable.collect();
    }

    private Pacman pacman() {
        return find(Pacman.class).get(0);
    }

    private List<Ghost> ghosts() {
        return find(Ghost.class);
    }

    private Ghost ghost(GhostType type) {
        return ghosts().stream().filter(ghost -> ghost.getGhostType() == type).findFirst().orElseThrow();
    }

    private <T> List<T> find(Class<T> type) {
        return engine.getRenderables().stream().filter(type::isInstance).map(type::cast).toList();
    }
}
