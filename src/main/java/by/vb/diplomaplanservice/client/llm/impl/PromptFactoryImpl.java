package by.vb.diplomaplanservice.client.llm.impl;

import by.vb.diplomaplanservice.client.llm.PromptFactory;
import by.vb.diplomaplanservice.constant.ScheduleConstants;
import by.vb.diplomaplanservice.dto.trip.TripResponse;
import by.vb.diplomaplanservice.entity.PlanVariant;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PromptFactoryImpl implements PromptFactory {
	private static final SystemPromptTemplate PLAN_SYSTEM_TEMPLATE =
			new SystemPromptTemplate(new ClassPathResource("prompts/plan-system.st"));
	private static final PromptTemplate PLAN_USER_TEMPLATE =
			new PromptTemplate(new ClassPathResource("prompts/plan-user.st"));
	private static final SystemPromptTemplate REVIEW_SYSTEM_TEMPLATE =
			new SystemPromptTemplate(new ClassPathResource("prompts/review-system.st"));
	private static final PromptTemplate REVIEW_USER_TEMPLATE =
			new PromptTemplate(new ClassPathResource("prompts/review-user.st"));

	@Override
	public List<Message> planPrompt(final TripResponse trip) {
		return List.of(PLAN_SYSTEM_TEMPLATE.createMessage(), PLAN_USER_TEMPLATE.createMessage(tripVariables(trip)));
	}

	@Override
	public List<Message> reviewPrompt(final TripResponse trip, final PlanVariant optimized,
			final PlanVariant initial) {
		final Map<String, Object> variables = tripVariables(trip);

		variables.put("optimized", renderPlan(optimized));
		variables.put("initial", renderPlan(initial));

		return List.of(REVIEW_SYSTEM_TEMPLATE.createMessage(), REVIEW_USER_TEMPLATE.createMessage(variables));
	}

	private String renderPlan(final PlanVariant variant) {
		return variant.getItems().stream()
				.sorted(ScheduleConstants.ITEM_ORDER)
				.map(item -> "- " + item.getDayDate() + " " + item.getStartTime() + "-" + item.getEndTime() + " "
						+ item.getPlace().getName() + item.getIssues().stream()
						.map(issue -> " [" + issue.getType() + "]")
						.collect(Collectors.joining()))
				.collect(Collectors.joining("\n"));
	}

	private Map<String, Object> tripVariables(final TripResponse trip) {
		final Map<String, Object> variables = new HashMap<>();

		variables.put("title", trip.title());
		variables.put("city", trip.location().city());
		variables.put("country", trip.location().country());
		variables.put("startDate", trip.startDate());
		variables.put("endDate", trip.endDate());
		variables.put("mealsPerDay", trip.mealsPerDay());
		variables.put("travelMode", trip.travelMode().name().replace('_', ' '));
		variables.put("categories", trip.categories().stream()
				.map(category -> "- " + category.name() + ": " + category.description())
				.collect(Collectors.joining("\n")));

		return variables;
	}
}
