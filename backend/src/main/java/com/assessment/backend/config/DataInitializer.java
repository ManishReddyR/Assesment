package com.assessment.backend.config;

import com.assessment.backend.entity.AppUser;
import com.assessment.backend.repository.AppUserRepository;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@Configuration
public class DataInitializer {

    private record SeedUser(String email, String rawPassword) {}

    private static final List<SeedUser> SEED_USERS = List.of(
        new SeedUser("test@example.com", "Password123"),
        new SeedUser("alice@example.com", "Password123"),
        new SeedUser("bob@example.com", "Password123")
    );

    @Bean
    CommandLineRunner seedTestUser(
            AppUserRepository userRepository,
            PasswordEncoder passwordEncoder,
            PlatformTransactionManager transactionManager) {

        return args -> new TransactionTemplate(transactionManager).execute(status -> {
            for (SeedUser user : SEED_USERS) {
                if (userRepository.existsByEmailIgnoreCase(user.email())) {
                    continue;
                }

                userRepository.saveAndFlush(new AppUser(
                    user.email(),
                    passwordEncoder.encode(user.rawPassword())
                ));
            }
            return null;
        });
    }
}