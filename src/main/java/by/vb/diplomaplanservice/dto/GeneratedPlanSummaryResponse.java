package by.vb.diplomaplanservice.dto;

import by.vb.diplomaplanservice.entity.GenerationStatus;
import by.vb.diplomaplanservice.entity.LlmProvider;

import java.time.Instant;
import lombok.Builder;

@Builder
public record GeneratedPlanSummaryResponse(
	Long id,
	Long tripId,
	GenerationStatus status,
	LlmProvider provider,
	String model,
	Instant createdAt
) {
}
