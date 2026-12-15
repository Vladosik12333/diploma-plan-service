package by.vb.diplomaplanservice.service;

import by.vb.diplomaplanservice.dto.OptimizationContext;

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
}
