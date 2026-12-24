package by.vb.diplomaplanservice.service.impl;

import by.vb.diplomaplanservice.dto.llm.LlmPlanResponse;
import by.vb.diplomaplanservice.entity.PlanItem;
import by.vb.diplomaplanservice.entity.PlanVariant;
import by.vb.diplomaplanservice.entity.PlanVariantType;
import by.vb.diplomaplanservice.repository.PlanVariantRepository;
import by.vb.diplomaplanservice.service.GeneratedPlanService;
import by.vb.diplomaplanservice.service.PlanItemService;
import by.vb.diplomaplanservice.service.PlanVariantService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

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
	public PlanVariant create(final Long planId, final LlmPlanResponse llmPlan) {
		final PlanVariant variant = new PlanVariant();

		variant.setGeneratedPlan(generatedPlanService.getReference(planId));
		variant.setType(PlanVariantType.INITIAL);

		planItemService.buildItems(planId, llmPlan).forEach(variant::addItem);

		final PlanVariant saved = planVariantRepository.save(variant);

		log.info("Saved variant. planId={}, type={}, items={}", planId, saved.getType(),
				saved.getItems().size());

		return saved;
	}

	@Override
	@Transactional
	public PlanVariant create(final Long planId, final List<PlanItem> items) {
		final PlanVariant variant = new PlanVariant();

		variant.setGeneratedPlan(generatedPlanService.getReference(planId));
		variant.setType(PlanVariantType.OPTIMIZED);

		items.forEach(variant::addItem);

		final PlanVariant saved = planVariantRepository.save(variant);

		log.info("Saved variant. planId={}, type={}, items={}", planId, saved.getType(),
				saved.getItems().size());

		return saved;
	}
}
