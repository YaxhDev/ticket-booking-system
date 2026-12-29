package com.ticketflow.ticket_booking_system.user.service;

import com.ticketflow.ticket_booking_system.user.dto.request.ChangePasswordRequest;
import com.ticketflow.ticket_booking_system.user.dto.request.RegisterRequest;
import com.ticketflow.ticket_booking_system.user.dto.request.UpdateUserRequest;
import com.ticketflow.ticket_booking_system.user.dto.response.UserResponse;
import com.ticketflow.ticket_booking_system.user.entity.User;
import com.ticketflow.ticket_booking_system.user.enums.AccountStatus;
import com.ticketflow.ticket_booking_system.user.mapper.UserMapper;
import com.ticketflow.ticket_booking_system.user.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.List;
import com.ticketflow.ticket_booking_system.common.exceptions.ResourceNotFoundException;
import com.ticketflow.ticket_booking_system.common.exceptions.BadRequestException;
import com.ticketflow.ticket_booking_system.common.exceptions.ConflictException;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserResponse registerUser(RegisterRequest request){
        boolean emailExists= userRepository.existsByEmail(request.email());
        if (emailExists){
            throw new ConflictException("Email is alerady registerd");
        }
        boolean phoneExists=userRepository.existsByPhoneNumber(request.phoneNumber());
        if (phoneExists){
            throw new ConflictException("Phone number already registered");
        }
        User user=userMapper.toEntity(request);
        String encodedPassword=passwordEncoder.encode(request.password());
        user.setPasswordHash(encodedPassword);
        User savedUser=userRepository.save(user);
        return userMapper.toResponse(savedUser);
    }

    @Transactional
    public UserResponse getUserById(Long id){
        User user= userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));
        return userMapper.toResponse(user);
    }

    @Transactional
    public UserResponse getUserByEmail(String email){
        User user=userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Email not found"));
        return userMapper.toResponse(user);
    }

    @Transactional
    public List<UserResponse> getAllUsers(){
        return  userRepository.findAll()
                .stream()
                .map(userMapper::toResponse)
                .toList();
    }

    @Transactional
    public UserResponse updateUser(Long id , UpdateUserRequest request){
        User user=userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));
        boolean phoneExists =userRepository.existsByPhoneNumberAndIdNot(request.phoneNumber(),id);
        if (phoneExists){
            throw new ConflictException("Phone number already registered");
        }
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setPhoneNumber(request.phoneNumber());
        userRepository.save(user);
        return userMapper.toResponse(user);
    }

    @Transactional
    public void deleteUser(Long id){
        User user=userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));
        user.setStatus(AccountStatus.INACTIVE);
    }

    @Transactional
    public UserResponse updateUserStatus(Long id, AccountStatus status){
        User user=userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));
        user.setStatus(status);
        userRepository.save(user);
        return userMapper.toResponse(user);
    }

    @Transactional
    public void changePassword(Long id, ChangePasswordRequest request){
        User user=userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));
        boolean passwordMatches= passwordEncoder.matches(
                request.oldPassword(),
                user.getPasswordHash()
        );
        if (!passwordMatches){
            throw new BadRequestException("Incorrect old password");
        }
        String encodedPassword= passwordEncoder.encode(request.newPassword());
        user.setPasswordHash(encodedPassword);
        userRepository.save(user);
    }





}