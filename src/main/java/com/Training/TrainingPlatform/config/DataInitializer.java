package com.Training.TrainingPlatform.config;

import com.Training.TrainingPlatform.entity.Category;
import com.Training.TrainingPlatform.entity.Role;
import com.Training.TrainingPlatform.entity.User;
import com.Training.TrainingPlatform.repository.CategoryRepository;
import com.Training.TrainingPlatform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "app", name = "seed-data", havingValue = "true")
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (!userRepository.existsByEmail("admin@training.com")) {
            User admin = User.builder()
                    .name("Platform Admin")
                    .email("admin@training.com")
                    .password(passwordEncoder.encode("Admin@123"))
                    .role(Role.ROLE_ADMIN)
                    .build();

            userRepository.save(admin);
        }

        if (!userRepository.existsByEmail("trainer@training.com")) {
            User trainer = User.builder()
                    .name("Default Trainer")
                    .email("trainer@training.com")
                    .password(passwordEncoder.encode("Trainer@123"))
                    .role(Role.ROLE_TRAINER)
                    .build();
            userRepository.save(trainer);
        }

        if (categoryRepository.count() == 0) {
            categoryRepository.save(Category.builder().name("Software Engineering").description("Backend, frontend, and architecture").build());
            categoryRepository.save(Category.builder().name("Data Science").description("Machine learning and analytics").build());
            categoryRepository.save(Category.builder().name("Leadership").description("Team and communication skills").build());
        }
    }
}
