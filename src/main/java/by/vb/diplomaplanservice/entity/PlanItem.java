package by.vb.diplomaplanservice.entity;

import jakarta.persistence.*;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "plan_items")
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(exclude = {"planVariant", "place", "issues"})
@ToString(exclude = {"planVariant", "place", "issues"})
public class PlanItem {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "plan_variant_id", nullable = false)
	private PlanVariant planVariant;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "plan_place_id", nullable = false)
	private PlanPlace place;

	@Column(name = "day_date", nullable = false)
	private LocalDate dayDate;

	@Column(name = "start_time")
	private LocalTime startTime;

	@Column(name = "end_time")
	private LocalTime endTime;

	@Column(name = "travel_minutes")
	private Integer travelMinutes;

	@Enumerated(EnumType.STRING)
	@Column(name = "change_type", length = 30)
	private PlanItemChangeType changeType;

	@CreationTimestamp
	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	@UpdateTimestamp
	@Column(name = "updated_at", nullable = false)
	private Instant updatedAt;

	@OneToMany(mappedBy = "planItem", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<PlanItemIssue> issues = new ArrayList<>();

	@Builder(toBuilder = true)
	public PlanItem(final PlanPlace place, final LocalDate dayDate, final LocalTime startTime,
			final LocalTime endTime, final Integer travelMinutes, final PlanItemChangeType changeType) {
		this.place = place;
		this.dayDate = dayDate;
		this.startTime = startTime;
		this.endTime = endTime;
		this.travelMinutes = travelMinutes;
		this.changeType = changeType;
	}

	public void addIssue(final PlanItemIssue issue) {
		issue.setPlanItem(this);
		issues.add(issue);
	}
}
