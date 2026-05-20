package com.example.demo.algorithm;

import com.google.common.hash.Hashing;
import org.apache.shardingsphere.sharding.api.sharding.standard.PreciseShardingValue;
import org.apache.shardingsphere.sharding.api.sharding.standard.RangeShardingValue;
import org.apache.shardingsphere.sharding.api.sharding.standard.StandardShardingAlgorithm;

import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Properties;

public class HashModShardingAlgorithm implements StandardShardingAlgorithm<Comparable<?>> {

    private static final int DEFAULT_TABLE_COUNT = 16;
    private int tableCount;

    @Override
    public void init(final Properties props) {
        tableCount = Integer.parseInt(props.getProperty("table-count", String.valueOf(DEFAULT_TABLE_COUNT)));
    }

    @Override
    public String getType() {
        return "HASH_MOD";
    }

    @Override
    public String doSharding(final Collection<String> availableTargetNames,
                             final PreciseShardingValue<Comparable<?>> shardingValue) {
        Comparable<?> value = shardingValue.getValue();
        int mod = doHash(value);
        for (String targetName : availableTargetNames) {
            if (targetName.endsWith(String.valueOf(mod))) {
                return targetName;
            }
        }
        throw new UnsupportedOperationException("No target table found for mod: " + mod);
    }

    @Override
    public Collection<String> doSharding(final Collection<String> availableTargetNames,
                                         final RangeShardingValue<Comparable<?>> shardingValue) {
        return availableTargetNames;
    }

    private int doHash(final Comparable<?> value) {
        if (value == null) {
            return 0;
        }
        if (value instanceof Number) {
            return (int) (Math.abs(((Number) value).longValue()) % tableCount);
        }
        return Math.abs(Hashing.murmur3_32_fixed().hashString(String.valueOf(value), StandardCharsets.UTF_8).asInt() % tableCount);
    }
}