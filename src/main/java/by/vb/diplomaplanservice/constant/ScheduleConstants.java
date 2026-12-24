package by.vb.diplomaplanservice.constant;

import by.vb.diplomaplanservice.entity.PlanItem;
import lombok.experimental.UtilityClass;

import java.time.Duration;
import java.time.LocalTime;
import java.util.Comparator;

@UtilityClass
public final class ScheduleConstants {
	public static final LocalTime DAY_START = LocalTime.of(8, 0);
	public static final LocalTime DAY_END = LocalTime.of(20, 0);
	public static final long DAY_DURATION_MINUTES = Duration.between(DAY_START, DAY_END).toMinutes();
	public static final int SCHEDULE_STEP_MINUTES = 5;
	public static final Comparator<PlanItem> ITEM_ORDER = Comparator.comparing(PlanItem::getDayDate)
			.thenComparing(PlanItem::getStartTime, Comparator.nullsLast(Comparator.naturalOrder()))
			.thenComparing(PlanItem::getId);
}
