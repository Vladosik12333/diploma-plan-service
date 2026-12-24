package by.vb.diplomaplanservice.dto.llm;

import lombok.Builder;

@Builder
public record LlmPlanReviewResponse(
	LlmPlanScoresResponse optimized,
	LlmPlanScoresResponse initial
) {
}
