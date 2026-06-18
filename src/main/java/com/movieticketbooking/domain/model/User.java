package com.movieticketbooking.domain.model;

import com.movieticketbooking.domain.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {

    private String userID;
    private String username;
    private String password;
    private String email;
    private Role role;
}
