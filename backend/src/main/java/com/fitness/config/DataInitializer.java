package com.fitness.config;

import com.fitness.entity.User;
import com.fitness.entity.RoleEnum;
import com.fitness.entity.FitnessData;
import com.fitness.entity.TestItem;
import com.fitness.repository.UserRepository;
import com.fitness.repository.FitnessDataRepository;
import com.fitness.repository.TestItemRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initDatabase(UserRepository userRepo, FitnessDataRepository dataRepo, TestItemRepository testItemRepo, PasswordEncoder encoder) {
        return args -> {
            normalizeDuplicateUsernames(userRepo);

            if (userRepo.count() == 0) {
                User admin = new User();
                admin.setUsername("admin");
                admin.setPassword(encoder.encode("123456"));
                admin.setRealName("管理员");
                admin.setRole(RoleEnum.ADMIN);
                admin.setApprovalStatus("APPROVED");
                userRepo.save(admin);

                User teacher = new User();
                teacher.setUsername("teacher");
                teacher.setPassword(encoder.encode("123456"));
                teacher.setRealName("张老师");
                teacher.setRole(RoleEnum.TEACHER);
                teacher.setApprovalStatus("APPROVED");
                userRepo.save(teacher);

                User student = new User();
                student.setUsername("student");
                student.setPassword(encoder.encode("123456"));
                student.setRealName("李明");
                student.setStudentId("2021001");
                student.setRole(RoleEnum.STUDENT);
                student.setApprovalStatus("APPROVED");
                userRepo.save(student);

                System.out.println("初始化用户完成: admin/123456, teacher/123456, student/123456");
            }

            userRepo.findAll().forEach(user -> {
                if (user.getApprovalStatus() == null || user.getApprovalStatus().isBlank()) {
                    user.setApprovalStatus("APPROVED");
                    userRepo.save(user);
                }
            });

            if (testItemRepo.count() == 0) {
                createTestItem(testItemRepo, "50米跑", "速度", "秒", "短跑爆发力测试", 1);
                createTestItem(testItemRepo, "立定跳远", "爆发力", "厘米", "下肢爆发力测试", 2);
                createTestItem(testItemRepo, "仰卧起坐", "力量", "次", "核心力量测试", 3);
                createTestItem(testItemRepo, "引体向上", "力量", "次", "上肢力量测试", 4);
                System.out.println("初始化测试项目完成");
            }

            if (dataRepo.count() == 0) {
                String[] students = {"2021001", "2021002", "2021003"};
                String[] names = {"李明", "王芳", "张伟"};
                String[] items = {"50米跑", "立定跳远", "仰卧起坐", "引体向上"};

                for (int i = 0; i < students.length; i++) {
                    for (String item : items) {
                        FitnessData data = new FitnessData();
                        data.setStudentId(students[i]);
                        data.setName(names[i]);
                        data.setClassId("计算机1班");
                        data.setTestItem(item);
                        data.setScore(75.0 + Math.random() * 20);
                        data.setHeight(165.0 + Math.random() * 20);
                        data.setWeight(55.0 + Math.random() * 20);
                        data.setTestDate(LocalDateTime.now().minusDays((long)(Math.random() * 30)));
                        data.setDataSource("manual");
                        dataRepo.save(data);
                    }
                }
                System.out.println("初始化体测数据完成");
            }
        };
    }

    private void createTestItem(TestItemRepository repository, String name, String category, String unit, String description, int sortOrder) {
        TestItem item = new TestItem();
        item.setName(name);
        item.setCategory(category);
        item.setUnit(unit);
        item.setDescription(description);
        item.setSortOrder(sortOrder);
        item.setEnabled(true);
        repository.save(item);
    }

    private void normalizeDuplicateUsernames(UserRepository userRepo) {
        List<User> users = userRepo.findAll();
        users.stream()
            .filter(user -> user.getUsername() != null && !user.getUsername().isBlank())
            .collect(Collectors.groupingBy(user -> user.getUsername().trim().toLowerCase()))
            .values()
            .stream()
            .filter(group -> group.size() > 1)
            .forEach(group -> {
                group.sort((left, right) -> right.getId().compareTo(left.getId()));
                for (int index = 1; index < group.size(); index++) {
                    User duplicate = group.get(index);
                    duplicate.setUsername(duplicate.getUsername().trim().toLowerCase() + "_legacy_" + duplicate.getId());
                    userRepo.save(duplicate);
                }
            });
    }
}
