package by.vb.diplomaplanservice.exception;

import by.vb.diplomaplanservice.entity.enums.LlmCallType;
import lombok.Getter;

@Getter
public class LlmException extends RuntimeException {
	private final LlmCallType type;

	public LlmException(final LlmCallType type, final String message) {
		super(message);
		this.type = type;
	}

	public LlmException(final LlmCallType type, final String message, final Throwable cause) {
		super(message, cause);
		this.type = type;
	}

}
