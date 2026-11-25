package by.vb.diplomaplanservice.service;

import by.vb.diplomaplanservice.entity.PlanItem;
import by.vb.diplomaplanservice.entity.PlanItemIssue;
import by.vb.diplomaplanservice.entity.enums.PlanItemIssueType;

public interface PlanItemIssueService {
	PlanItemIssue create(PlanItem item, PlanItemIssueType type);
}
