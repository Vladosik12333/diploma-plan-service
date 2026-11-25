package by.vb.diplomaplanservice.service.impl;

import by.vb.diplomaplanservice.dto.llm.response.LlmPlan;
import by.vb.diplomaplanservice.entity.PlanVariant;
import by.vb.diplomaplanservice.entity.enums.PlanVariantType;
import by.vb.diplomaplanservice.repository.PlanVariantRepository;
import by.vb.diplomaplanservice.service.GeneratedPlanService;
import by.vb.diplomaplanservice.service.PlanItemService;
import by.vb.diplomaplanservice.service.PlanVariantService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class PlanVariantServiceImpl implements PlanVariantService {
	private final PlanVariantRepository planVariantRepository;
	private final PlanItemService planItemService;
	private final GeneratedPlanService generatedPlanService;

	@Override
	@Transactional
	public PlanVariant createInitial(final Long planId, final LlmPlan llmPlan) {
		final PlanVariant variant = new PlanVariant();

		variant.setGeneratedPlan(generatedPlanService.getReference(planId));
		variant.setType(PlanVariantType.INITIAL);

		final PlanVariant saved = planVariantRepository.save(variant);

		planItemService.createItems(saved, llmPlan);

		log.info("Saved INITIAL variant. planId={}, items={}", planId, saved.getItems().size());

		return saved;
	}
}
