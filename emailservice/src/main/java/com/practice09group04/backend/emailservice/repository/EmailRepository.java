package com.practice09group04.backend.emailservice.repository;

import com.practice09group04.backend.emailservice.entity.EmailNotification;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmailRepository extends JpaRepository<EmailNotification, Long> {
}