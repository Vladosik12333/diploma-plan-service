package by.vb.diplomaplanservice.service.impl;

import by.vb.diplomaplanservice.dto.llm.response.LlmPlanItem;
import by.vb.diplomaplanservice.entity.GeneratedPlan;
import by.vb.diplomaplanservice.entity.PlanPlace;
import by.vb.diplomaplanservice.repository.PlanPlaceRepository;
import by.vb.diplomaplanservice.service.PlanPlaceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PlanPlaceServiceImpl implements PlanPlaceService {
	private final PlanPlaceRepository planPlaceRepository;

	@Override
	@Transactional
	public PlanPlace create(final GeneratedPlan plan, final LlmPlanItem llmItem) {
		final PlanPlace place = new PlanPlace();

		place.setGeneratedPlan(plan);
		place.setName(llmItem.name());
		place.setImportance(llmItem.importance());

		return planPlaceRepository.save(place);
	}
}
