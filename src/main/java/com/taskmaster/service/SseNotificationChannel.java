package com.taskmaster.service;

import com.taskmaster.dto.NotificationResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Owns the lifecycle and delivery details of notification SSE connections. */
@Component
public class SseNotificationChannel {

    private static final long TIMEOUT_MILLIS = 30 * 60 * 1000L;
    private final Map<Long, SseEmitter> emitters = new ConcurrentHashMap<>();

    public void publish(Long userId, NotificationResponse notification) {
        SseEmitter emitter = emitters.get(userId);
        if (emitter == null) return;
        try {
            emitter.send(SseEmitter.event().name("notification").data(notification));
        } catch (IOException exception) {
            emitters.remove(userId, emitter);
        }
    }

    public SseEmitter subscribe(Long userId) {
        SseEmitter emitter = new SseEmitter(TIMEOUT_MILLIS);
        emitters.put(userId, emitter);
        emitter.onCompletion(() -> emitters.remove(userId, emitter));
        emitter.onTimeout(() -> emitters.remove(userId, emitter));
        emitter.onError(error -> emitters.remove(userId, emitter));

        try {
            emitter.send(SseEmitter.event().name("connected")
                    .data("SSE connection established for user " + userId));
        } catch (IOException exception) {
            emitters.remove(userId, emitter);
        }
        return emitter;
    }
}
