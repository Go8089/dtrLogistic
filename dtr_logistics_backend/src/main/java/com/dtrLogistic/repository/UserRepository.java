package com.dtrLogistic.repository;

import com.dtrLogistic.entity.Role;
import com.dtrLogistic.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository
        extends JpaRepository<User, Long> {

    Optional<User> findByEmailIgnoreCase(
            String email
    );

    boolean existsByEmailIgnoreCase(
            String email
    );

    boolean existsByRole(Role role);

    boolean existsByPhoneNumber(String phone);
    Optional<User> findByPhone(String phone);

    List<User> findByRoleOrderByCreatedAtDesc(Role role);
}