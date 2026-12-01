package dk.via.sep3.drivia.tier2.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;

public record ReservationCreateRequest(

    @Positive(message = "Vehicle ID must be greater than 0")
    int vehicleId,

    @NotNull(message = "Pickup date is required")
    LocalDateTime pickupDate,

    @NotNull(message = "Return date is required")
    LocalDateTime returnDate

) {
}