package kr.remind.service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import kr.remind.domain.Contact;
import kr.remind.domain.ContactRepository;
import kr.remind.domain.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ContactService {

	private final ContactRepository contacts;
	private final MemberRepository members;
	private final Clock clock;

	public List<Contact> list(Long memberId) {
		LocalDate today = LocalDate.now(clock);
		return contacts.findByMemberIdOrderByLastContactDateAsc(memberId).stream()
			.sorted(Comparator.comparingLong((Contact c) -> c.daysSinceContact(today)).reversed())
			.toList();
	}

	public List<Contact> overdue(Long memberId) {
		LocalDate today = LocalDate.now(clock);
		return list(memberId).stream().filter(c -> c.isOverdue(today)).toList();
	}

	@Transactional
	public Contact create(Long memberId, String name, String relationship, LocalDate lastContactDate,
			int contactCycleDays) {
		Contact contact = new Contact(members.getReferenceById(memberId), name.trim(), relationship,
				lastContactDate, contactCycleDays);
		return contacts.save(contact);
	}

	@Transactional
	public void markContacted(Long memberId, Long id) {
		Contact contact = contacts.findByIdAndMemberId(id, memberId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "연락처를 찾을 수 없어요."));
		contact.markContacted(LocalDate.now(clock));
	}

}
