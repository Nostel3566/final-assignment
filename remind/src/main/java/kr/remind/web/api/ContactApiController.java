package kr.remind.web.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;
import kr.remind.domain.Contact;
import kr.remind.security.AppUserDetails;
import kr.remind.service.ContactService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/contacts")
public class ContactApiController {

	public record ContactRequest(
			@NotBlank @Size(max = 40) String name,
			@Size(max = 40) String relationship,
			@NotNull LocalDate lastContactDate,
			@Min(1) @Max(365) int contactCycleDays) {
	}

	public record ContactResponse(Long id, String name, String relationship, LocalDate lastContactDate,
			int contactCycleDays, long daysSinceContact, boolean overdue) {

		static ContactResponse from(Contact c, LocalDate today) {
			return new ContactResponse(c.getId(), c.getName(), c.getRelationship(), c.getLastContactDate(),
					c.getContactCycleDays(), c.daysSinceContact(today), c.isOverdue(today));
		}
	}

	private final ContactService contactService;

	@GetMapping
	public List<ContactResponse> list(@AuthenticationPrincipal AppUserDetails user) {
		LocalDate today = LocalDate.now();
		return contactService.list(user.getMemberId()).stream().map(c -> ContactResponse.from(c, today)).toList();
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public ContactResponse create(@AuthenticationPrincipal AppUserDetails user,
			@Valid @RequestBody ContactRequest request) {
		Contact contact = contactService.create(user.getMemberId(), request.name(), request.relationship(),
				request.lastContactDate(), request.contactCycleDays());
		return ContactResponse.from(contact, LocalDate.now());
	}

	@PatchMapping("/{id}/contacted")
	public void contacted(@AuthenticationPrincipal AppUserDetails user, @PathVariable Long id) {
		contactService.markContacted(user.getMemberId(), id);
	}

}
