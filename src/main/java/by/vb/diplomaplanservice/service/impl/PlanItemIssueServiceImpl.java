package by.vb.diplomaplanservice.service.impl;

import by.vb.diplomaplanservice.entity.PlanItem;
import by.vb.diplomaplanservice.entity.PlanItemIssue;
import by.vb.diplomaplanservice.entity.enums.PlanItemIssueType;
import by.vb.diplomaplanservice.repository.PlanItemIssueRepository;
import by.vb.diplomaplanservice.service.PlanItemIssueService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PlanItemIssueServiceImpl implements PlanItemIssueService {
	private final PlanItemIssueRepository planItemIssueRepository;

	@Override
	@Transactional
	public PlanItemIssue create(final PlanItem item, final PlanItemIssueType type) {
		final PlanItemIssue issue = new PlanItemIssue();

		item.addIssue(issue);
		issue.setType(type);

		return planItemIssueRepository.save(issue);
	}
}
