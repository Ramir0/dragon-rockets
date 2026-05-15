package dev.amir.dragon.service;

import dev.amir.dragon.exception.BusinessRuleException;
import dev.amir.dragon.exception.ResourceNotFoundException;
import dev.amir.dragon.model.Mission;
import dev.amir.dragon.model.MissionStatus;
import dev.amir.dragon.model.Rocket;
import dev.amir.dragon.model.RocketStatus;
import dev.amir.dragon.repository.MissionRepository;
import dev.amir.dragon.repository.RocketRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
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

@DisplayName("Mission Service Tests")
@ExtendWith(MockitoExtension.class)
class MissionServiceTest {

    @Captor
    ArgumentCaptor<Mission> missionCaptor;

    @Mock
    private MissionRepository missionRepository;

    @Mock
    private RocketRepository rocketRepository;

    private MissionService missionService;

    @BeforeEach
    void setUp() {
        this.missionService = new MissionService(missionRepository, rocketRepository);
    }

    @Test
    @DisplayName("Should create a new mission")
    void shouldCreateANewMission() {
        String missionName = "Luna 1";
        Mission expected = Mission.builder().name(missionName).status(MissionStatus.SCHEDULED).build();
        when(missionRepository.save(any())).thenReturn(expected);

        Mission actual = missionService.create(missionName);

        assertEquals(expected, actual);
        verify(missionRepository).save(missionCaptor.capture());
        Mission createdMission = missionCaptor.getValue();
        assertEquals(MissionStatus.SCHEDULED, createdMission.getStatus());
        assertEquals(missionName, createdMission.getName());
    }

