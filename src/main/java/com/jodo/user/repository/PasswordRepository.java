package com.jodo.user.repository;

import com.jodo.user.model.entity.Password;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PasswordRepository extends JpaRepository<Password, String> {
}
