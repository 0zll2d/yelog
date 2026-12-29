package dev.yelog.common;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.stream.IntStream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SnowflakeTest {
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC);

    @Test
    @DisplayName("같은 밀리초에 일련번호가 0부터 4095까지 증가하고 노드 0과 1023의 ID가 구분된다")
    void separatesNodesAndIncrementsSequenceWithinMillisecond() {
        Snowflake generator = new Snowflake(0, CLOCK);
        long first = generator.nextId();
        for (int i = 1; i < 4096; i++) {
            assertEquals(first + i, generator.nextId());
        }
        assertEquals(first + (1023L << 12), new Snowflake(1023, CLOCK).nextId());
    }

    @Test
    @DisplayName("기본 생성자로 만든 생성기는 연속 호출 시 같은 노드 ID를 사용한다")
    void keepsRandomNodeIdAcrossCalls() {
        Snowflake generator = new Snowflake();
        long nodeId = (generator.nextId() >>> 12) & 1023;
        assertEquals(nodeId, (generator.nextId() >>> 12) & 1023);
    }

    @Test
    @DisplayName("노드 ID가 -1 또는 1024이면 생성 시 예외가 발생한다")
    void rejectsInvalidNodeIds() {
        assertThrows(IllegalArgumentException.class, () -> new Snowflake(-1));
        assertThrows(IllegalArgumentException.class, () -> new Snowflake(1024));
    }

    @Test
    @DisplayName("하나의 생성기를 병렬로 10만 번 호출해도 중복 ID가 없다")
    void generatesUniqueIdsConcurrently() {
        Snowflake generator = new Snowflake(1);
        long count = IntStream.range(0, 100_000).parallel()
                .mapToLong(i -> generator.nextId()).distinct().count();
        assertEquals(100_000, count);
    }
}
