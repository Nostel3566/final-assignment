package kr.remind.domain;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RecoveryLogRepository extends JpaRepository<RecoveryLog, Long> {

	List<RecoveryLog> findByMemoryIdOrderByRecoveredAtDesc(Long memoryId);

}
