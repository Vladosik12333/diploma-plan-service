package by.vb.diplomaplanservice.service.impl;

import by.vb.diplomaplanservice.dto.llm.response.LlmPlan;
import by.vb.diplomaplanservice.dto.llm.response.LlmPlanDay;
import by.vb.diplomaplanservice.dto.llm.response.LlmPlanItem;
import by.vb.diplomaplanservice.entity.GeneratedPlan;
import by.vb.diplomaplanservice.entity.PlanItem;
import by.vb.diplomaplanservice.entity.PlanVariant;
import by.vb.diplomaplanservice.repository.PlanItemRepository;
import by.vb.diplomaplanservice.service.PlanItemService;
import by.vb.diplomaplanservice.service.PlanPlaceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PlanItemServiceImpl implements PlanItemService {
	private final PlanItemRepository planItemRepository;
	private final PlanPlaceService planPlaceService;

	@Override
	@Transactional
	public List<PlanItem> createItems(final PlanVariant variant, final LlmPlan plan) {
		final List<PlanItem> items = plan.days().stream()
				.map(day -> createDayItems(variant.getGeneratedPlan(), day))
				.flatMap(List::stream)
				.toList();

		items.forEach(variant::addItem);

		return planItemRepository.saveAll(items);
	}

	private List<PlanItem> createDayItems(final GeneratedPlan plan, final LlmPlanDay llmPlanDay) {
		final List<PlanItem> items = new ArrayList<>();

		for (final LlmPlanItem llmItem : llmPlanDay.items()) {
			final PlanItem item = new PlanItem();

			item.setPlace(planPlaceService.create(plan, llmItem));
			item.setDayDate(llmPlanDay.date());
			item.setPosition(items.size() + 1);
			item.setStartTime(llmItem.startTime());
			item.setEndTime(llmItem.endTime());
			item.setEstimatedCost(llmItem.estimatedCost());

			items.add(item);
		}

		return items;
	}
}
