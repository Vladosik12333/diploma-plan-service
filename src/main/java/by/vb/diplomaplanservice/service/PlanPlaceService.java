package by.vb.diplomaplanservice.service;

import by.vb.diplomaplanservice.dto.llm.response.LlmPlanItem;
import by.vb.diplomaplanservice.entity.GeneratedPlan;
import by.vb.diplomaplanservice.entity.PlanPlace;

public interface PlanPlaceService {
	PlanPlace create(GeneratedPlan plan, LlmPlanItem llmItem);
}
