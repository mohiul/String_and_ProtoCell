package gp.test;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

import org.junit.jupiter.api.Test;

import gp.Fitness;
import gp.Individual;
import gp.IndividualFactory;
import gp.TestTransformer;
import string4.Enzyme;

class TestTransformerTest {

	@Test
	void testEvaluate() throws FileNotFoundException {
        Scanner codeScanner = new Scanner(new File("progs\\transformer.str"));
        String code = codeScanner
        		.useDelimiter("")
        		.tokens()
        		.reduce("", String::concat);
        codeScanner.close();
        Enzyme enz = new Enzyme("transformer", code, null, null);
        enz.encode();
		
		Individual indv = IndividualFactory.getInstance().getNewIndividual();
		
		indv.gene = enz.getGenome();
		System.out.println("indv.gene: " + indv.gene);
		StringBuilder sb = new StringBuilder();
		Fitness evaluator = new TestTransformer(sb, indv);
		evaluator.run();
		System.out.println(sb.toString());
		System.out.println( "indv.fitness: " + indv.fitness);
		System.out.println( "indv.kozaFitness: " + indv.kozaFitness);
		assertEquals(0, indv.fitness);
		assertEquals(1, indv.kozaFitness);

	}

}
