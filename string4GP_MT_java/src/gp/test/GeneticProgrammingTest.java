package gp.test;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import java.io.IOException;
import org.junit.jupiter.api.Test;
import gp.Mutation;

class GeneticProgrammingTest {

	@Test
	void testMutateGene() throws IOException {
		
		String prop = "input.properties";
		StringBuilder sb = new StringBuilder();
		sb.append("Executing properties: " + prop + "\n");
		
		Mutation mutation = new Mutation();
		String gene = "AAAUCUGAAAUCGGCUUCGACUGGCCAGCCCUGCACCGGGUACGAAUAAGUCU";
		String mutatedGene = mutation.pointMutation(gene);
		System.out.println(gene);
		System.out.println(mutatedGene);
		assertNotEquals(mutatedGene, gene);
	}
	
	@Test
	void testMutateInsertion() throws IOException {
		
		String prop = "input.properties";
		StringBuilder sb = new StringBuilder();
		sb.append("Executing properties: " + prop + "\n");
		
		Mutation mutation = new Mutation();
		String gene = "AAAUCUGAAAUCGGCUUCGACUGGCCAGCCCUGCACCGGGUACGAAUAAGUCU";
		String mutatedGene = mutation.insertion(gene);
		System.out.println(gene);
		System.out.println(mutatedGene);
		assertNotEquals(mutatedGene, gene);
	}

	@Test
	void testMutateDeletion() throws IOException {
		
		String prop = "input.properties";
		StringBuilder sb = new StringBuilder();
		sb.append("Executing properties: " + prop + "\n");
		
		Mutation mutation = new Mutation();
		String gene = "AAAUCUGAAAUCGGCUUCGACUGGCCAGCCCUGCACCGGGUACGAAUAAGUCU";
		String mutatedGene = mutation.deletion(gene);
		System.out.println(gene);
		System.out.println(mutatedGene);
		assertNotEquals(mutatedGene, gene);
	}

}
