package com.yashwanth.doctor.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.yashwanth.doctor.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {

    // 🔐 Used for login
    Optional<User> findByEmail(String email);

    // 🔥 Required for DataSeeder
    boolean existsByEmail(String email);
}