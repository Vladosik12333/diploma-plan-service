package by.vb.diplomaplanservice.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Builder;

@Builder
public record GeneratePlanRequest(@NotNull @Positive Long tripId) {
}
