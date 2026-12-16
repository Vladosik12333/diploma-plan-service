package by.vb.diplomaplanservice.service;

import by.vb.diplomaplanservice.dto.llm.response.LlmPlanScores;
import by.vb.diplomaplanservice.entity.PlanReview;
import by.vb.diplomaplanservice.entity.PlanVariant;

public interface PlanReviewService {
	PlanReview create(PlanVariant planVariant, String model, LlmPlanScores scores);
}
