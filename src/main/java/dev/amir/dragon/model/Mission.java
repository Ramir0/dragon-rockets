package dev.amir.dragon.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class Mission {
    private final String id;
    private final String name;
    private final MissionStatus status;
    private final List<Rocket> rockets;

    private Mission(String id, String name, MissionStatus status, List<Rocket> rockets) {
        this.id = id;
        this.name = name;
        this.status = status;
        this.rockets = rockets != null ? List.copyOf(rockets) : List.of();
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public MissionStatus getStatus() {
        return status;
    }

    public List<Rocket> getRockets() {
        return rockets;
    }

    public Builder toBuilder() {
        return new Builder(id, name, status, rockets);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Mission mission = (Mission) o;
        return Objects.equals(id, mission.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    public static Builder builder() {
        return new Builder();
    }

    public static Mission copyOf(Mission mission) {
        Objects.requireNonNull(mission, "Mission cannot be null");
        return new Builder(mission.id, mission.name, mission.status, mission.rockets).build();
    }

    public static class Builder {
        private String id;
        private String name;
        private MissionStatus status;
        private List<Rocket> rockets = new ArrayList<>();

        public Builder() {
        }

        private Builder(String id, String name, MissionStatus status, List<Rocket> rockets) {
            this.id = id;
            this.name = name;
            this.status = status;
            this.rockets = rockets != null ? new ArrayList<>(rockets) : new ArrayList<>();
        }

        public Builder id(String id) {
            this.id = id;
            return this;
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder status(MissionStatus status) {
            this.status = status;
            return this;
        }

        public Builder rockets(List<Rocket> rockets) {
            this.rockets.clear();
            if (rockets != null) {
                this.rockets.addAll(rockets);
            }
            return this;
        }

        public Builder addRocket(Rocket rocket) {
            if (rocket != null) {
                this.rockets.add(rocket);
            }
            return this;
        }

        public Mission build() {
            return new Mission(id, name, status, rockets);
        }
    }
}
