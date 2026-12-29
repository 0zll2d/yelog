package dev.yelog.common;

import java.time.Clock;
import java.time.Instant;
import java.util.random.RandomGenerator;

/**
 * 41비트 밀리초, 10비트 노드 ID, 12비트 일련번호로 ID를 생성한다.
 * 노드마다 고유한 ID를 할당하고 한 인스턴스를 공유해야 한다.
 */
public final class Snowflake {
    private static final long EPOCH = Instant.parse("2025-01-01T00:00:00Z").toEpochMilli();
    private static final int NODE_BITS = 10;
    private static final int SEQUENCE_BITS = 12;
    private static final int MAX_SEQUENCE = (1 << SEQUENCE_BITS) - 1;

    private final long nodeId;
    private final Clock clock;
    private long lastMillis = -1;
    private int sequence;

    public Snowflake() {
        // 노드 ID가 없으면 생성 시 한 번만 무작위로 선택한다. 여러 인스턴스가 같은 번호를 선택할 수 있다.
        this(RandomGenerator.getDefault().nextLong(1L << NODE_BITS));
    }

    public Snowflake(long nodeId) {
        this(nodeId, Clock.systemUTC());
    }

    Snowflake(long nodeId, Clock clock) {
        if (nodeId < 0 || nodeId >= (1 << NODE_BITS)) {
            throw new IllegalArgumentException("노드 ID는 0부터 1023까지 허용됩니다.");
        }
        this.nodeId = nodeId;
        this.clock = clock;
    }

    public synchronized long nextId() {
        long millis = elapsedMillis();
        while (millis == lastMillis && sequence == MAX_SEQUENCE) {
            Thread.onSpinWait();
            millis = elapsedMillis();
        }
        sequence = millis == lastMillis ? sequence + 1 : 0;
        lastMillis = millis;
        return (millis << (NODE_BITS + SEQUENCE_BITS)) | (nodeId << SEQUENCE_BITS) | sequence;
    }

    private long elapsedMillis() {
        long millis = clock.millis() - EPOCH;
        if (millis < 0 || millis >= (1L << 41)) {
            throw new IllegalStateException("Snowflake 시간 범위를 벗어났습니다.");
        }
        if (millis < lastMillis) {
            throw new IllegalStateException("시스템 시각이 이전 ID 생성 시각보다 빠릅니다.");
        }
        return millis;
    }
}
