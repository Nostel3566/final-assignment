package kr.remind.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "recovery_log")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RecoveryLog {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "memory_id", nullable = false)
	private Memory memory;

	@Column(name = "recovered_at", nullable = false)
	private LocalDateTime recoveredAt;

	@Column(name = "action_content", nullable = false, length = 300)
	private String actionContent;

	@Column(length = 500)
	private String feeling;

	public RecoveryLog(Memory memory, LocalDateTime recoveredAt, String actionContent, String feeling) {
		this.memory = memory;
		this.recoveredAt = recoveredAt;
		this.actionContent = actionContent;
		this.feeling = feeling;
	}

}
