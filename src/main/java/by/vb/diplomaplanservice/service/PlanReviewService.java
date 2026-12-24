package by.vb.diplomaplanservice.service;

import by.vb.diplomaplanservice.dto.llm.LlmPlanScoresResponse;
import by.vb.diplomaplanservice.entity.PlanReview;
import by.vb.diplomaplanservice.entity.PlanVariant;

public interface PlanReviewService {
	PlanReview create(PlanVariant planVariant, String model, LlmPlanScoresResponse scores);
}
