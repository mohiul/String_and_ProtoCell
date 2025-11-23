package measure.test;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.Test;

import measure.Comparison;
import string4.Operation;
import string4.Ribosome;

class ComparisonTest {

	@Test
	void testCompareListOfOperationListOfOperation() {
		Comparison comparison = new Comparison();
		
		String genome1 = "ACUAACGCAUCUGUACGACUAUCGACGUUCAUCGAAGACAUAUGCGUGUAUGGGUGGAUGCGCGCUAACGACCGCUAUUGCAUCAAGGGCAACAAUUGCC";
		Ribosome rib1 = new Ribosome(genome1);
		rib1.transcribe();
		List<Operation> idealcode = rib1.getCode();
		System.out.println("genome1: " + genome1 + "\n" + rib1.showCode());

		String genome2 = "GAUAUCUGCUAAGUAUAGCCGCGUUAGUGCAAUCUUCCAACUUGUAUCGAGCAAAAAUCGAAGGCUCUAGUAAACGGCGGUACAAAGGGCCUGUGCAUGG";
		Ribosome rib2 = new Ribosome(genome2);
		rib2.transcribe();
		List<Operation> startcode = rib2.getCode();
		System.out.println("genome2: " + genome2 + "\n" + rib2.showCode());

		double startDiff = comparison.compare(startcode, idealcode);
		System.out.println("startDiff: " + startDiff);
		
	}

}
