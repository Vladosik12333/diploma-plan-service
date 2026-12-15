package by.vb.diplomaplanservice.service;

import by.vb.diplomaplanservice.dto.llm.response.LlmPlan;
import by.vb.diplomaplanservice.entity.PlanItem;
import by.vb.diplomaplanservice.entity.PlanVariant;

import java.util.List;

public interface PlanVariantService {
	PlanVariant create(Long planId, LlmPlan llmPlan);

	PlanVariant create(Long planId, List<PlanItem> items);
}
