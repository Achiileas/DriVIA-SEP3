package dk.via.sep3.drivia.tier2.dto.request;

import jakarta.validation.constraints.NotBlank;

public record VehicleStatusRequest(

    @NotBlank(message = "Vehicle status is required")
    String status

) {
}