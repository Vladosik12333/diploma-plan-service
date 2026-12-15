package by.vb.diplomaplanservice.dto.llm.response;

import lombok.Builder;

@Builder
public record LlmPlanReview(
	LlmPlanScores optimized,
	LlmPlanScores initial
) {
}
