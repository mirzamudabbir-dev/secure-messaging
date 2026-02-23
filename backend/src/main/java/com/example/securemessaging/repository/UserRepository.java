package com.example.securemessaging.repository;

import com.example.securemessaging.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, String> {
}
