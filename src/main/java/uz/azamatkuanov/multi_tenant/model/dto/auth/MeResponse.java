package uz.azamatkuanov.multi_tenant.model.dto.auth;

import uz.azamatkuanov.multi_tenant.model.enums.Role;

public record MeResponse(
        Long userId,
        Long companyId,
        String username,
        Role role
) {}