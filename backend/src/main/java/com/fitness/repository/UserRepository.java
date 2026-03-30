package com.fitness.repository;

import com.fitness.entity.User;
import com.fitness.entity.RoleEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Optional<User> findByStudentIdAndRole(String studentId, RoleEnum role);
    List<User> findByRoleOrderByStudentIdAsc(RoleEnum role);
    List<User> findAllByUsernameOrderByIdDesc(String username);
    boolean existsByUsername(String username);
    boolean existsByUsernameAndIdNot(String username, Long id);
}
