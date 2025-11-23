package string4.test;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import string4.Match;

class MatchTest {

	@Test
	void testMatchString() {
		Match match = new Match();
		assertEquals(1, match.matchString("ababababab", "ababababab"));
		assertEquals(0, match.matchString("ababababab", "ababababa"));
	}

	@Test
	void testDoMatchPart() {
		fail("Not yet implemented");
	}

	@Test
	void testDoMatchWhole() {
		fail("Not yet implemented");
	}

	@Test
	void testMatchPart() {
		fail("Not yet implemented");
	}

	@Test
	void testMatchWhole() {
		fail("Not yet implemented");
	}

}
