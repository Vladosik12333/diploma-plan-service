package by.vb.diplomaplanservice.constant;

import lombok.experimental.UtilityClass;

@UtilityClass
public final class PlanConstants {
	public static final String MIN_IMPORTANCE = "1";
	public static final String MAX_IMPORTANCE = "5";
	public static final int PLACE_NAME_MAX_LENGTH = 255;
	public static final String NOT_BLANK_PATTERN = "\\S";
	public static final int ERROR_MESSAGE_MAX_LENGTH = 500;
	public static final String PLAN_GENERATION_EXECUTOR = "planGenerationExecutor";
	public static final String PLAN_GENERATION_THREAD_PREFIX = "plan-gen-";
	public static final String TIME_PATTERN = "HH:mm[:ss][XXX]";
}
