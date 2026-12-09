package by.vb.diplomaplanservice.mapper;

import by.vb.diplomaplanservice.dto.PlanItemResponse;
import by.vb.diplomaplanservice.dto.PlanVariantResponse;
import by.vb.diplomaplanservice.entity.PlanItem;
import by.vb.diplomaplanservice.entity.PlanVariant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class PlanVariantResponseMapper implements Mapper<PlanVariant, PlanVariantResponse> {
	private static final Comparator<PlanItem> ITEM_ORDER = Comparator.comparing(PlanItem::getDayDate)
			.thenComparing(PlanItem::getStartTime, Comparator.nullsLast(Comparator.naturalOrder()))
			.thenComparing(PlanItem::getId);

	private final PlanItemResponseMapper planItemResponseMapper;
	private final PlanReviewResponseMapper planReviewResponseMapper;

	@Override
	public PlanVariantResponse mapTo(final PlanVariant entity) {
		final List<PlanItem> items = entity.getItems().stream().sorted(ITEM_ORDER).toList();
		final List<PlanItemResponse> itemResponses = new ArrayList<>();

		for (int i = 0; i < items.size(); i++) {
			final PlanItem item = items.get(i);
			final PlanItem previous = i > 0 && items.get(i - 1).getDayDate().equals(item.getDayDate())
					? items.get(i - 1)
					: null;

			itemResponses.add(planItemResponseMapper.mapTo(item, previous));
		}

		return PlanVariantResponse.builder()
				.id(entity.getId())
				.type(entity.getType())
				.items(itemResponses)
				.review(Optional.of(entity.getReview()).map(planReviewResponseMapper::mapTo).orElse(null))
				.build();
	}
}
