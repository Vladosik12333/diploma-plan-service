package by.vb.diplomaplanservice.service;

import by.vb.diplomaplanservice.entity.LlmJournal;
import by.vb.diplomaplanservice.entity.LlmCallStatus;
import by.vb.diplomaplanservice.entity.LlmCallType;
import by.vb.diplomaplanservice.entity.LlmProvider;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;

public interface LlmJournalService {
	LlmJournal create(Long planId, LlmCallType type, LlmProvider provider, String model, Prompt prompt,
			ChatResponse response, LlmCallStatus status, long durationMs, Exception error);
}
