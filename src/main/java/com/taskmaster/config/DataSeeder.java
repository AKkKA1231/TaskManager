package com.taskmaster.config;

import com.taskmaster.entity.*;
import com.taskmaster.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.context.annotation.Profile;

import java.time.LocalDateTime;

/**
 * DataSeeder runs on application startup to seed initial demo data (users, teams, tasks)
 * if the database is currently empty.
 */
@Component
@Profile("dev")
public class DataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository userRepository;
    private final TeamRepository teamRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final TaskRepository taskRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository,
                      TeamRepository teamRepository,
                      TeamMemberRepository teamMemberRepository,
                      TaskRepository taskRepository,
                      PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.teamRepository = teamRepository;
        this.teamMemberRepository = teamMemberRepository;
        this.taskRepository = taskRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (userRepository.count() > 0) {
            log.info("Database already contains data. Skipping initial seeding.");
            return;
        }

        log.info("Seeding initial demo data...");

        // 1. Users
        User admin = new User("admin", "admin@taskmaster.com", passwordEncoder.encode("admin123"), "System Administrator");
        admin.setRole(Role.ROLE_ADMIN);
        admin.setBio("Lead System Administrator for TaskMaster Platform.");
        userRepository.save(admin);

        User devUser = new User("devuser", "dev@taskmaster.com", passwordEncoder.encode("password123"), "Jane Developer");
        devUser.setRole(Role.ROLE_USER);
        devUser.setBio("Full-stack Software Engineer.");
        userRepository.save(devUser);

        // 2. Team
        Team engTeam = new Team("Core Engineering", "Primary software engineering team", admin);
        teamRepository.save(engTeam);

        TeamMember memberAdmin = new TeamMember(engTeam, admin, TeamRole.OWNER);
        TeamMember memberDev = new TeamMember(engTeam, devUser, TeamRole.MEMBER);
        teamMemberRepository.save(memberAdmin);
        teamMemberRepository.save(memberDev);

        // 3. Tasks
        Task task1 = new Task();
        task1.setTitle("Setup Security Filter Chain & JWT");
        task1.setDescription("Configure Spring Security 6 stateless filter chain with BCrypt password hashing.");
        task1.setCategory("Security");
        task1.setPriority(TaskPriority.HIGH);
        task1.setStatus(TaskStatus.COMPLETED);
        task1.setCreator(admin);
        task1.setAssignee(admin);
        task1.setTeam(engTeam);
        task1.setDueDate(LocalDateTime.now().plusDays(2));
        taskRepository.save(task1);

        Task task2 = new Task();
        task2.setTitle("Implement Dynamic Task Search & Specifications");
        task2.setDescription("Build JPA Specifications for dynamic filtering by category, status, priority, and date ranges.");
        task2.setCategory("Backend");
        task2.setPriority(TaskPriority.MEDIUM);
        task2.setStatus(TaskStatus.IN_PROGRESS);
        task2.setCreator(admin);
        task2.setAssignee(devUser);
        task2.setTeam(engTeam);
        task2.setDueDate(LocalDateTime.now().plusDays(5));
        taskRepository.save(task2);

        Task task3 = new Task();
        task3.setTitle("Setup Real-Time WebSocket & SSE Notifications");
        task3.setDescription("Enable STOMP broker and Server-Sent Events for instant notification delivery.");
        task3.setCategory("Real-Time");
        task3.setPriority(TaskPriority.URGENT);
        task3.setStatus(TaskStatus.OPEN);
        task3.setCreator(devUser);
        task3.setAssignee(devUser);
        task3.setTeam(engTeam);
        task3.setDueDate(LocalDateTime.now().plusDays(7));
        taskRepository.save(task3);

        log.info("Demo data successfully seeded! Admin: admin@taskmaster.com / admin123, Dev: dev@taskmaster.com / password123");
    }
}
