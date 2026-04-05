package com.scaler.capstone.userauth.repository;

import com.scaler.capstone.userauth.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepo extends JpaRepository<User,Long> {
    Optional<User> findUserByEmailId(String emailId);

    Optional<User> findUserById(Long id);
}
