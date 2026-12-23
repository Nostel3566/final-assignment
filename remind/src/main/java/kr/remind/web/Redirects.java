package kr.remind.web;

/** 버튼을 누른 화면으로 되돌아간다. 아무 주소나 받지 않도록 목록을 정해 둔다. */
final class Redirects {

	private Redirects() {
	}

	static String afterAction(String next, Long id) {
		if (next == null) {
			return "redirect:/memories/" + id;
		}
		return switch (next) {
			case "home" -> "redirect:/home";
			case "inbox" -> "redirect:/inbox";
			case "discovered" -> "redirect:/discovered";
			case "contacts" -> "redirect:/contacts";
			default -> "redirect:/memories/" + id;
		};
	}

}
