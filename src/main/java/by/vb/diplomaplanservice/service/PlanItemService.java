package by.vb.diplomaplanservice.service;

import by.vb.diplomaplanservice.dto.llm.LlmPlanResponse;
import by.vb.diplomaplanservice.entity.PlanItem;
import by.vb.diplomaplanservice.entity.PlanItemChangeType;

import java.util.List;

public interface PlanItemService {
	List<PlanItem> buildItems(Long planId, LlmPlanResponse llmPlan);

	PlanItem updateChangeType(Long itemId, PlanItemChangeType changeType);
}
