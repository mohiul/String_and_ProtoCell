package string4.test;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;

import org.junit.jupiter.api.Test;

import string4.Operation;
import string4.Token;

class OperationTest {

	@Test
	void testGetKind() {
		Token tok = new Token();
		Operation oper = new Operation(tok, new ArrayList<Token>());
		System.out.println(oper.getKind());
	}

	@Test
	void testGetValue() {
		fail("Not yet implemented");
	}

	@Test
	void testGetArgs() {
		fail("Not yet implemented");
	}

	@Test
	void testSetTarget() {
		fail("Not yet implemented");
	}

	@Test
	void testGetTarget() {
		fail("Not yet implemented");
	}

	@Test
	void testToGene() {
		fail("Not yet implemented");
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