    @Test
    @DisplayName("Should change mission status successfully")
    void shouldChangeMissionStatusSuccessfully() {
        String missionId = "Mission ID";
        Mission existingMission = buildDefaultMission(missionId, MissionStatus.SCHEDULED);
        MissionStatus newStatus = MissionStatus.ENDED;
        when(missionRepository.findById(anyString())).thenReturn(Optional.of(existingMission));
        when(missionRepository.save(any())).thenReturn(existingMission.toBuilder().status(newStatus).build());

        Mission result = missionService.changeStatus(missionId, newStatus);

        assertNotNull(result);
        verify(missionRepository).findById(eq(missionId));
        verify(missionRepository).save(missionCaptor.capture());
        assertEquals(newStatus, missionCaptor.getValue().getStatus());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when mission ID does not exist")
    void shouldThrowExceptionWhenMissionIdDoesNotExistWhileSettingStatus() {
        String fakeMissionId = "FakeMissionId";
        MissionStatus newStatus = MissionStatus.ENDED;
        when(missionRepository.findById(anyString())).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> missionService.changeStatus(fakeMissionId, newStatus));
        assertEquals("Mission with ID: FakeMissionId was not found", exception.getMessage());
        verify(missionRepository).findById(eq(fakeMissionId));
        verify(missionRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw BusinessRuleException when setting SCHEDULED status with rockets")
    void shouldThrowExceptionWhenSettingScheduledStatusWithRockets() {
        String missionId = "Mission ID";
        Rocket rocket = buildDefaultRocket();
        Mission existingMission = buildDefaultMission(missionId, MissionStatus.PENDING, List.of(rocket));
        MissionStatus newStatus = MissionStatus.SCHEDULED;
        when(missionRepository.findById(missionId)).thenReturn(Optional.of(existingMission));

        BusinessRuleException exception = assertThrows(BusinessRuleException.class,
                () -> missionService.changeStatus(missionId, newStatus));
        assertEquals("Cannot set mission to SCHEDULED when rockets are assigned", exception.getMessage());
        verify(missionRepository).findById(eq(missionId));
        verify(missionRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw BusinessRuleException when setting PENDING status without rockets")
    void shouldThrowExceptionWhenSettingPendingStatusWithoutRockets() {
        String missionId = "Mission ID";
        Mission existingMission = buildDefaultMission(missionId, MissionStatus.SCHEDULED);
        MissionStatus newStatus = MissionStatus.PENDING;
        when(missionRepository.findById(missionId)).thenReturn(Optional.of(existingMission));

        BusinessRuleException exception = assertThrows(BusinessRuleException.class,
                () -> missionService.changeStatus(missionId, newStatus));
        assertEquals("Cannot set mission to PENDING without assigned rockets", exception.getMessage());
        verify(missionRepository).findById(eq(missionId));
        verify(missionRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw BusinessRuleException when setting IN_PROGRESS status without rockets")
    void shouldThrowExceptionWhenSettingInProgressStatusWithoutRockets() {
        String missionId = "Mission ID";
        Mission existingMission = buildDefaultMission(missionId, MissionStatus.SCHEDULED);
        MissionStatus newStatus = MissionStatus.IN_PROGRESS;
        when(missionRepository.findById(missionId)).thenReturn(Optional.of(existingMission));

        BusinessRuleException exception = assertThrows(BusinessRuleException.class,
                () -> missionService.changeStatus(missionId, newStatus));
        assertEquals("Cannot set mission to IN_PROGRESS without assigned rockets", exception.getMessage());
        verify(missionRepository).findById(eq(missionId));
        verify(missionRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw BusinessRuleException when setting IN_PROGRESS status with rockets IN_REPAIR")
    void shouldThrowExceptionWhenSettingInProgressStatusWithRocketsInRepair() {
        String missionId = "Mission ID";
        Rocket rocket = buildDefaultRocket();
        rocket = rocket.toBuilder().status(RocketStatus.IN_REPAIR).build();
        Mission existingMission = buildDefaultMission(missionId, MissionStatus.PENDING, List.of(rocket));
        MissionStatus newStatus = MissionStatus.IN_PROGRESS;
        when(missionRepository.findById(missionId)).thenReturn(Optional.of(existingMission));

        BusinessRuleException exception = assertThrows(BusinessRuleException.class,
                () -> missionService.changeStatus(missionId, newStatus));
        assertEquals("Cannot set mission to IN_PROGRESS when rockets are in repair", exception.getMessage());
        verify(missionRepository).findById(eq(missionId));
        verify(missionRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw BusinessRuleException when setting ENDED status with rockets")
    void shouldThrowExceptionWhenSettingEndedStatusWithRockets() {
        String missionId = "Mission ID";
        Rocket rocket = buildDefaultRocket();
        Mission existingMission = buildDefaultMission(missionId, MissionStatus.PENDING, List.of(rocket));
        MissionStatus newStatus = MissionStatus.ENDED;
        when(missionRepository.findById(missionId)).thenReturn(Optional.of(existingMission));

        BusinessRuleException exception = assertThrows(BusinessRuleException.class,
                () -> missionService.changeStatus(missionId, newStatus));
        assertEquals("Cannot set mission to ENDED when rockets are assigned", exception.getMessage());
        verify(missionRepository).findById(eq(missionId));
        verify(missionRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw BusinessRuleException when rocket already assigned to a mission")
    void shouldThrowBusinessRuleExceptionWhenRocketAlreadyAssignedToAMission() {
        String missionId = "Mission ID";
        String rocketId = "Rocket ID";
        Mission existingMission = buildDefaultMission(missionId, MissionStatus.SCHEDULED);
        when(missionRepository.findByRocketId(rocketId)).thenReturn(Optional.of(existingMission));

        BusinessRuleException exception = assertThrows(BusinessRuleException.class,
                () -> missionService.assignRocketToMission(missionId, rocketId));
        assertEquals("Rocket is already assigned to a mission", exception.getMessage());
        verify(missionRepository).findByRocketId(eq(rocketId));
        verify(missionRepository, never()).findById(eq(missionId));
        verify(rocketRepository, never()).findById(eq(rocketId));
    }

    @Test
    @DisplayName("Should throw BusinessRuleException when assigning to ended mission")
    void shouldThrowBusinessRuleExceptionWhenAssigningToEndedMission() {
        String missionId = "Mission ID";
        String rocketId = "Rocket ID";
        Mission existingMission = buildDefaultMission(missionId, MissionStatus.ENDED);
        when(missionRepository.findByRocketId(rocketId)).thenReturn(Optional.empty());
        when(missionRepository.findById(missionId)).thenReturn(Optional.of(existingMission));

        BusinessRuleException exception = assertThrows(BusinessRuleException.class,
                () -> missionService.assignRocketToMission(missionId, rocketId));
        assertEquals("Cannot assign rockets to an ended mission", exception.getMessage());
        verify(missionRepository).findByRocketId(eq(rocketId));
        verify(missionRepository).findById(eq(missionId));
        verify(rocketRepository, never()).findById(eq(rocketId));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when mission ID does not exist")
    void shouldThrowResourceNotFoundExceptionWhenMissionIdDoesNotExist() {
        String missionId = "MissionID";
        String rocketId = "RocketID";
        when(missionRepository.findByRocketId(rocketId)).thenReturn(Optional.empty());
        when(missionRepository.findById(missionId)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> missionService.assignRocketToMission(missionId, rocketId));
        assertEquals("Mission with ID: MissionID was not found", exception.getMessage());
        verify(missionRepository).findByRocketId(eq(rocketId));
        verify(missionRepository).findById(eq(missionId));
        verify(rocketRepository, never()).findById(any());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when rocket ID does not exist")
    void shouldThrowResourceNotFoundExceptionWhenRocketIdDoesNotExist() {
        String missionId = "MissionID";
        String rocketId = "RocketID";
        Mission existingMission = buildDefaultMission(missionId, MissionStatus.SCHEDULED);
        when(missionRepository.findByRocketId(rocketId)).thenReturn(Optional.empty());
        when(missionRepository.findById(missionId)).thenReturn(Optional.of(existingMission));
        when(rocketRepository.findById(rocketId)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> missionService.assignRocketToMission(missionId, rocketId));
        assertEquals("Rocket with ID: RocketID was not found", exception.getMessage());
        verify(missionRepository).findByRocketId(eq(rocketId));
        verify(missionRepository).findById(eq(missionId));
        verify(rocketRepository).findById(eq(rocketId));
    }

    @Test
    @DisplayName("Should update mission status to PENDING when rocket in repair")
    void shouldUpdateMissionStatusToPendingWhenRocketInRepair() {
        String missionId = "Mission ID";
        String rocketId = "Rocket ID";
        Mission existingMission = buildDefaultMission(missionId, MissionStatus.SCHEDULED);
        Rocket existingRocket = buildDefaultRocket().toBuilder().status(RocketStatus.IN_REPAIR).build();
        when(missionRepository.findByRocketId(rocketId)).thenReturn(Optional.empty());
        when(missionRepository.findById(missionId)).thenReturn(Optional.of(existingMission));
        when(rocketRepository.findById(rocketId)).thenReturn(Optional.of(existingRocket));
        when(missionRepository.save(any(Mission.class))).thenReturn(existingMission);

        missionService.assignRocketToMission(missionId, rocketId);

        verify(missionRepository).findByRocketId(eq(rocketId));
        verify(missionRepository).findById(eq(missionId));
        verify(rocketRepository).findById(eq(rocketId));
        verify(missionRepository).save(any(Mission.class));
    }

    @Test
    @DisplayName("Should update mission status to IN_PROGRESS when rocket assigned")
    void shouldUpdateMissionStatusToInProgressWhenRocketAssigned() {
        String missionId = "Mission ID";
        String rocketId = "Rocket ID";
        Mission existingMission = buildDefaultMission(missionId, MissionStatus.SCHEDULED);
        Rocket existingRocket = buildDefaultRocket();
        when(missionRepository.findByRocketId(rocketId)).thenReturn(Optional.empty());
        when(missionRepository.findById(missionId)).thenReturn(Optional.of(existingMission));
        when(rocketRepository.findById(rocketId)).thenReturn(Optional.of(existingRocket));
        when(missionRepository.save(any(Mission.class))).thenReturn(existingMission);

        missionService.assignRocketToMission(missionId, rocketId);

        verify(missionRepository).findByRocketId(eq(rocketId));
        verify(missionRepository).findById(eq(missionId));
        verify(rocketRepository).findById(eq(rocketId));
        verify(missionRepository).save(any(Mission.class));
    }

    private Mission buildDefaultMission(String id, MissionStatus status) {
        return buildDefaultMission(id, status, List.of());
    }

    private Mission buildDefaultMission(String id, MissionStatus status, List<Rocket> rockets) {
        return Mission.builder()
                .id(id)
                .name("Luna 1")
                .status(status)
                .rockets(rockets)
                .build();
    }

    private Rocket buildDefaultRocket() {
        return Rocket.builder()
                .id("Rocket ID")
                .name("Dragon 1")
                .status(RocketStatus.ON_GROUND)
                .build();
    }
}
