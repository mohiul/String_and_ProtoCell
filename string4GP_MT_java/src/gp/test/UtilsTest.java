package gp.test;

import org.junit.jupiter.api.Test;

import util.GPUtils;

class UtilsTest {

	@Test
	void testGetRandomInt() {
		for(int i = 0; i < 500 ; i++) {
			System.out.print(GPUtils.getRandomInt(0, 2) + " ");
		}
	}

}
