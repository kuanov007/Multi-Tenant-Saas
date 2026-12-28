package uz.azamatkuanov.multi_tenant.model.dto.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateSellerRequest(
        @NotBlank(message = "F.I.Sh kiritilishi shart")
        String fullName,

        @NotBlank(message = "Username kiritilishi shart")
        @Size(min = 3, max = 50)
        String username,

        @NotBlank(message = "Parol kiritilishi shart")
        @Size(min = 6)
        String password
) {}