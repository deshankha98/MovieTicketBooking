package com.movieticketbooking.service;

import com.movieticketbooking.converter.ModelConverter;
import com.movieticketbooking.domain.model.User;
import com.movieticketbooking.exception.ErrorCode;
import com.movieticketbooking.exception.MovieTicketManagementException;
import com.movieticketbooking.repository.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CurrentUserService {

    private final UserRepository userRepository;
    private final ModelConverter modelConverter;

    public CurrentUserService(UserRepository userRepository, ModelConverter modelConverter) {
        this.userRepository = userRepository;
        this.modelConverter = modelConverter;
    }

    @Transactional(readOnly = true)
    public User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username)
                .map(modelConverter::toModel)
                .orElseThrow(() -> new MovieTicketManagementException(
                        ErrorCode.NOT_FOUND, "Authenticated user not found: " + username));
    }
}
