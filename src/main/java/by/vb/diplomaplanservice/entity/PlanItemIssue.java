package by.vb.diplomaplanservice.entity;

import by.vb.diplomaplanservice.entity.enums.PlanItemIssueType;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Table(name = "plan_item_issues")
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(exclude = "planItem")
@ToString(exclude = "planItem")
public class PlanItemIssue {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "plan_item_id", nullable = false)
	private PlanItem planItem;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 30)
	private PlanItemIssueType type;

	@CreationTimestamp
	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	@UpdateTimestamp
	@Column(name = "updated_at", nullable = false)
	private Instant updatedAt;
}
