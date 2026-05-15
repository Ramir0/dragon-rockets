package dev.amir.dragon.service;

import dev.amir.dragon.exception.ResourceNotFoundException;
import dev.amir.dragon.model.Rocket;
import dev.amir.dragon.model.RocketStatus;
import dev.amir.dragon.repository.RocketRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@DisplayName("Rocket Service Tests")
@ExtendWith(MockitoExtension.class)
class RocketServiceTest {

    @Captor
    ArgumentCaptor<Rocket> rocketCaptor;

    @Mock
    private RocketRepository rocketRepository;

    private RocketService rocketService;

    @BeforeEach
    void setUp() {
        this.rocketService = new RocketService(rocketRepository);
    }

    @Test
    @DisplayName("Should create a new rocket")
    void shouldCreateANewRocket() {
        String rocketName = "Dragon 1";
        Rocket expected = Rocket.builder().name(rocketName).status(RocketStatus.ON_GROUND).build();
        when(rocketRepository.save(any())).thenReturn(expected);

        Rocket actual = rocketService.create(rocketName);

        assertEquals(expected, actual);
        verify(rocketRepository).save(rocketCaptor.capture());
        Rocket createdRocket = rocketCaptor.getValue();
        assertEquals(RocketStatus.ON_GROUND, createdRocket.getStatus());
        assertEquals(rocketName, createdRocket.getName());
    }

    @Test
    @DisplayName("Should change the current rocket status")
    void shouldChangeTheCurrentRocketStatus() {
        String rocketId = "RocketID";
        RocketStatus newStatus = RocketStatus.IN_SPACE;
        Rocket existingRocket = buildDefaultRocket(rocketId);
        when(rocketRepository.findById(anyString())).thenReturn(Optional.of(existingRocket));
        when(rocketRepository.save(any())).thenReturn(existingRocket.toBuilder().status(newStatus).build());

        Rocket result = rocketService.changeStatus(rocketId, newStatus);

        assertNotNull(result);
        assertEquals(newStatus, result.getStatus());
        verify(rocketRepository).findById(eq(rocketId));
        verify(rocketRepository).save(rocketCaptor.capture());
        assertEquals(newStatus, rocketCaptor.getValue().getStatus());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when rocket does not exist")
    void shouldThrowExceptionWhenRocketDoesNotExistWhileChangingRocketStatus() {
        String rocketId = "RocketID";
        RocketStatus newStatus = RocketStatus.IN_SPACE;
        when(rocketRepository.findById(anyString())).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> rocketService.changeStatus(rocketId, newStatus));
        assertEquals("Rocket with ID: RocketID was not found", exception.getMessage());
        verify(rocketRepository).findById(eq(rocketId));
        verify(rocketRepository, never()).save(any());
    }

    private Rocket buildDefaultRocket(String id) {
        return Rocket.builder()
                .id(id)
                .name("Dragon 1")
                .status(RocketStatus.ON_GROUND)
                .build();
    }
}
