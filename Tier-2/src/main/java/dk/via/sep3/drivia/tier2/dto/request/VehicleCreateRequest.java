package dk.via.sep3.drivia.tier2.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

public record VehicleCreateRequest(

    @NotBlank(message = "Registration number is required")
    String registrationNo,

    @NotBlank(message = "Model is required")
    String model,

    @NotNull(message = "Production date is required")
    LocalDate productionDate,

    @Positive(message = "Horsepower must be greater than 0")
    int horsepower,

    @NotBlank(message = "Category is required")
    String category,

    @NotBlank(message = "Gearbox is required")
    String gearbox,

    @Positive(message = "Price per day must be greater than 0")
    int pricePerDay,

    @Positive(message = "Location ID must be greater than 0")
    int locationId

) {
}