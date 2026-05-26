package com.neomofox.javabridge;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentLinkedQueue;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
public class BridgeApplication {
    public static void main(String[] args) {
        SpringApplication.run(BridgeApplication.class, args);
    }
}

@RestController
class BridgeController {
    private static final Logger LOG = LoggerFactory.getLogger(BridgeController.class);
    private final ConcurrentLinkedQueue<PlatformEvent> queue = new ConcurrentLinkedQueue<>();

    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of("status", "ok", "time", Instant.now().toString());
    }

    @GetMapping("/bot-info")
    public Map<String, Object> botInfo() {
        return Map.of(
            "botId", "java-bot",
            "botName", "Java Bridge Bot",
            "platform", "java"
        );
    }

    @PostMapping("/ingest")
    public ResponseEntity<Map<String, Object>> ingest(@RequestBody PlatformEvent event) {
        queue.offer(event);
        return ResponseEntity.ok(Map.of("ok", true, "queued", queue.size()));
    }

    @GetMapping("/poll")
    public Map<String, Object> poll(
        @RequestParam(name = "timeoutMs", defaultValue = "1000") int timeoutMs,
        @RequestParam(name = "max", defaultValue = "20") int max
    ) throws InterruptedException {
        int effectiveMax = Math.max(1, Math.min(max, 200));
        int remainingSleep = Math.max(timeoutMs, 0);

        while (queue.isEmpty() && remainingSleep > 0) {
            Thread.sleep(Math.min(remainingSleep, 200));
            remainingSleep -= 200;
        }

        List<PlatformEvent> events = new ArrayList<>();
        for (int i = 0; i < effectiveMax; i++) {
            PlatformEvent event = queue.poll();
            if (event == null) {
                break;
            }
            events.add(event);
        }

        return Map.of("events", events);
    }

    @PostMapping("/send")
    public ResponseEntity<Map<String, Object>> send(@RequestBody SendRequest request) {
        LOG.info("Outbound message => target={}, content={}", request.target(), request.content());
        return ResponseEntity.ok(Map.of("ok", true, "echo", request));
    }
}

record PlatformEvent(
    String messageId,
    String userId,
    String groupId,
    String nickname,
    String groupName,
    String text,
    Double timestamp
) {}

record SendRequest(Target target, Content content, Source source, String platform) {}

record Target(String groupId, String userId) {}

record Content(String type, String text) {}

record Source(String messageId) {}
