package com.dtrLogistic.controller;

import com.dtrLogistic.dto.auth.CurrentUserResponse;
import com.dtrLogistic.security.UserPrincipal;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customer")
public class CustomerController {

    @GetMapping("/me")
    public CurrentUserResponse me(
            Authentication authentication
    ) {

        UserPrincipal principal =
                (UserPrincipal)
                        authentication.getPrincipal();

        String role =
                principal.getAuthorities()
                        .stream()
                        .findFirst()
                        .map(Object::toString)
                        .orElse("");

        return new CurrentUserResponse(
                principal.getId(),
                principal.getUsername(),
                role
        );
    }
}