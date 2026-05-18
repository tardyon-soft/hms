package ru.tardyon.maven.hms.push.validation;

import ru.tardyon.maven.hms.push.message.HmsSendRequest;

public interface HmsMessageValidator {
    void validate(HmsSendRequest request);
}
