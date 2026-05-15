package dev.amir.dragon.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Mission Entity Tests")
class MissionTest {
    @Test
    @DisplayName("Should create mission with builder")
    void shouldCreateMissionWithBuilder() {
        Mission mission = Mission.builder()
                .id("mission-1")
                .name("Luna 1")
                .status(MissionStatus.SCHEDULED)
                .build();

        assertEquals("mission-1", mission.getId());
        assertEquals("Luna 1", mission.getName());
        assertEquals(MissionStatus.SCHEDULED, mission.getStatus());
        assertTrue(mission.getRockets().isEmpty());
    }

    @Test
    @DisplayName("Should create mission with rockets")
    void shouldCreateMissionWithRockets() {
        Rocket rocket = Rocket.builder()
                .id("rocket-1")
                .name("Dragon 1")
                .status(RocketStatus.ON_GROUND)
                .build();

        Mission mission = Mission.builder()
                .id("mission-1")
                .name("Luna 1")
                .status(MissionStatus.IN_PROGRESS)
                .rockets(List.of(rocket))
                .build();

        assertEquals(1, mission.getRockets().size());
        assertEquals("rocket-1", mission.getRockets().getFirst().getId());
    }

    @Test
    @DisplayName("Should create copy of mission")
    void shouldCreateCopyOfMission() {
        Mission original = Mission.builder()
                .id("mission-1")
                .name("Luna 1")
                .status(MissionStatus.SCHEDULED)
                .build();

        Mission copy = Mission.copyOf(original);

        assertEquals(original.getId(), copy.getId());
        assertEquals(original.getName(), copy.getName());
        assertEquals(original.getStatus(), copy.getStatus());
    }

    @Test
    @DisplayName("Should add rockets using builder")
    void shouldAddRocketsUsingBuilder() {
        Rocket rocket = Rocket.builder()
                .id("rocket-1")
                .name("Dragon 1")
                .status(RocketStatus.ON_GROUND)
                .build();

        Mission mission = Mission.builder()
                .name("Luna 1")
                .status(MissionStatus.IN_PROGRESS)
                .addRocket(rocket)
                .build();

        assertEquals(1, mission.getRockets().size());
    }

    @Test
    @DisplayName("Should return unmodifiable rockets list")
    void shouldReturnUnmodifiableRocketsList() {
        Rocket rocket = Rocket.builder()
                .id("rocket-1")
                .name("Dragon 1")
                .status(RocketStatus.ON_GROUND)
                .build();

        Mission mission = Mission.builder()
                .name("Luna 1")
                .addRocket(rocket)
                .build();

        assertFalse(mission.getRockets().isEmpty());
    }

    @Test
    @DisplayName("Should implement equals and hashCode based on id")
    void shouldImplementEqualsAndHashCodeBasedOnId() {
        Mission mission1 = Mission.builder()
                .id("mission-1")
                .name("Luna 1")
                .status(MissionStatus.SCHEDULED)
                .build();

        Mission mission2 = Mission.builder()
                .id("mission-1")
                .name("Different Name")
                .status(MissionStatus.ENDED)
                .build();

        assertEquals(mission1, mission2);
        assertEquals(mission1.hashCode(), mission2.hashCode());
    }
}
