package kr.remind.domain;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemoryRepository extends JpaRepository<Memory, Long> {

	Optional<Memory> findByIdAndMemberId(Long id, Long memberId);

	List<Memory> findByMemberIdAndStatusNotOrderByCreatedAtDesc(Long memberId, MemoryStatus status);

	List<Memory> findByMemberIdAndStatusOrderByCreatedAtDesc(Long memberId, MemoryStatus status);

	List<Memory> findByMemberIdAndStatusInOrderByCreatedAtDesc(Long memberId, Collection<MemoryStatus> statuses);

	List<Memory> findByMemberIdAndTypeAndStatusAndRemindAtBetweenOrderByRemindAtAsc(Long memberId, MemoryType type,
			MemoryStatus status, LocalDateTime from, LocalDateTime to);

	List<Memory> findByMemberIdAndTypeAndStatusAndRemindAtBeforeOrderByRemindAtAsc(Long memberId, MemoryType type,
			MemoryStatus status, LocalDateTime before);

	List<Memory> findByTypeAndStatusAndRemindAtLessThanEqualAndAlertedAtIsNull(MemoryType type, MemoryStatus status,
			LocalDateTime now);

}
