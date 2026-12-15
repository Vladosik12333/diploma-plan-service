package by.vb.diplomaplanservice.constant;

import by.vb.diplomaplanservice.entity.PlanItem;
import lombok.experimental.UtilityClass;

import java.util.Comparator;

@UtilityClass
public final class PlanConstants {
	public static final Comparator<PlanItem> ITEM_ORDER = Comparator.comparing(PlanItem::getDayDate)
			.thenComparing(PlanItem::getStartTime, Comparator.nullsLast(Comparator.naturalOrder()))
			.thenComparing(PlanItem::getId);
	public static final String MIN_IMPORTANCE = "1";
	public static final String MAX_IMPORTANCE = "5";
	public static final int PLACE_NAME_MIN_LENGTH = 1;
	public static final int PLACE_NAME_MAX_LENGTH = 255;
	public static final int MIN_PLAN_DAYS = 1;
	public static final int MIN_DAY_ITEMS = 1;
	public static final String NOT_BLANK_PATTERN = "\\S";
	public static final int ERROR_MESSAGE_MAX_LENGTH = 500;
	public static final String PLAN_GENERATION_EXECUTOR = "planGenerationExecutor";
	public static final String PLAN_GENERATION_THREAD_PREFIX = "plan-gen-";
	public static final String TIME_FORMAT = "HH:mm";
	public static final String TIME_REGEX = "^([01]\\d|2[0-3]):[0-5]\\d$";
}
