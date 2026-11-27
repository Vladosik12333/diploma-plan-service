package by.vb.diplomaplanservice.client.llm;

import by.vb.diplomaplanservice.entity.enums.LlmCallType;
import by.vb.diplomaplanservice.entity.enums.LlmProvider;
import org.springframework.ai.chat.messages.Message;

import java.util.List;

public interface LlmClient {
	<T> T call(Long planId, LlmCallType type, LlmProvider provider, String model,
			List<Message> messages, Class<T> responseType);
}
