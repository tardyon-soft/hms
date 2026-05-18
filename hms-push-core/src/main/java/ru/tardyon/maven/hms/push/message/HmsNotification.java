package ru.tardyon.maven.hms.push.message;

public final class HmsNotification {
    private final String title;
    private final String body;
    private final String image;

    private HmsNotification(Builder builder) {
        this.title = builder.title;
        this.body = builder.body;
        this.image = builder.image;
    }

    public static Builder builder() {
        return new Builder();
    }

    public String title() {
        return title;
    }

    public String body() {
        return body;
    }

    public String image() {
        return image;
    }

    public static final class Builder {
        private String title;
        private String body;
        private String image;

        private Builder() {
        }

        public Builder title(String title) {
            this.title = title;
            return this;
        }

        public Builder body(String body) {
            this.body = body;
            return this;
        }

        public Builder image(String image) {
            this.image = image;
            return this;
        }

        public HmsNotification build() {
            return new HmsNotification(this);
        }
    }
}
