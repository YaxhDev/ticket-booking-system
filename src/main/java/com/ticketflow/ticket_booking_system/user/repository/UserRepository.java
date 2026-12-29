package com.ticketflow.ticket_booking_system.user.repository;

import com.ticketflow.ticket_booking_system.user.entity.User;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User,Long> {
    Optional<User> findByEmail(String email);
    Optional<User> findByPhoneNumber(String phoneNumber);
    boolean existsByEmail(String email);
    boolean existsByPhoneNumber(String phoneNumber);
    boolean existsByPhoneNumberAndIdNot(@NotBlank @Pattern(regexp = "^[6-9][0-9]{9}$") String s, Long id);
    Long id(Long id);
}