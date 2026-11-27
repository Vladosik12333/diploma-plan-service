package by.vb.diplomaplanservice.client.llm;

import by.vb.diplomaplanservice.dto.trip.TripResponse;
import org.springframework.ai.chat.messages.Message;

import java.util.List;

public interface PromptFactory {
	List<Message> planPrompt(TripResponse trip);
}
