package dev.amir.dragon.repository;

import dev.amir.dragon.model.Mission;
import dev.amir.dragon.model.MissionStatus;
import dev.amir.dragon.model.Rocket;
import dev.amir.dragon.model.RocketStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MissionInMemoryRepositoryTest {
    private MissionRepository missionRepository;

    @BeforeEach
    void setUp() {
        missionRepository = new MissionInMemoryRepository();
    }

    @Test
    @DisplayName("Should insert a new mission")
    void shouldInsertANewMission() {
        Mission newMission = Mission.builder()
                .name("NewMission")
                .status(MissionStatus.SCHEDULED)
                .build();

        Mission savedMission = missionRepository.save(newMission);

        assertNotNull(savedMission.getId());
        assertEquals(newMission.getName(), savedMission.getName());
        assertEquals(newMission.getStatus(), savedMission.getStatus());
        assertTrue(savedMission.getRockets().isEmpty());
    }

    @Test
    @DisplayName("Should update an existing mission")
    void shouldUpdateAnExistingMission() {
        Mission newMission = Mission.builder()
                .name("NewMission")
                .status(MissionStatus.SCHEDULED)
                .build();
        Mission savedMission = missionRepository.save(newMission);

        Mission updatedMission = missionRepository.save(savedMission.toBuilder()
                .status(MissionStatus.ENDED)
                .build());

        assertEquals(savedMission.getId(), updatedMission.getId());
        assertEquals(savedMission.getName(), updatedMission.getName());
        assertEquals(MissionStatus.ENDED, updatedMission.getStatus());
        assertTrue(updatedMission.getRockets().isEmpty());
    }

    @Test
    @DisplayName("Should throw exception when mission ID does not exist")
    void shouldThrowExceptionWhenMissionIdDoesNotExist() {
        String fakeMissionId = UUID.randomUUID().toString();
        Mission newMission = Mission.builder()
                .id(fakeMissionId)
                .name("NewMission")
                .status(MissionStatus.SCHEDULED)
                .build();

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> missionRepository.save(newMission));
        assertEquals(String.format("Mission with ID: %s does not exist", fakeMissionId), exception.getMessage());
    }

    @Test
    @DisplayName("Should find a mission by ID")
    void shouldFindAMissionById() {
        Mission newMission = Mission.builder()
                .name("NewMission")
                .status(MissionStatus.SCHEDULED)
                .build();
        Mission savedMission = missionRepository.save(newMission);

        Optional<Mission> foundMission = missionRepository.findById(savedMission.getId());

        assertTrue(foundMission.isPresent());
        assertEquals(savedMission.getId(), foundMission.get().getId());
    }

    @Test
    @DisplayName("Should return empty when mission ID does not exist")
    void shouldReturnEmptyWhenMissionIdDoesNotExist() {
        Mission newMission = Mission.builder()
                .name("NewMission")
                .status(MissionStatus.SCHEDULED)
                .build();
        missionRepository.save(newMission);

        Optional<Mission> foundMission = missionRepository.findById(UUID.randomUUID().toString());

        assertTrue(foundMission.isEmpty());
    }

    @Test
    @DisplayName("Should find a mission by rocket ID")
    void shouldFindAMissionByRocketId() {
        Rocket rocket = Rocket.builder()
                .id(UUID.randomUUID().toString())
                .name("NewRocket")
                .status(RocketStatus.ON_GROUND)
                .build();
        Mission newMission = Mission.builder()
                .name("NewMission")
                .status(MissionStatus.SCHEDULED)
                .addRocket(rocket)
                .build();
        Mission savedMission = missionRepository.save(newMission);

        Optional<Mission> foundMission = missionRepository.findByRocketId(rocket.getId());

        assertTrue(foundMission.isPresent());
        assertEquals(savedMission.getId(), foundMission.get().getId());
    }

    @Test
    @DisplayName("Should return empty when rocket ID does not exist")
    void shouldReturnEmptyWhenRocketIdDoesNotExist() {
        Mission newMission = Mission.builder()
                .name("NewMission")
                .status(MissionStatus.SCHEDULED)
                .build();
        missionRepository.save(newMission);

        Optional<Mission> foundMission = missionRepository.findByRocketId(UUID.randomUUID().toString());

        assertTrue(foundMission.isEmpty());
    }

    @Test
    @DisplayName("Should return empty list when there is no saved mission")
    void shouldReturnEmptyListWhenThereIsNoSavedMission() {
        List<Mission> allMissions = missionRepository.findAll();

        assertTrue(allMissions.isEmpty());
    }

    @Test
    @DisplayName("Should find all saved mission")
    void shouldFindAllSavedMission() {
        Mission mission1 = Mission.builder()
                .name("NewMission1")
                .status(MissionStatus.SCHEDULED)
                .build();
        missionRepository.save(mission1);
        Mission mission2 = Mission.builder()
                .name("NewMission2")
                .status(MissionStatus.ENDED)
                .build();
        missionRepository.save(mission2);

        List<Mission> allMissions = missionRepository.findAll();

        assertEquals(2, allMissions.size());
        assertTrue(allMissions.stream().map(Mission::getName)
                .anyMatch(missionName -> missionName.equals(mission1.getName())));
        assertTrue(allMissions.stream().map(Mission::getName)
                .anyMatch(missionName -> missionName.equals(mission2.getName())));
    }
}
