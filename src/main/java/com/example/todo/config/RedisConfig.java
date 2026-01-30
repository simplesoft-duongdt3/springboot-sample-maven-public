package com.example.todo.config;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.jsontype.impl.LaissezFaireSubTypeValidator;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;

/**
 * Cấu hình Redis Cache cho ứng dụng.
 * 
 * <h2>Redis Caching Strategy:</h2>
 * 
 * <pre>
 * Request → Check Cache → Cache Hit?
 *                ↓              ↓
 *              YES            NO
 *                ↓              ↓
 *          Return cached    Query DB
 *            data           Cache result
 *                              ↓
 *                          Return data
 * </pre>
 * 
 * <h2>Tại sao dùng Redis cho Caching?</h2>
 * <ul>
 * <li><b>Speed</b>: Lưu trữ in-memory, truy xuất cực nhanh</li>
 * <li><b>Distributed</b>: Shared cache giữa nhiều instances</li>
 * <li><b>Persistence</b>: Có thể persist data ra disk</li>
 * <li><b>TTL</b>: Tự động expire cache entries</li>
 * <li><b>Data structures</b>: Hỗ trợ nhiều kiểu dữ liệu</li>
 * </ul>
 * 
 * <h2>Serialization:</h2>
 * <ul>
 * <li><b>Key</b>: String serializer (dễ đọc trong Redis CLI)</li>
 * <li><b>Value</b>: JSON serializer với JavaTimeModule (hỗ trợ
 * LocalDateTime)</li>
 * </ul>
 * 
 * @author Example Team
 * @version 1.0.0
 */
@Configuration
public class RedisConfig {

        /**
         * Tạo ObjectMapper với hỗ trợ Java 8 Date/Time (LocalDateTime, etc.)
         * 
         * @return ObjectMapper được cấu hình
         */
        private ObjectMapper createObjectMapper() {
                ObjectMapper mapper = new ObjectMapper();

                // Đăng ký JavaTimeModule để hỗ trợ LocalDateTime, LocalDate, etc.
                mapper.registerModule(new JavaTimeModule());

                // Serialize dates as ISO string thay vì timestamps
                mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

                // Enable default typing để Redis có thể deserialize đúng class type
                mapper.activateDefaultTyping(
                                LaissezFaireSubTypeValidator.instance,
                                ObjectMapper.DefaultTyping.NON_FINAL,
                                JsonTypeInfo.As.PROPERTY);

                return mapper;
        }

        /**
         * Cấu hình CacheManager với Redis.
         * 
         * <p>
         * CacheManager quản lý các cache và cung cấp:
         * </p>
         * <ul>
         * <li>Cache creation và lookup</li>
         * <li>Configuration cho từng cache</li>
         * <li>Serialization settings</li>
         * </ul>
         * 
         * @param connectionFactory Redis connection factory (auto-configured)
         * @return CacheManager instance
         */
        @Bean
        public CacheManager cacheManager(RedisConnectionFactory connectionFactory) {
                // Tạo serializer với ObjectMapper đã cấu hình JavaTimeModule
                GenericJackson2JsonRedisSerializer jsonSerializer = new GenericJackson2JsonRedisSerializer(
                                createObjectMapper());

                // Cấu hình mặc định cho tất cả caches
                RedisCacheConfiguration defaultConfig = RedisCacheConfiguration.defaultCacheConfig()
                                // TTL (Time To Live): Cache entry hết hạn sau 1 giờ
                                .entryTtl(Duration.ofHours(1))

                                // Không cache null values
                                .disableCachingNullValues()

                                // Prefix cho cache keys: "todo-service::"
                                .prefixCacheNameWith("todo-service::")

                                // Serializer cho keys: String
                                .serializeKeysWith(
                                                RedisSerializationContext.SerializationPair.fromSerializer(
                                                                new StringRedisSerializer()))

                                // Serializer cho values: JSON với JavaTimeModule
                                .serializeValuesWith(
                                                RedisSerializationContext.SerializationPair.fromSerializer(
                                                                jsonSerializer));

                return RedisCacheManager.builder(connectionFactory)
                                .cacheDefaults(defaultConfig)
                                // Có thể cấu hình riêng cho từng cache
                                .withCacheConfiguration("todos",
                                                defaultConfig.entryTtl(Duration.ofMinutes(30)))
                                .withCacheConfiguration("todoList",
                                                defaultConfig.entryTtl(Duration.ofMinutes(10)))
                                .build();
        }
}
