package gp;

import java.util.ArrayList;
import java.util.List;

import string4.Molecule;
import util.Utils;

public class TestTransporter extends Fitness {

	public TestTransporter(StringBuilder sb, Individual individual) {
		super(sb, individual);
	}

	@Override
	public void run() {
		int score = 0;

		String molStr = "chnopschnopsc";

		for( int s = 5; s < molStr.length(); s++) {
			String mol = Utils.subCharSequence( molStr, 0, s + 1);
			List<Molecule> inputMols = new ArrayList<Molecule>();
			inputMols.add(new Molecule(mol));
			score += getScore(inputMols, mol, 1);
		}

		String molStrNeg = "hnopshnops";

		for( int s = 0; s < molStrNeg.length(); s++) {
			String mol = Utils.subCharSequence(molStrNeg, s, molStrNeg.length() - s);
			List<Molecule> inputMols = new ArrayList<Molecule>();
			inputMols.add(new Molecule(mol));
			score += getScore(inputMols, "", 0);
		}
		
		String[] mols = {"chnopno", "chnonson", "chnsopshs", "chpnshossp", "copschonhcs"};

		for(String mol : mols) {
			List<Molecule> inputMols = new ArrayList<Molecule>();
			inputMols.add(new Molecule(mol));
			score += getScore(inputMols, "", 0);			
		}
		
		individual.fitness = score;
		individual.kozaFitness = individual.fitness;
		individual.kozaFitness = 1 / (1 + individual.kozaFitness);
	}

}
