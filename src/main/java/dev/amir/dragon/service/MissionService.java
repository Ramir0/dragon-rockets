package dev.amir.dragon.service;

import dev.amir.dragon.exception.BusinessRuleException;
import dev.amir.dragon.exception.ResourceNotFoundException;
import dev.amir.dragon.model.Mission;
import dev.amir.dragon.model.MissionStatus;
import dev.amir.dragon.model.Rocket;
import dev.amir.dragon.model.RocketStatus;
import dev.amir.dragon.repository.MissionRepository;
import dev.amir.dragon.repository.RocketRepository;

import java.util.List;

public class MissionService {
    private final MissionRepository missionRepository;
    private final RocketRepository rocketRepository;

    public MissionService(MissionRepository missionRepository, RocketRepository rocketRepository) {
        this.missionRepository = missionRepository;
        this.rocketRepository = rocketRepository;
    }

    public Mission create(String name) {
        Mission newMission = Mission.builder()
                .name(name)
                .status(MissionStatus.SCHEDULED)
                .build();
        return missionRepository.save(newMission);
    }

    public Mission changeStatus(String missionId, MissionStatus newStatus) {
        Mission existingMission = missionRepository.findById(missionId)
                .orElseThrow(() -> new ResourceNotFoundException("Mission", missionId));
        validateStatusTransition(existingMission, newStatus);
        return missionRepository.save(existingMission.toBuilder().status(newStatus).build());
    }

    public void assignRocketToMission(String missionId, String rocketId) {
        if (missionRepository.findByRocketId(rocketId).isPresent()) {
            throw new BusinessRuleException("Rocket is already assigned to a mission");
        }

        Mission mission = missionRepository.findById(missionId)
                .orElseThrow(() -> new ResourceNotFoundException("Mission", missionId));
        if (mission.getStatus() == MissionStatus.ENDED) {
            throw new BusinessRuleException("Cannot assign rockets to an ended mission");
        }
        Rocket rocket = rocketRepository.findById(rocketId)
                .orElseThrow(() -> new ResourceNotFoundException("Rocket", rocketId));

        Mission updatedMission = mission.toBuilder()
                .addRocket(rocket)
                .status(determineMissionStatus(mission.getRockets(), rocket))
                .build();
        missionRepository.save(updatedMission);
    }

    private MissionStatus determineMissionStatus(List<Rocket> currentRockets, Rocket newRocket) {
        List<Rocket> allRockets = new java.util.ArrayList<>(currentRockets);
        allRockets.add(newRocket);
        return hasRocketsInRepair(allRockets) ? MissionStatus.PENDING : MissionStatus.IN_PROGRESS;
    }

    private void validateStatusTransition(Mission mission, MissionStatus newStatus) {
        List<Rocket> rockets = mission.getRockets();

        switch (newStatus) {
            case SCHEDULED -> {
                if (!rockets.isEmpty()) {
                    throw new BusinessRuleException("Cannot set mission to SCHEDULED when rockets are assigned");
                }
            }
            case PENDING -> {
                if (rockets.isEmpty()) {
                    throw new BusinessRuleException("Cannot set mission to PENDING without assigned rockets");
                }
            }
            case IN_PROGRESS -> {
                if (rockets.isEmpty()) {
                    throw new BusinessRuleException("Cannot set mission to IN_PROGRESS without assigned rockets");
                }
                if (hasRocketsInRepair(rockets)) {
                    throw new BusinessRuleException("Cannot set mission to IN_PROGRESS when rockets are in repair");
                }
            }
            case ENDED -> {
                if (!rockets.isEmpty()) {
                    throw new BusinessRuleException("Cannot set mission to ENDED when rockets are assigned");
                }
            }
        }
    }

    private boolean hasRocketsInRepair(List<Rocket> rockets) {
        return rockets.stream()
                .anyMatch(rocket -> rocket.getStatus() == RocketStatus.IN_REPAIR);
    }
}
