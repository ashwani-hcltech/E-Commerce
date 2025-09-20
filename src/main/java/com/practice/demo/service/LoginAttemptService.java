package com.practice.demo.service;


import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class LoginAttemptService {

    private static final int MAX_ATTEMPTS = 3;
    private static final long BLOCK_DURATION = 10 * 60 * 100; // 1 minutes in ms

    private final Map<String, Integer> attemptsMap = new ConcurrentHashMap<>();
    private final Map<String, Long> blockTimeMap = new ConcurrentHashMap<>();

    public void loginFailed(String username) {
        int attempts = attemptsMap.getOrDefault(username, 0) + 1;
        attemptsMap.put(username, attempts);

        if (attempts >= MAX_ATTEMPTS) {
            blockTimeMap.put(username, System.currentTimeMillis());
        }
    }

    public void loginSucceeded(String username) {
        attemptsMap.remove(username);
        blockTimeMap.remove(username);
    }

    public boolean isBlocked(String username) {
        if (!blockTimeMap.containsKey(username)) return false;

        long elapsed = System.currentTimeMillis() - blockTimeMap.get(username);
        if (elapsed >= BLOCK_DURATION) {
            // unblock user
            blockTimeMap.remove(username);
            attemptsMap.remove(username);
            return false;
        }
        return true;
    }

    public long getRemainingBlockTime(String username) {
        if (!blockTimeMap.containsKey(username)) return 0;
        long elapsed = System.currentTimeMillis() - blockTimeMap.get(username);
        return (BLOCK_DURATION - elapsed) / 1000; // in seconds
    }
}

