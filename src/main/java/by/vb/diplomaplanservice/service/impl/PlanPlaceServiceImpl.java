package by.vb.diplomaplanservice.service.impl;

import by.vb.diplomaplanservice.constant.PlanConstants;
import by.vb.diplomaplanservice.entity.PlanPlace;
import by.vb.diplomaplanservice.entity.enums.PlanPlaceSource;
import by.vb.diplomaplanservice.repository.PlanPlaceRepository;
import by.vb.diplomaplanservice.service.GeneratedPlanService;
import by.vb.diplomaplanservice.service.PlanPlaceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PlanPlaceServiceImpl implements PlanPlaceService {
	private final PlanPlaceRepository planPlaceRepository;
	private final GeneratedPlanService generatedPlanService;

	@Override
	@Transactional
	public PlanPlace create(final Long planId, final String name, final Integer importance) {
		final PlanPlace place = new PlanPlace();

		place.setGeneratedPlan(generatedPlanService.getReference(planId));
		place.setName(name);
		place.setImportance(importance);
		place.setSource(PlanPlaceSource.LLM);

		return planPlaceRepository.save(place);
	}

	@Override
	@Transactional
	public PlanPlace create(final Long planId, final String name, final String googlePlaceId) {
		final PlanPlace place = new PlanPlace();

		place.setGeneratedPlan(generatedPlanService.getReference(planId));
		place.setName(name);
		place.setGooglePlaceId(googlePlaceId);
		place.setImportance(PlanConstants.SUBSTITUTE_IMPORTANCE);
		place.setSource(PlanPlaceSource.SEARCH);

		return planPlaceRepository.save(place);
	}

	@Override
	@Transactional
	public PlanPlace updateGooglePlaceId(final Long placeId, final String googlePlaceId) {
		final PlanPlace place = planPlaceRepository.getReferenceById(placeId);

		place.setGooglePlaceId(googlePlaceId);

		return place;
	}
}
