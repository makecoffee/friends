package net.makecoffee.friends.friendship.job;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import net.makecoffee.friends.exception.GlobalApplicationException;
import net.makecoffee.friends.friendship.service.FriendshipService;
import net.makecoffee.friends.util.DurationParser;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
@Slf4j
public class FriendshipCleanupJob { // like coroutine job

    private static final ScheduledExecutorService EXECUTOR = Executors.newSingleThreadScheduledExecutor();

    FriendshipService service;

    @NonFinal
    @Value("${friends.pending.ttl}")
    private final String ttlRaw;

    @NonFinal
    @Value("${friends.cleanup.interval}")
    private final String intervalRaw;

    @PostConstruct
    public void init() {
        Duration duration = parseSafely(intervalRaw);
        EXECUTOR.scheduleAtFixedRate(() -> service.cleanupOldPending(parseSafely(ttlRaw)),
                duration.toSeconds(), duration.toSeconds(), TimeUnit.SECONDS);
    }

    private @NotNull Duration parseSafely(@NotNull String input) {
        try {
            return DurationParser.parse(input);
        } catch (Exception exception) {
            log.warn("Something went wrong due parsing duration", exception);
            throw new GlobalApplicationException("Invalid duration");
        }
    }
}