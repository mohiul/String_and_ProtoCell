package gp;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import string4.Cell;
import string4.Cytoplasm;
import string4.Enzyme;
import string4.Molecule;
import string4.Ribosome;
import util.Utils;

public class TestReplicator extends Fitness{

	public TestReplicator(StringBuilder sb, Individual individual) {
		super(sb, individual);
	}

	@Override
	public void run() {
		int score = 0;

		String molStr = "chnopschnopschnops";

		for(int s = 5; s < molStr.length(); s++) {
			String mol = Utils.subCharSequence(molStr, 0, s + 1);
			List<Molecule> inputMols = new ArrayList<Molecule>();
			inputMols.add(new Molecule(mol));
			score += getScore(inputMols, mol, 2);
		}

		String molStrNeg = "hnopshnops";

		for(int s = 0; s < molStrNeg.length(); s++) {
			String mol = Utils.subCharSequence(molStrNeg, s, molStrNeg.length() - s);
			List<Molecule> inputMols = new ArrayList<Molecule>();
			inputMols.add(new Molecule(mol));
			score += getScore(inputMols, mol, 1);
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

		Cell cell = new Cell(cyt, ecm);

		for (Molecule ml : inputMols){
			ecm.put(ml, 1);
			cyt.put(ml, 1);
		}

		cell.maxCycles = 1;

		Ribosome rib = new Ribosome(individual.gene);
		rib.transcribe();
		individual.code = rib.showCode();

		cell.enzymes.add(new Enzyme("replicator", rib.getCode(), cyt, ecm));
		
		cell.run(sb);

		String allMolStr = "";
		Map<String, Integer> allMols = cyt.getAllMolecules();
	    for (String mol : allMols.keySet()){
	    	int count = allMols.get(mol);
	         for(int i = 0; i < count; i++) {
	        	 allMolStr += mol;
	         }
	    }

	    String allOutputStr = "";
	    for(int i = 0; i < outputMolExpCount; i++) {
	    	allOutputStr += output;
	    }
		int score = levenshteinDistance(allOutputStr, allMolStr);
//		int score = (int) (100 - jaroWinklerDistance(allOutputStr, allMolStr)*100);

		return score;
	}
	
}
