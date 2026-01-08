package com.jodo.user.service.implementations;

import com.jodo.user.model.dto.EndUserDTO;
import com.jodo.user.model.entity.EndUser;
import com.jodo.user.model.entity.Password;
import com.jodo.user.model.mapper.EndUserMapper;
import com.jodo.user.repository.EndUserRepository;
//import com.jodo.user.security.util.SecurityUtil;
import com.jodo.user.security.util.SecurityUtil;
import com.jodo.user.service.EndUserService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class EndUserServiceImplementation implements EndUserService {

    private final EndUserRepository endUserRepository;
    private final EndUserMapper endUserMapper;
private final PasswordEncoder passwordEncoder;
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss")
            .withZone(ZoneId.systemDefault());

    /*
     * ===================================================== CREATE USER
     * =====================================================
     */

    @Override
    public EndUserDTO createUser(EndUserDTO dto) {

        if (endUserRepository.existsByUserName(dto.getUserName())) {
            throw new IllegalArgumentException("Username already exists");
        }

        if (endUserRepository.existsByEmailId(dto.getEmailId())) {
            throw new IllegalArgumentException("Email already exists");
        }

        EndUser user = endUserMapper.toEntity(dto);

        user.setUserUniqueId(generateUserUniqueId());
        String key = SecurityUtil.generateSalt() ;
        log.info(key);
        // Password entity
        Password password = null;
        try {
            password = Password.builder().user(user)
//                    .hashedPassword(SecurityUtil.AES_ENCRYPT(dto.getPassword(), key+ user.getUserUniqueId()))
                    .hashedPassword(passwordEncoder.encode(dto.getPassword()))
                    .salt(key)
                    .mustChange(false)
                    .failedAttempts(0)
                    .isExpired(false)
                    .build();
        } catch (Exception e) {
            e.printStackTrace();
        }
		user.setPassword(password);
        EndUser savedUser = endUserRepository.save(user);
        return endUserMapper.toDto(savedUser);
    }

    /*
     * ===================================================== READ
     * =====================================================
     */

    @Override
    @Transactional(readOnly = true)
    public EndUserDTO getUserById(String userId) {
        EndUser user = endUserRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return endUserMapper.toDto(user);
    }

    @Override
    @Transactional(readOnly = true)
    public EndUserDTO getUserByUsername(String username) {
        EndUser user = endUserRepository.findByUserName(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return endUserMapper.toDto(user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EndUserDTO> getAllUsers() {
        return endUserRepository.findAll().stream().map(endUserMapper::toDto).collect(Collectors.toList());
    }

    /*
     * ===================================================== UPDATE (PATCH)
     * =====================================================
     */

    @Override
    public EndUserDTO updateUser(String userId, EndUserDTO dto) {

        EndUser user = endUserRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        endUserMapper.partialUpdate(dto, user);

        EndUser updatedUser = endUserRepository.save(user);

        return endUserMapper.toDto(updatedUser);
    }

    /*
     * ===================================================== BLOCK / DELETE
     * =====================================================
     */

    @Override
    public void blockUser(String userId) {
        EndUser user = endUserRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        user.setIsBlocked((byte) 1);
    }

    @Override
    public void deleteUser(String userId) {
        EndUser user = endUserRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        endUserRepository.delete(user);
    }

    /*
     * ===================================================== UTIL
     * =====================================================
     */


    private String generateUserUniqueId() {
        byte[] randomBytes = new byte[5]; // 5 bytes = 40 bits
        new SecureRandom().nextBytes(randomBytes);
        return "USR-" +FORMATTER.format(Instant.now()) +"-" + SecurityUtil.bytesToHex(randomBytes);
    }
}
