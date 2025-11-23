package string4.test;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import string4.Token;
import string4.Token.TokenKind;

class TokenTest {

	@Test
	void testIsOperator() {
		Token tok = new Token();
		assertEquals(true, tok.isOperator());
	}

	@Test
	void testIsJump() {
		Token tok = new Token(TokenKind.JUMP, "", 0, false);
		assertEquals(true, tok.isJump());
	}

	@Test
	void testIsNumeric() {
		Token tok = new Token(TokenKind.NUMBER, "", 1, false);
		assertEquals(true, tok.isNumeric());
	}

	@Test
	void testToGene() {
		Token tok = new Token();
		System.out.println("gene: " + tok.toGene(false));
//		assertEquals(true, tok.toGene(false));
	}

	@Test
	void testCompare() {
		fail("Not yet implemented");
	}

	@Test
	void testEqualsObject() {
		fail("Not yet implemented");
	}

	@Test
	void testToString() {
		fail("Not yet implemented");
	}

}
