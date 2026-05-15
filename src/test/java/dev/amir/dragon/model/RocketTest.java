package dev.amir.dragon.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

@DisplayName("Rocket Entity Tests")
class RocketTest {
    @Test
    @DisplayName("Should create rocket with builder")
    void shouldCreateRocketWithBuilder() {
        Rocket rocket = Rocket.builder()
                .id("rocket-1")
                .name("Dragon 1")
                .status(RocketStatus.ON_GROUND)
                .build();

        assertEquals("rocket-1", rocket.getId());
        assertEquals("Dragon 1", rocket.getName());
        assertEquals(RocketStatus.ON_GROUND, rocket.getStatus());
    }

    @Test
    @DisplayName("Should create rocket with null fields")
    void shouldCreateRocketWithNullFields() {
        Rocket rocket = Rocket.builder().build();

        assertNull(rocket.getId());
        assertNull(rocket.getName());
        assertNull(rocket.getStatus());
    }

    @Test
    @DisplayName("Should create copy of rocket")
    void shouldCreateCopyOfRocket() {
        Rocket original = Rocket.builder()
                .id("rocket-1")
                .name("Dragon 1")
                .status(RocketStatus.ON_GROUND)
                .build();

        Rocket copy = Rocket.copyOf(original);

        assertEquals(original.getId(), copy.getId());
        assertEquals(original.getName(), copy.getName());
        assertEquals(original.getStatus(), copy.getStatus());
        assertNotNull(copy);
    }

    @Test
    @DisplayName("Should update rocket with toBuilder")
    void shouldUpdateRocketWithToBuilder() {
        Rocket original = Rocket.builder()
                .id("rocket-1")
                .name("Dragon 1")
                .status(RocketStatus.ON_GROUND)
                .build();

        Rocket updated = original.toBuilder()
                .status(RocketStatus.IN_SPACE)
                .build();

        assertEquals("rocket-1", updated.getId());
        assertEquals("Dragon 1", updated.getName());
        assertEquals(RocketStatus.IN_SPACE, updated.getStatus());
    }

    @Test
    @DisplayName("Should implement equals and hashCode based on id")
    void shouldImplementEqualsAndHashCodeBasedOnId() {
        Rocket rocket1 = Rocket.builder()
                .id("rocket-1")
                .name("Dragon 1")
                .status(RocketStatus.ON_GROUND)
                .build();

        Rocket rocket2 = Rocket.builder()
                .id("rocket-1")
                .name("Different Name")
                .status(RocketStatus.IN_SPACE)
                .build();

        Rocket rocket3 = Rocket.builder()
                .id("rocket-2")
                .name("Dragon 1")
                .status(RocketStatus.ON_GROUND)
                .build();

        assertEquals(rocket1, rocket2);
        assertEquals(rocket1.hashCode(), rocket2.hashCode());
        assertNotEquals(rocket1, rocket3);
    }
}
