package com.skillpath.mapper;

import com.skillpath.dto.AuthDtos.UserProfileResponse;
import com.skillpath.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserProfileResponse toProfileResponse(User user) {
        return new UserProfileResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getTargetRole(),
                user.getBio(),
                user.getGithubUrl(),
                user.getLinkedinUrl()
        );
    }
}
