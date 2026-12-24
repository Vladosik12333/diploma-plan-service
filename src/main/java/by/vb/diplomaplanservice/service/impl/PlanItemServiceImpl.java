package by.vb.diplomaplanservice.service.impl;

import by.vb.diplomaplanservice.dto.llm.LlmPlanResponse;
import by.vb.diplomaplanservice.entity.PlanItem;
import by.vb.diplomaplanservice.entity.PlanItemChangeType;
import by.vb.diplomaplanservice.repository.PlanItemRepository;
import by.vb.diplomaplanservice.service.PlanItemService;
import by.vb.diplomaplanservice.service.PlanPlaceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PlanItemServiceImpl implements PlanItemService {
	private final PlanItemRepository planItemRepository;
	private final PlanPlaceService planPlaceService;

	@Override
	@Transactional
	public List<PlanItem> buildItems(final Long planId, final LlmPlanResponse llmPlan) {
		return llmPlan.days()
				.stream()
				.flatMap(day -> day.items().stream().map(llmItem -> PlanItem.builder()
						.place(planPlaceService.create(planId, llmItem.name(), llmItem.importance()))
						.dayDate(day.date())
						.startTime(llmItem.startTime())
						.endTime(llmItem.endTime())
						.build()))
				.toList();
	}

	@Override
	@Transactional
	public PlanItem updateChangeType(final Long itemId, final PlanItemChangeType changeType) {
		final PlanItem item = planItemRepository.getReferenceById(itemId);

		item.setChangeType(changeType);

		return item;
	}
}
