package dk.via.sep3.drivia.tier2.dto.request;

import jakarta.validation.constraints.NotBlank;

public record LocationRequest(

    @NotBlank(message = "Location name is required")
    String name,

    @NotBlank(message = "Location address is required")
    String address

) {
}