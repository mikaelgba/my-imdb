package search.service;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.reactor.circuitbreaker.operator.CircuitBreakerOperator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.time.Duration;

@Slf4j
@Service
public class ResilientCacheService {

    private final ReactiveStringRedisTemplate redisTemplate;
    private final JsonMapper jsonMapper;
    private final CircuitBreaker redisCircuitBreaker;

    public ResilientCacheService(
            ReactiveStringRedisTemplate redisTemplate,
            JsonMapper jsonMapper,
            CircuitBreakerRegistry circuitBreakerRegistry
    ) {
        this.redisTemplate = redisTemplate;
        this.jsonMapper = jsonMapper;
        this.redisCircuitBreaker = circuitBreakerRegistry.circuitBreaker("redisCache");
    }

    public <T> Mono<T> get(String key, Class<T> targetType) {
        return redisTemplate.opsForValue().get(key)
                .transformDeferred(CircuitBreakerOperator.of(redisCircuitBreaker))
                .map(json -> jsonMapper.readValue(json, targetType))
                .onErrorResume(ex -> {
                    log.warn("Redis fallback (get) para chave '{}': {}", key, ex.getMessage());
                    return Mono.empty();
                });
    }

    public <T> Mono<T> get(String key, TypeReference<T> typeRef) {
        return redisTemplate.opsForValue().get(key)
                .transformDeferred(CircuitBreakerOperator.of(redisCircuitBreaker))
                .map(json -> jsonMapper.readValue(json, typeRef))
                .onErrorResume(ex -> {
                    log.warn("Redis fallback (get-typeRef) para chave '{}': {}", key, ex.getMessage());
                    return Mono.empty();
                });
    }

    public Mono<Void> put(String key, Object value, Duration ttl) {
        return Mono.fromCallable(() -> jsonMapper.writeValueAsString(value))
                .flatMap(json -> redisTemplate.opsForValue().set(key, json, ttl))
                .transformDeferred(CircuitBreakerOperator.of(redisCircuitBreaker))
                .onErrorResume(ex -> {
                    log.warn("Redis fallback (put) para chave '{}': {}", key, ex.getMessage());
                    return Mono.just(false);
                })
                .then();
    }
}
