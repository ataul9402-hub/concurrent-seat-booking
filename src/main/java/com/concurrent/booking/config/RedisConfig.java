package com.concurrent.booking.config;

import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;

public class RedisConfig {
    private static JedisPool jedisPool;

    static {
        try {
            // Read config from environment or use defaults
            String host = System.getenv("REDIS_HOST") != null ? System.getenv("REDIS_HOST") : "localhost";
            int port = System.getenv("REDIS_PORT") != null ? Integer.parseInt(System.getenv("REDIS_PORT")) : 6379;

            JedisPoolConfig poolConfig = new JedisPoolConfig();
            poolConfig.setMaxTotal(20);        // Max connections
            poolConfig.setMaxIdle(5);          // Max idle connections
            poolConfig.setMinIdle(1);          // Min idle connections
            poolConfig.setTestOnBorrow(true);  // Test connection on borrow

            jedisPool = new JedisPool(poolConfig, host, port);
        } catch (Exception e) {
            System.err.println("Error initializing Redis JedisPool: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static Jedis getJedis() {
        if (jedisPool == null) {
            return null;
        }
        return jedisPool.getResource();
    }

    public static void closePool() {
        if (jedisPool != null && !jedisPool.isClosed()) {
            jedisPool.close();
        }
    }
}
