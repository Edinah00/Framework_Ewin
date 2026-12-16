package mg.itu.FrameworkEwin.listeners;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

class FrontControllerInitListenerTest {

    public static class FirstController {
    }

    public static class SecondController {
    }

    public static class BrokenController {
        public BrokenController() {
            throw new IllegalStateException("boom");
        }
    }

    @Test
    void shouldCreateOneInstancePerControllerClassAtStartup() throws Exception {
        Map<Class<?>, Object> instances = FrontControllerInitListener.createControllerInstances(
                List.of(FirstController.class.getName(), SecondController.class.getName()));

        assertEquals(2, instances.size());
        assertNotNull(instances.get(FirstController.class));
        assertNotNull(instances.get(SecondController.class));
        assertSame(instances.get(FirstController.class), instances.get(FirstController.class));
        assertSame(instances.get(SecondController.class), instances.get(SecondController.class));
    }

    @Test
    void shouldReuseTheSameControllerInstanceAcrossRoutes() throws Exception {
        Map<Class<?>, Object> instances = FrontControllerInitListener.createControllerInstances(
                List.of(FirstController.class.getName()));

        Object instance = instances.get(FirstController.class);
        assertSame(instance, instances.get(FirstController.class));
    }

    @Test
    void shouldFailFastWhenControllerCreationFailsAtStartup() {
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> FrontControllerInitListener.createControllerInstances(List.of(BrokenController.class.getName())));

        assertEquals("Echec de l'initialisation du Framework Ewin : impossible d'instancier le contrôleur \""
                + BrokenController.class.getName() + "\".", exception.getMessage());
    }
}
