package uz.azamatkuanov.multi_tenant.model.dto.company;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateCompanyRequest(
        @NotBlank(message = "Do'kon nomi kiritilishi shart")
        @Size(max = 150)
        String companyName,

        @Size(max = 255)
        String address,

        @DecimalMin(value = "-90.0", message = "Latitude -90 dan kichik bo'lmasligi kerak")
        @DecimalMax(value = "90.0", message = "Latitude 90 dan katta bo'lmasligi kerak")
        Double latitude,

        @DecimalMin(value = "-180.0", message = "Longitude -180 dan kichik bo'lmasligi kerak")
        @DecimalMax(value = "180.0", message = "Longitude 180 dan katta bo'lmasligi kerak")
        Double longitude,

        @Size(max = 20)
        String phone,

        @NotBlank(message = "Egasi (OWNER) ismi kiritilishi shart")
        String ownerFullName,

        @NotBlank(message = "Username kiritilishi shart")
        @Size(min = 3, max = 50)
        String ownerUsername,

        @NotBlank(message = "Parol kiritilishi shart")
        @Size(min = 6)
        String ownerPassword
) {}