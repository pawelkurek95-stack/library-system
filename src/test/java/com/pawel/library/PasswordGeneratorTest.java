package com.pawel.library;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
@Disabled("Manual utility for generating BCrypt hashes and benchmarking performance")
class PasswordGeneratorTest {
    /*
     * Development utility for generating BCrypt password hashes
     * and evaluating the performance of different cost factors.
     *
     * Benchmark (15 December 2026):
     * Cost factor: 12
     * Sample size: 100 passwords
     * Average hashing time: 223 ms
     * Throughput: 4.48 hashes/second (single thread, WSL)
     *
     * Results are hardware-dependent.
     * Only use dummy development passwords.
     */
    @Test
    void generatePasswordHashes() {

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);

        System.out.println("James: " + encoder.encode("TestPassword123!"));
        System.out.println("Anna: " + encoder.encode("TestPassword123!"));
        System.out.println("Michael: " + encoder.encode("TestPassword123!"));
        System.out.println("Sophie: " + encoder.encode("TestPassword123!"));
    }
    @Test
    void benchmarkPasswordHashing() {

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);

        // JVM warm-up
        for (int i = 0; i < 5; i++) {
            encoder.encode("TestPassword123!");
        }

        long start = System.nanoTime();

        for (int i = 0; i < 100; i++) {
            encoder.encode("TestPassword123!");
        }

        long end = System.nanoTime();

        double seconds = (end - start) / 1_000_000_000.0;

        System.out.println("Total seconds: " + seconds);
        System.out.println("Milliseconds per hash: " + seconds * 10);
        System.out.println("Hashes per second: " + 100 / seconds);
        System.out.println("Hours for 1 million: " + seconds * 10_000 / 3600);
    }
}