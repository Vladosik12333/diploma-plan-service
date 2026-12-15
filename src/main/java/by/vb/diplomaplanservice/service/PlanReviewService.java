package by.vb.diplomaplanservice.service;

import by.vb.diplomaplanservice.dto.llm.response.LlmPlanScores;
import by.vb.diplomaplanservice.entity.PlanReview;
import by.vb.diplomaplanservice.entity.PlanVariant;
import by.vb.diplomaplanservice.entity.enums.LlmProvider;

public interface PlanReviewService {
	PlanReview create(PlanVariant planVariant, LlmProvider provider, String model,
			LlmPlanScores scores);
}
