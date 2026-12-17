package by.vb.diplomaplanservice.entity;

import by.vb.diplomaplanservice.entity.enums.GenerationStatus;
import by.vb.diplomaplanservice.entity.enums.LlmProvider;
import by.vb.diplomaplanservice.entity.enums.PlanFailureReason;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "generated_plans")
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(exclude = "variants")
@ToString(exclude = "variants")
public class GeneratedPlan {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "trip_id", nullable = false)
	private Long tripId;

	@Column(name = "user_id", nullable = false)
	private Long userId;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private GenerationStatus status;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private LlmProvider provider;

	@Column(nullable = false, length = 100)
	private String model;

	@Enumerated(EnumType.STRING)
	@Column(name = "failed_status", length = 20)
	private GenerationStatus failedStatus;

	@Enumerated(EnumType.STRING)
	@Column(name = "failure_reason", length = 30)
	private PlanFailureReason failureReason;

	@CreationTimestamp
	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	@UpdateTimestamp
	@Column(name = "updated_at", nullable = false)
	private Instant updatedAt;

	@OneToMany(mappedBy = "generatedPlan", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<PlanVariant> variants = new ArrayList<>();
}
