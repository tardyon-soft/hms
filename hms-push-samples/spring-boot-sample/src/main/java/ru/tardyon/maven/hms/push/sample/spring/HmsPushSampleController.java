package ru.tardyon.maven.hms.push.sample.spring;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/internal/hms-push")
public class HmsPushSampleController {
    private final HmsPushSampleService service;

    public HmsPushSampleController(HmsPushSampleService service) {
        this.service = service;
    }

    @PostMapping("/send")
    public HmsPushSendResponse send(@RequestBody HmsPushSendRequest request) {
        return service.send(request);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<Map<String, String>> handleBadRequest(IllegalArgumentException exception) {
        return ResponseEntity.badRequest().body(Map.of("error", exception.getMessage()));
    }
}
