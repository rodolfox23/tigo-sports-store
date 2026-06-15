package com.tigo.store.user.service;

import com.tigo.store.common.util.SecurityUtils;
import com.tigo.store.user.dto.UpdateProfileRequest;
import com.tigo.store.user.entity.User;
import com.tigo.store.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private SecurityUtils securityUtils;
    @InjectMocks private UserService userService;

    @Test
    void getProfile_shouldReturnCurrentUserProfile() {
        User user = User.builder()
                .id(1L).firstName("John").lastName("Doe")
                .email("john@test.com").shippingAddress("123 Main Street")
                .birthDate(LocalDate.of(1990, 1, 1)).build();
        when(securityUtils.getCurrentUser()).thenReturn(user);

        var profile = userService.getProfile();

        assertEquals("John", profile.getFirstName());
        assertEquals("john@test.com", profile.getEmail());
    }

    @Test
    void updateProfile_shouldPersistChanges() {
        User user = User.builder()
                .id(1L).firstName("John").lastName("Doe")
                .email("john@test.com").shippingAddress("123 Main Street")
                .birthDate(LocalDate.of(1990, 1, 1)).build();
        UpdateProfileRequest request = new UpdateProfileRequest();
        request.setFirstName("Jane");
        request.setLastName("Smith");
        request.setShippingAddress("456 Oak Avenue");
        request.setBirthDate(LocalDate.of(1991, 2, 2));

        when(securityUtils.getCurrentUser()).thenReturn(user);
        when(userRepository.save(user)).thenReturn(user);

        var profile = userService.updateProfile(request);

        assertEquals("Jane", profile.getFirstName());
        assertEquals("Smith", profile.getLastName());
        verify(userRepository).save(user);
    }
}
