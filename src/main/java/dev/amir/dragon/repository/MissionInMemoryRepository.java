package dev.amir.dragon.repository;

import dev.amir.dragon.model.Mission;
import dev.amir.dragon.model.Rocket;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

public class MissionInMemoryRepository implements MissionRepository {
    private final Map<String, Mission> missionById = new HashMap<>();
    private final Map<String, Mission> missionByRocketId = new HashMap<>();

    @Override
    public Mission save(Mission mission) {
        if (mission.getId() == null) {
            return insert(mission);
        }
        if (!missionById.containsKey(mission.getId())) {
            throw new IllegalArgumentException(String.format("Mission with ID: %s does not exist", mission.getId()));
        }
        return update(mission);
    }

    @Override
    public Optional<Mission> findById(String id) {
        Mission mission = missionById.get(id);
        return mission != null ? Optional.of(Mission.copyOf(mission)) : Optional.empty();
    }

    @Override
    public Optional<Mission> findByRocketId(String rocketId) {
        Mission mission = missionByRocketId.get(rocketId);
        return mission != null ? Optional.of(Mission.copyOf(mission)) : Optional.empty();
    }

    @Override
    public List<Mission> findAll() {
        return missionById.values().stream()
                .map(Mission::copyOf)
                .collect(Collectors.toList());
    }

    private Mission insert(Mission mission) {
        String id = UUID.randomUUID().toString();
        Mission savedMission = createSavedMission(id, mission);
        missionById.put(id, savedMission);
        updateRocketIndex(savedMission);
        return savedMission;
    }

    private Mission update(Mission mission) {
        Mission savedMission = createSavedMission(mission.getId(), mission);
        missionById.put(savedMission.getId(), savedMission);
        updateRocketIndex(savedMission);
        return savedMission;
    }

    private Mission createSavedMission(String id, Mission mission) {
        return Mission.builder()
                .id(id)
                .name(mission.getName())
                .status(mission.getStatus())
                .rockets(mission.getRockets())
                .build();
    }

    private void updateRocketIndex(Mission mission) {
        missionByRocketId.clear();
        mission.getRockets().forEach(rocket -> missionByRocketId.put(rocket.getId(), mission));
    }
}
