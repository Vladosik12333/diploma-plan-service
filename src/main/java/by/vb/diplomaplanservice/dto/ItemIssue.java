package by.vb.diplomaplanservice.dto;

import by.vb.diplomaplanservice.entity.PlanItem;
import by.vb.diplomaplanservice.entity.enums.PlanItemIssueType;

public record ItemIssue(PlanItem item, PlanItemIssueType type) {
}
