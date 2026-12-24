package by.vb.diplomaplanservice.dto;

import by.vb.diplomaplanservice.entity.GenerationStatus;
import by.vb.diplomaplanservice.entity.LlmProvider;
import by.vb.diplomaplanservice.entity.PlanFailureReason;

import java.time.Instant;
import lombok.Builder;

@Builder
public record GeneratedPlanResponse(
	Long id,
	Long tripId,
	GenerationStatus status,
	LlmProvider provider,
	String model,
	GenerationStatus failedStatus,
	PlanFailureReason failureReason,
	PlanVariantResponse initial,
	PlanVariantResponse optimized,
	Instant createdAt,
	Instant finishedAt,
	Long generationSeconds
) {
}
