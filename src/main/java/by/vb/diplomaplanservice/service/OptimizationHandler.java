package by.vb.diplomaplanservice.service;

import by.vb.diplomaplanservice.dto.GroundedPlace;
import by.vb.diplomaplanservice.dto.ItemIssue;
import by.vb.diplomaplanservice.dto.OptimizationContext;
import by.vb.diplomaplanservice.entity.PlanItem;
import by.vb.diplomaplanservice.entity.PlanPlace;
import by.vb.diplomaplanservice.entity.enums.PlanItemIssueType;
import com.google.maps.places.v1.Place;

import java.util.Optional;

public abstract class OptimizationHandler {
	private OptimizationHandler next;

	public static OptimizationHandler link(final OptimizationHandler first, final OptimizationHandler... chain) {
		OptimizationHandler head = first;

		for (final OptimizationHandler nextInChain : chain) {
			head.next = nextInChain;
			head = nextInChain;
		}

		return first;
	}

	public abstract boolean handle(OptimizationContext context);

	protected boolean handleNext(final OptimizationContext context) {
		if (next == null) {
			return true;
		}

		return next.handle(context);
	}

	protected Optional<Place> findPlace(final OptimizationContext context, final PlanPlace planPlace) {
		return context.groundedPlaces()
				.stream()
				.filter(grounded -> grounded.planPlace().getId().equals(planPlace.getId()))
				.map(GroundedPlace::place)
				.findFirst();
	}

	protected Optional<PlanItemIssueType> findIssue(final OptimizationContext context, final PlanItem item) {
		return context.issues()
				.stream()
				.filter(issue -> issue.item().getId().equals(item.getId()))
				.map(ItemIssue::type)
				.findFirst();
	}
}
