package by.vb.diplomaplanservice.service;

import by.vb.diplomaplanservice.dto.llm.LlmPlanResponse;
import by.vb.diplomaplanservice.entity.PlanItem;

import java.util.List;

public interface PlanItemService {
	List<PlanItem> buildItems(Long planId, LlmPlanResponse llmPlan);
}
