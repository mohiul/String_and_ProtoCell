package gp;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import string4.Cell;
import string4.Cytoplasm;
import string4.Enzyme;
import string4.Molecule;
import string4.Ribosome;

public class TestTransformer extends Fitness {

	public TestTransformer(StringBuilder sb, Individual individual) {
		super(sb, individual);
	}

	@Override
	public void run() {
		int score = 0;

		String[] mol1Positive = {"c", "csc", "chonp", "csoopsp", "ccccconnn"};
		String[] mol2Positive = {"n", "noh", "nhcso", "nnhhocc", "nsnhnospn"};
		String[] mol3Positive = {"p", "psp", "psccs", "pppschn", "poppcoopn"};

		String[] mol1Negative = {"o", "sc", "honp", "soopsp", "onssphnphs"};
		String[] mol2Negative = {"h", "ooh", "hcso", "snhhocc", "osnhnospn"};
		String[] mol3Negative = {"s", "osp", "sccs", "hpschn", "soppcoopn"};

		
		for(int i = 0; i < mol1Positive.length; i++) {
			String mol1 = mol1Positive[i];
			String mol2 = mol2Positive[i];
			String mol3 = mol3Positive[i];
			List<Molecule> inputMols = new ArrayList<Molecule>();
			inputMols.add(new Molecule(mol1));
			inputMols.add(new Molecule(mol2));
			inputMols.add(new Molecule(mol3));
//			System.out.println("\\kw{" +mol1 + "} & \\kw{" + mol2 + "} & \\kw{" + mol3 + "} & \\multicolumn{3}{l|}{\\kw{" + mol1 + mol2 + mol3 + "}} \\\\ \\hline");
			score += getScore(inputMols, mol1 + mol2 + mol3, 1);
			
		}
		
		for(int i = 0; i < mol1Negative.length; i++) {
			String mol1 = mol1Negative[i];
			String mol2 = mol2Positive[i];
			String mol3 = mol3Positive[i];
			Cytoplasm cyt = new Cytoplasm();

			cyt.put(new Molecule(mol1), 1);
			cyt.put(new Molecule(mol2), 1);
			cyt.put(new Molecule(mol3), 1);
			
			Map<String, Integer> outputMols = new HashMap<String, Integer>(); 
			outputMols.put(mol1, 1);
			outputMols.put(mol2, 1);
			outputMols.put(mol3, 1);
//			System.out.println("\\kw{" + mol1 + "} & \\kw{" + mol2 + "} & \\kw{" + mol3 + "} & \\kw{" + mol1 + "} & \\kw{" + mol2 + "} & \\kw{" + mol3 + "} \\\\ \\hline");
			score += this.getScore(cyt, outputMols, false);
			
		}

		for(int i = 0; i < mol1Positive.length; i++) {
			String mol1 = mol1Positive[i];
			String mol2 = mol2Negative[i];
			String mol3 = mol3Positive[i];
			
			Cytoplasm cyt = new Cytoplasm();
			cyt.put(new Molecule(mol1), 1);
			cyt.put(new Molecule(mol2), 1);
			cyt.put(new Molecule(mol3), 1);
			
			Map<String, Integer> outputMols = new HashMap<String, Integer>(); 
			outputMols.put(mol1, 1);
			outputMols.put(mol2, 1);
			outputMols.put(mol3, 1);
//			System.out.println("\\kw{" + mol1 + "} & \\kw{" + mol2 + "} & \\kw{" + mol3 + "} & \\kw{" + mol1 + "} & \\kw{" + mol2 + "} & \\kw{" + mol3 + "} \\\\ \\hline");
			score += this.getScore(cyt, outputMols, false);
			
		}

		for(int i = 0; i < mol1Positive.length; i++) {
			String mol1 = mol1Positive[i];
			String mol2 = mol2Positive[i];
			String mol3 = mol3Negative[i];
			
			Cytoplasm cyt = new Cytoplasm();
			cyt.put(new Molecule(mol1), 1);
			cyt.put(new Molecule(mol2), 1);
			cyt.put(new Molecule(mol3), 1);
			
			Map<String, Integer> outputMols = new HashMap<String, Integer>(); 
			outputMols.put(mol1, 1);
			outputMols.put(mol2, 1);
			outputMols.put(mol3, 1);
			System.out.println("\\kw{" + mol1 + "} & \\kw{" + mol2 + "} & \\kw{" + mol3 + "} & \\kw{" + mol1 + "} & \\kw{" + mol2 + "} & \\kw{" + mol3 + "} \\\\ \\hline");
			score += this.getScore(cyt, outputMols, false);
			
		}
		
		for(int i = 0; i < mol1Negative.length; i++) {
			String mol1 = mol1Negative[i];
			String mol2 = mol2Negative[i];
			String mol3 = mol3Negative[i];
			
			Cytoplasm cyt = new Cytoplasm();
			cyt.put(new Molecule(mol1), 1);
			cyt.put(new Molecule(mol2), 1);
			cyt.put(new Molecule(mol3), 1);
			
			Map<String, Integer> outputMols = new HashMap<String, Integer>(); 
			outputMols.put(mol1, 1);
			outputMols.put(mol2, 1);
			outputMols.put(mol3, 1);
			System.out.println("\\kw{" + mol1 + "} & \\kw{" + mol2 + "} & \\kw{" + mol3 + "} & \\kw{" + mol1 + "} & \\kw{" + mol2 + "} & \\kw{" + mol3 + "} \\\\ \\hline");
			score += this.getScore(cyt, outputMols, false);
			
		}
		
		individual.fitness = score;
		individual.kozaFitness = individual.fitness;
		individual.kozaFitness = 1 / (1 + individual.kozaFitness);
	}

	@Override
	public int getScore(List<Molecule> inputMols,
			String output,
			int outputMolExpCount) {

		Cytoplasm cyt = new Cytoplasm();
		Cytoplasm ecm = new Cytoplasm();
		Cell c = new Cell(cyt, ecm);

		int totalMolLength = 0;
		for(Molecule ml : inputMols) {
			c.cyt.put(ml, 1);
	        totalMolLength += ml.chars.length();
		}

		c.maxCycles = 1;

		Ribosome rib = new Ribosome(individual.gene);
		rib.transcribe();
		individual.code = rib.showCode();

		c.enzymes.add(new Enzyme("transformer", rib.getCode(), c.cyt, c.ecm));
		c.run(sb);

		Map<String, Integer> allMols = c.cyt.getAllMolecules();
	    int score = totalMolLength + output.length();
	    int totalScore = 0;
	    boolean scoreEval = false;
	    for(String mols : allMols.keySet()) {
	    	int molCount = allMols.get(mols);
	        for(int i = 0; i < molCount; i++) {
	        	totalScore += levenshteinDistance(output, mols);
//	        	totalScore +=  (int) (100 - jaroWinklerDistance(output, mols)*100);
	        	scoreEval = true;
	        }
	    }
	    if(scoreEval) score = totalScore;
		return score;
	}
	
}
