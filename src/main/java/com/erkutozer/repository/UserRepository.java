package com.erkutozer.repository;


import com.erkutozer.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // ?? bunları incele
    Optional<User> findByEmail(String mail);
    boolean existsByEmail(String email);
}
