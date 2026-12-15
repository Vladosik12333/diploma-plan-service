package by.vb.diplomaplanservice.client.llm;

import by.vb.diplomaplanservice.dto.trip.TripResponse;
import by.vb.diplomaplanservice.entity.PlanVariant;
import org.springframework.ai.chat.messages.Message;

import java.util.List;

public interface PromptFactory {
	List<Message> planPrompt(TripResponse trip);

	List<Message> reviewPrompt(TripResponse trip, PlanVariant optimized, PlanVariant initial);
}
