package ru.tardyon.maven.hms.push.message.android;

public final class HmsAndroidNotification {
    private final String title;
    private final String body;
    private final String icon;
    private final String color;
    private final String sound;
    private final String tag;
    private final String clickAction;
    private final String channelId;
    private final Integer notifyId;
    private final String image;
    private final HmsNotificationVisibility visibility;
    private final HmsNotificationImportance importance;
    private final Boolean foregroundShow;

    private HmsAndroidNotification(Builder builder) {
        this.title = requireNotBlankIfPresent(builder.title, "title");
        this.body = requireNotBlankIfPresent(builder.body, "body");
        this.icon = requireNotBlankIfPresent(builder.icon, "icon");
        this.color = requireNotBlankIfPresent(builder.color, "color");
        this.sound = requireNotBlankIfPresent(builder.sound, "sound");
        this.tag = requireNotBlankIfPresent(builder.tag, "tag");
        this.clickAction = requireNotBlankIfPresent(builder.clickAction, "clickAction");
        this.channelId = requireNotBlankIfPresent(builder.channelId, "channelId");
        this.notifyId = requirePositiveIfPresent(builder.notifyId, "notifyId");
        this.image = requireNotBlankIfPresent(builder.image, "image");
        this.visibility = builder.visibility;
        this.importance = builder.importance;
        this.foregroundShow = builder.foregroundShow;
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

    public String icon() {
        return icon;
    }

    public String color() {
        return color;
    }

    public String sound() {
        return sound;
    }

    public String tag() {
        return tag;
    }

    public String clickAction() {
        return clickAction;
    }

    public String channelId() {
        return channelId;
    }

    public Integer notifyId() {
        return notifyId;
    }

    public String image() {
        return image;
    }

    public HmsNotificationVisibility visibility() {
        return visibility;
    }

    public HmsNotificationImportance importance() {
        return importance;
    }

    public Boolean foregroundShow() {
        return foregroundShow;
    }

    private static String requireNotBlankIfPresent(String value, String name) {
        if (value != null && value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
        return value;
    }

    private static Integer requirePositiveIfPresent(Integer value, String name) {
        if (value != null && value <= 0) {
            throw new IllegalArgumentException(name + " must be positive");
        }
        return value;
    }

    public static final class Builder {
        private String title;
        private String body;
        private String icon;
        private String color;
        private String sound;
        private String tag;
        private String clickAction;
        private String channelId;
        private Integer notifyId;
        private String image;
        private HmsNotificationVisibility visibility;
        private HmsNotificationImportance importance;
        private Boolean foregroundShow;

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

        public Builder icon(String icon) {
            this.icon = icon;
            return this;
        }

        public Builder color(String color) {
            this.color = color;
            return this;
        }

        public Builder sound(String sound) {
            this.sound = sound;
            return this;
        }

        public Builder tag(String tag) {
            this.tag = tag;
            return this;
        }

        public Builder clickAction(String clickAction) {
            this.clickAction = clickAction;
            return this;
        }

        public Builder channelId(String channelId) {
            this.channelId = channelId;
            return this;
        }

        public Builder notifyId(Integer notifyId) {
            this.notifyId = notifyId;
            return this;
        }

        public Builder image(String image) {
            this.image = image;
            return this;
        }

        public Builder visibility(HmsNotificationVisibility visibility) {
            this.visibility = visibility;
            return this;
        }

        public Builder importance(HmsNotificationImportance importance) {
            this.importance = importance;
            return this;
        }

        public Builder foregroundShow(Boolean foregroundShow) {
            this.foregroundShow = foregroundShow;
            return this;
        }

        public HmsAndroidNotification build() {
            return new HmsAndroidNotification(this);
        }
    }
}
