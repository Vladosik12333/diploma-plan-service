package by.vb.diplomaplanservice.exception;

import by.vb.diplomaplanservice.entity.enums.PlanFailureReason;
import lombok.Getter;

@Getter
public abstract class PlanGenerationException extends RuntimeException {
	private final PlanFailureReason reason;

	protected PlanGenerationException(final PlanFailureReason reason, final String message) {
		super(message);
		this.reason = reason;
	}

	protected PlanGenerationException(final PlanFailureReason reason, final String message, final Throwable cause) {
		super(message, cause);
		this.reason = reason;
	}
}
