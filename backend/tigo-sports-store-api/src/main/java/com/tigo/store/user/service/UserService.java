package com.tigo.store.user.service;

import com.tigo.store.common.util.SecurityUtils;
import com.tigo.store.user.dto.UpdateProfileRequest;
import com.tigo.store.user.dto.UserProfileResponse;
import com.tigo.store.user.entity.User;
import com.tigo.store.user.mapper.UserMapper;
import com.tigo.store.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final SecurityUtils securityUtils;

    public UserService(UserRepository userRepository, SecurityUtils securityUtils) {
        this.userRepository = userRepository;
        this.securityUtils = securityUtils;
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getProfile() {
        return UserMapper.toProfileResponse(securityUtils.getCurrentUser());
    }

    @Transactional
    public UserProfileResponse updateProfile(UpdateProfileRequest request) {
        User user = securityUtils.getCurrentUser();
        UserMapper.updateEntity(user, request);
        User saved = userRepository.save(user);
        return UserMapper.toProfileResponse(saved);
    }
}
