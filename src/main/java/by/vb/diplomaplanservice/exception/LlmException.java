package by.vb.diplomaplanservice.exception;

import by.vb.diplomaplanservice.entity.enums.LlmCallType;
import by.vb.diplomaplanservice.entity.enums.PlanFailureReason;
import lombok.Getter;

@Getter
public class LlmException extends PlanGenerationException {
	private final LlmCallType type;

	public LlmException(final LlmCallType type, final PlanFailureReason reason, final String message) {
		super(reason, message);
		this.type = type;
	}

	public LlmException(final LlmCallType type, final PlanFailureReason reason, final String message,
			final Throwable cause) {
		super(reason, message, cause);
		this.type = type;
	}

}
