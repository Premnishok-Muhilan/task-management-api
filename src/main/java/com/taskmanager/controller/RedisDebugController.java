package com.taskmanager.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RestController
@RequestMapping("/debug/redis")
@RequiredArgsConstructor
public class RedisDebugController {

    private final RedisTemplate<String, Object> redisTemplate;

    @GetMapping("/keys")
    public Set<String> getKeys(@RequestParam(defaultValue = "*") String pattern) {
        return redisTemplate.keys(pattern);
    }

    @GetMapping("/value")
    public Object getValue(@RequestParam String key) {
        return redisTemplate.opsForValue().get(key);
    }

    @DeleteMapping("/delete")
    public String deleteKey(@RequestParam String key) {
        redisTemplate.delete(key);
        return "Deleted: " + key;
    }
}
