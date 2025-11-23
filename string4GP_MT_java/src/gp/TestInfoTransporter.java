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

public class TestInfoTransporter extends Fitness {

	protected String[] mol1Positive = {"c", "csc", "chonp", "csoopsp", "ccccconnn"};
	protected String[] mol2Positive = {"n", "noh", "nhcso", "nnhhocc", "nsnhnospn"};

	protected String[] mol1Negative = {"o", "sc", "honp", "poopsp", "onssphnphs"};
	protected String[] mol2Negative = {"h", "ooh", "hcso", "pnhhocc", "osnhnospn"};

	protected Cytoplasm ecm;

	public TestInfoTransporter(StringBuilder sb, Individual individual) {
		super(sb, individual);
	}

	@Override
	public void run() {
		int score = 0;

		ecm = new Cytoplasm();
		ecm.put(new Molecule("pchnops"), 1);
//		System.out.print("\t pchnops" + " & ");
		score += positiveTestCases(score);

		ecm = new Cytoplasm();
//		System.out.print("\t `'" + " & ");
		score += positiveTestCasesNegtiveOutput(score);
		
		ecm = new Cytoplasm();
		ecm.put(new Molecule("hpcnops"), 1);
//		System.out.print("\t hpcnops" + " & ");
		score += positiveTestCasesNegtiveOutput(score);
		
		ecm = new Cytoplasm();
		ecm.put(new Molecule("nhpcops"), 1);
//		System.out.print("\t nhpcops" + " & ");
		score += positiveTestCasesNegtiveOutput(score);
		
		ecm = new Cytoplasm();
		ecm.put(new Molecule("onhpcps"), 1);
//		System.out.print("\t onhpcps" + " & ");
		score += positiveTestCasesNegtiveOutput(score);


		ecm = new Cytoplasm();
		ecm.put(new Molecule("sonhpcp"), 1);
//		System.out.print("\t sonhpcp" + " & ");
		score += positiveTestCasesNegtiveOutput(score);
		
		ecm = new Cytoplasm();
		ecm.put(new Molecule("pchnops"), 1);
//		System.out.print("\t pchnops" + " & ");
		
		for(int i = 0; i < mol1Negative.length; i++) {
			String mol1 = mol1Negative[i];
			String mol2 = mol2Positive[i];
			Cytoplasm cyt = new Cytoplasm();

			cyt.put(new Molecule(mol1), 1);
			cyt.put(new Molecule(mol2), 1);
			
			Map<String, Integer> outputMols = new HashMap<String, Integer>(); 
			outputMols.put(mol1, 1);
			outputMols.put(mol2, 1);
//			System.out.println(mol1 + " & " + mol2 + " & " + mol1 + " & " + mol2 + " \\\\ \\hline");

			score += this.getScore(cyt, ecm, outputMols, false);
			
		}

		for(int i = 0; i < mol1Positive.length; i++) {
			String mol1 = mol1Positive[i];
			String mol2 = mol2Negative[i];
			
			Cytoplasm cyt = new Cytoplasm();
			cyt.put(new Molecule(mol1), 1);
			cyt.put(new Molecule(mol2), 1);
			
			Map<String, Integer> outputMols = new HashMap<String, Integer>(); 
			outputMols.put(mol1, 1);
			outputMols.put(mol2, 1);
//			System.out.println(mol1 + " & " + mol2 + " & " + mol1 + " & " + mol2 + " \\\\ \\hline");

			score += this.getScore(cyt, ecm, outputMols, false);
			
		}
		
		for(int i = 0; i < mol1Negative.length; i++) {
			String mol1 = mol1Negative[i];
			String mol2 = mol2Negative[i];
			
			Cytoplasm cyt = new Cytoplasm();
			cyt.put(new Molecule(mol1), 1);
			cyt.put(new Molecule(mol2), 1);
			
			Map<String, Integer> outputMols = new HashMap<String, Integer>(); 
			outputMols.put(mol1, 1);
			outputMols.put(mol2, 1);
//			System.out.println(mol1 + " & " + mol2 + " & " + mol1 + " & " + mol2 + " \\\\ \\hline");

			score += this.getScore(cyt, ecm, outputMols, false);
			
		}
		
		individual.fitness = score;
		individual.kozaFitness = individual.fitness;
		individual.kozaFitness = 1 / (1 + individual.kozaFitness);
	}

	private int positiveTestCases(int score) {
		for(int i = 0; i < mol1Positive.length; i++) {
			String mol1 = mol1Positive[i];
			String mol2 = mol2Positive[i];
			List<Molecule> inputMols = new ArrayList<Molecule>();
			inputMols.add(new Molecule(mol1));
			inputMols.add(new Molecule(mol2));
//			System.out.println(mol1 + " & " + mol2 + " & \\multicolumn{2}{l}{" + mol1 + mol2 + "} \\\\ \\hline");
			score += getScore(inputMols, mol1 + mol2, 1);
			
		}
		return score;
	}
	
	private int positiveTestCasesNegtiveOutput(int score) {
		for(int i = 0; i < mol1Positive.length; i++) {
			String mol1 = mol1Positive[i];
			String mol2 = mol2Positive[i];
			
			Cytoplasm cyt = new Cytoplasm();
			cyt.put(new Molecule(mol1), 1);
			cyt.put(new Molecule(mol2), 1);
			
			Map<String, Integer> outputMols = new HashMap<String, Integer>(); 
			outputMols.put(mol1, 1);
			outputMols.put(mol2, 1);
//			System.out.println(mol1 + " & " + mol2 + " & " + mol1 + " & " + mol2 + " \\\\ \\hline");
			score += this.getScore(cyt, ecm, outputMols, false);

		}
		return score;
	}

	@Override
	public int getScore(List<Molecule> inputMols,
			String output,
			int outputMolExpCount) {

		Cytoplasm cyt = new Cytoplasm();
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

		c.enzymes.add(new Enzyme("infoTransporter", rib.getCode(), c.cyt, c.ecm));
		c.run(sb);

		Map<String, Integer> allMols = c.cyt.getAllMolecules();
	    int score = totalMolLength + output.length();
	    int totalScore = 0;
	    boolean scoreEval = false;
	    for(String mols : allMols.keySet()) {
	    	int molCount = allMols.get(mols);
	        for(int i = 0; i < molCount; i++) {
	        	totalScore += levenshteinDistance(output, mols);

	        	scoreEval = true;
	        }
	    }
	    if(scoreEval) score = totalScore;
		return score;
	}
	
}
