package by.vb.diplomaplanservice.entity.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum PlanItemIssueType {
	NOT_FOUND(PlanItemIssueSeverity.FATAL),
	PERMANENTLY_CLOSED(PlanItemIssueSeverity.FATAL),
	DUPLICATE(PlanItemIssueSeverity.FATAL),
	CLOSED_AT_VISIT_TIME(PlanItemIssueSeverity.FIXABLE),
	NOT_ENOUGH_TRAVEL_TIME(PlanItemIssueSeverity.FIXABLE);

	private final PlanItemIssueSeverity severity;
}
