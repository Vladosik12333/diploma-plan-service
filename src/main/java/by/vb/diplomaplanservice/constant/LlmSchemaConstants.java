package by.vb.diplomaplanservice.constant;

import lombok.experimental.UtilityClass;

@UtilityClass
public final class LlmSchemaConstants {
	public static final String MIN_IMPORTANCE = "1";
	public static final String MAX_IMPORTANCE = "5";
	public static final String MIN_REVIEW_SCORE = "1";
	public static final String MAX_REVIEW_SCORE = "5";
	public static final int PLACE_NAME_MIN_LENGTH = 1;
	public static final int PLACE_NAME_MAX_LENGTH = 255;
	public static final int MIN_PLAN_DAYS = 1;
	public static final int MIN_DAY_ITEMS = 1;
	public static final String NOT_BLANK_PATTERN = "\\S";
	public static final String TIME_FORMAT = "HH:mm";
	public static final String TIME_REGEX = "^([01]\\d|2[0-3]):[0-5]\\d$";
}
