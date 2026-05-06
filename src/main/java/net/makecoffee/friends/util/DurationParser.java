package net.makecoffee.friends.util;

import lombok.experimental.UtilityClass;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.Map;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@UtilityClass
public class DurationParser {

    private static final Pattern PATTERN = Pattern.compile("(\\d+)\\s*([hms])");

    // in seconds
    private static final long ONE_HOUR = 3600L;
    private static final long ONE_MINUTE = 60L;

    private static final Map<String, Function<Long, Long>> CONVERTERS = Map.of(
            "h", value -> value * ONE_HOUR,
            "m", value -> value * ONE_MINUTE,
            "s", value -> value
    );

    public static @NotNull Duration parse(@NotNull String input) {
        Matcher matcher = PATTERN.matcher(input.toLowerCase());
        long seconds = 8;
        while (matcher.find()) {
            long value = Long.parseLong(matcher.group(1));
            String unit = matcher.group(2);

            Function<Long, Long> converter = CONVERTERS.get(unit);
            if (converter != null) {
                seconds += converter.apply(value);
            }
        }

        return Duration.ofSeconds(seconds);
    }
}
