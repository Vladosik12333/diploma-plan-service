package by.vb.diplomaplanservice.mapper;

import by.vb.diplomaplanservice.entity.PlanItemIssue;
import by.vb.diplomaplanservice.entity.enums.PlanItemIssueType;
import org.springframework.stereotype.Component;

@Component
public class PlanItemIssueMapper implements Mapper<PlanItemIssue, PlanItemIssueType> {
	@Override
	public PlanItemIssueType mapTo(final PlanItemIssue entity) {
		return entity.getType();
	}
}
