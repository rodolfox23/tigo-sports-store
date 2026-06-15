package com.tigo.store.user.repository;

import com.tigo.store.common.constants.ValidationMessages;
import com.tigo.store.common.enums.ErrorCode;
import com.tigo.store.common.exception.ResourceNotFoundException;
import com.tigo.store.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    default User requireByEmail(String email) {
        return findByEmail(email).orElseThrow(() -> new ResourceNotFoundException(
                ErrorCode.USER_NOT_FOUND, ValidationMessages.USER_NOT_FOUND));
    }
}
