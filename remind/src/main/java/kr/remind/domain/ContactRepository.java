package kr.remind.domain;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContactRepository extends JpaRepository<Contact, Long> {

	List<Contact> findByMemberIdOrderByLastContactDateAsc(Long memberId);

	Optional<Contact> findByIdAndMemberId(Long id, Long memberId);

}
