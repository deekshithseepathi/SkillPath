package com.skillpath.service;

import com.skillpath.dto.AuthDtos.UpdateProfileRequest;
import com.skillpath.dto.AuthDtos.UserProfileResponse;
import com.skillpath.entity.User;
import com.skillpath.mapper.UserMapper;
import com.skillpath.repository.UserRepository;
import com.skillpath.security.CurrentUserProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Manages authenticated user profile retrieval and updates.
 */
@Service
public class UserService {

    private final CurrentUserProvider currentUserProvider;
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public UserService(
            CurrentUserProvider currentUserProvider,
            UserRepository userRepository,
            UserMapper userMapper) {
        this.currentUserProvider = currentUserProvider;
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    public UserProfileResponse getCurrentProfile() {
        return userMapper.toProfileResponse(currentUserProvider.getCurrentUser());
    }

    @Transactional
    public UserProfileResponse updateCurrentProfile(UpdateProfileRequest request) {
        User user = currentUserProvider.getCurrentUser();
        user.setFullName(request.fullName().trim());
        user.setTargetRole(request.targetRole());
        user.setBio(request.bio());
        user.setGithubUrl(request.githubUrl());
        user.setLinkedinUrl(request.linkedinUrl());
        User saved = userRepository.save(user);
        return userMapper.toProfileResponse(saved);
    }
}
