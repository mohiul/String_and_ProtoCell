package string4.test;

import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.List;
import java.util.Scanner;

import org.junit.jupiter.api.Test;

import string4.Enzyme;
import string4.Operation;
import string4.Ribosome;

class RibosomeTest {

	@Test
	void testMutDist() {
		fail("Not yet implemented");
	}

	@Test
	void testNumVal() {
		fail("Not yet implemented");
	}

	@Test
	void testMatchOpType() {
		fail("Not yet implemented");
	}

	@Test
	void testMatchArg() {
		fail("Not yet implemented");
	}

	@Test
	void testTranscribe() {
//		Ribosome rib = new Ribosome("CCGAAGCUUGCCGAAAGUGGUUAGUAAGCAUGGAGUGCUACCCAGCUGGAAAAAAGCCAGUACCAGGUAAAAACCAUGUGGGUGCCCUCGAGCAGUCGAC");
		Ribosome rib = new Ribosome("AAGUUUGGUAGGGUAAGUUUUGCUUCAUCGUGGUAAACAAUCGCAGCAAACCUCAGAUCAUGACUAUCCUUAAGAGCUAGUCUUAGUCAUUUUGUAAAGC");
		rib.transcribe();
		System.out.println(rib.showCode() + "\n");
		fail("Not yet implemented");
	}
	
	@Test
	void testAll() throws FileNotFoundException {
		File folder = new File("strProgs/");
	    for (File file : folder.listFiles()) {
            Scanner codeScanner = new Scanner(file);
            String code = codeScanner
            		.useDelimiter("")
            		.tokens()
            		.reduce("", String::concat);
            codeScanner.close();
            Enzyme enz = new Enzyme("test", code, null, null);
            enz.encode();
            String gene = enz.getGenome();
            Ribosome rib = new Ribosome(gene);
            rib.transcribe();
            
            List<Operation> expected = enz.getCode();
            List<Operation> actual = rib.getCode();
            assertEquals(expected.size(), actual.size());
//            System.out.println("expected.size(): " + expected.size() + " actual.size():" + actual.size());
            
            boolean equal = false;
            for(int i = 0; i < expected.size(); i++) {
            	equal = expected.get(i).equals(actual.get(i));
            	if(!equal) {
            		System.out.println("file Name: " + file.getName() + " did not pass ");
            		System.out.println("instruction: " + expected.get(i) + " instruction: " + actual.get(i) );
            		System.out.println( " boolean: " + expected.get(i).equals(actual.get(i)));
            		System.out.println("code: " + enz.showCode());
            		System.out.println("rib.showCode(): " + rib.showCode());            		
            		break;
            	}
            }
        	if(equal) {
        		System.out.println("file Name: " + file.getName() + " passed");
        	}
	    }
	}

}
