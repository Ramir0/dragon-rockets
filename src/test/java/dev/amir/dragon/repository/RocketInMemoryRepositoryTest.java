package dev.amir.dragon.repository;

import dev.amir.dragon.model.Rocket;
import dev.amir.dragon.model.RocketStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Rocket In Memory Repository Tests")
class RocketInMemoryRepositoryTest {
    private RocketRepository rocketRepository;

    @BeforeEach
    void setUp() {
        rocketRepository = new RocketInMemoryRepository();
    }

    @Test
    @DisplayName("Should insert a new rocket")
    void shouldInsertANewRocket() {
        Rocket newRocket = Rocket.builder()
                .name("NewRocket")
                .status(RocketStatus.ON_GROUND)
                .build();

        Rocket savedRocket = rocketRepository.save(newRocket);

        assertNotNull(savedRocket.getId());
        assertEquals(newRocket.getName(), savedRocket.getName());
        assertEquals(newRocket.getStatus(), savedRocket.getStatus());
    }

    @Test
    @DisplayName("Should update an existing rocket")
    void shouldUpdateAnExistingRocket() {
        Rocket newRocket = Rocket.builder()
                .name("NewRocket")
                .status(RocketStatus.ON_GROUND)
                .build();
        Rocket savedRocket = rocketRepository.save(newRocket);

        Rocket updatedRocket = rocketRepository.save(savedRocket.toBuilder()
                .status(RocketStatus.IN_SPACE)
                .build());

        assertEquals(savedRocket.getId(), updatedRocket.getId());
        assertEquals(savedRocket.getName(), updatedRocket.getName());
        assertEquals(RocketStatus.IN_SPACE, updatedRocket.getStatus());
    }

    @Test
    @DisplayName("Should throw exception when rocket ID does not exist")
    void shouldThrowExceptionWhenRocketIdDoesNotExist() {
        String fakeRocketId = UUID.randomUUID().toString();
        Rocket newRocket = Rocket.builder()
                .id(fakeRocketId)
                .name("NewRocket")
                .status(RocketStatus.ON_GROUND)
                .build();

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> rocketRepository.save(newRocket));
        assertEquals(String.format("Rocket with ID: %s does not exist", fakeRocketId), exception.getMessage());
    }

    @Test
    @DisplayName("Should find a rocket by ID")
    void shouldFindARocketById() {
        Rocket newRocket = Rocket.builder()
                .name("NewRocket")
                .status(RocketStatus.ON_GROUND)
                .build();
        Rocket savedRocket = rocketRepository.save(newRocket);

        Optional<Rocket> foundRocket = rocketRepository.findById(savedRocket.getId());

        assertTrue(foundRocket.isPresent());
        assertEquals(savedRocket.getId(), foundRocket.get().getId());
    }

    @Test
    @DisplayName("Should return empty when rocket ID does not exist")
    void shouldReturnEmptyWhenRocketIdDoesNotExist() {
        Rocket newRocket = Rocket.builder()
                .name("NewRocket")
                .status(RocketStatus.ON_GROUND)
                .build();
        rocketRepository.save(newRocket);

        Optional<Rocket> foundRocket = rocketRepository.findById(UUID.randomUUID().toString());

        assertTrue(foundRocket.isEmpty());
    }
}
