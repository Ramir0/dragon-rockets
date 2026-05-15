package dev.amir.dragon.model;

import java.util.Objects;

public final class Rocket {
    private final String id;
    private final String name;
    private final RocketStatus status;

    private Rocket(String id, String name, RocketStatus status) {
        this.id = id;
        this.name = name;
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public RocketStatus getStatus() {
        return status;
    }

    public Builder toBuilder() {
        return new Builder(id, name, status);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Rocket rocket = (Rocket) o;
        return Objects.equals(id, rocket.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    public static Builder builder() {
        return new Builder();
    }

    public static Rocket copyOf(Rocket rocket) {
        Objects.requireNonNull(rocket, "Rocket cannot be null");
        return new Builder(rocket.id, rocket.name, rocket.status).build();
    }

    public static class Builder {
        private String id;
        private String name;
        private RocketStatus status;

        public Builder() {
        }

        private Builder(String id, String name, RocketStatus status) {
            this.id = id;
            this.name = name;
            this.status = status;
        }

        public Builder id(String id) {
            this.id = id;
            return this;
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder status(RocketStatus status) {
            this.status = status;
            return this;
        }

        public Rocket build() {
            return new Rocket(id, name, status);
        }
    }
}
