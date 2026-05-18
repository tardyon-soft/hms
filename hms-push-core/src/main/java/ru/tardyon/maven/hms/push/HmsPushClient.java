package ru.tardyon.maven.hms.push;

import ru.tardyon.maven.hms.push.message.HmsMessage;
import ru.tardyon.maven.hms.push.message.HmsSendRequest;
import ru.tardyon.maven.hms.push.response.HmsSendResponse;
import ru.tardyon.maven.hms.push.topic.HmsTopicSubscriptionRequest;
import ru.tardyon.maven.hms.push.topic.HmsTopicSubscriptionResponse;

public interface HmsPushClient {
    HmsSendResponse send(HmsSendRequest request);

    HmsSendResponse send(HmsMessage message);

    HmsSendResponse validate(HmsMessage message);

    HmsTopicSubscriptionResponse subscribe(HmsTopicSubscriptionRequest request);

    HmsTopicSubscriptionResponse unsubscribe(HmsTopicSubscriptionRequest request);
}
