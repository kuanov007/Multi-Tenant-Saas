package uz.azamatkuanov.multi_tenant.model.dto.auth;

import uz.azamatkuanov.multi_tenant.model.enums.Role;

public record AuthResponse(
        String accessToken,
        Long userId,
        Long companyId,
        String username,
        Role role
) {}