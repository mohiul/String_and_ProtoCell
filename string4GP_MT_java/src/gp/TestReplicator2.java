package gp;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import string4.Cytoplasm;
import string4.Molecule;

public class TestReplicator2 extends Fitness{

	public TestReplicator2(StringBuilder sb, Individual individual) {
		super(sb, individual);
	}

	@Override
	public void run() {		
//		System.out.println("Evaluating individual: " + individual.id + " " + individual.gene);

		int score = 0;
		
		List<String> rnaList = new ArrayList<String>();
		List<String> beginRand = new ArrayList<String>();
		
		beginRand.add("AGCUAG"); rnaList.add("GUCAGCU");
//		beginRand.add("UGCAUA"); rnaList.add("GUCAGU"); //To Remove 
//		beginRand.add("CUGAUA"); rnaList.add("GUCAGA"); //To Remove 
		beginRand.add("GCAUCA"); rnaList.add("GUCAGG");
//		beginRand.add("CGAUCC"); rnaList.add("GUCAGGG"); //To Remove 
//		beginRand.add("UGACAG"); rnaList.add("GUCAGU"); //To Remove 
//		beginRand.add("UGACUA"); rnaList.add("GUCAGUU"); //To Remove 
//		beginRand.add("AGAGCU"); rnaList.add("GUCAGAGU"); //To Remove 
		beginRand.add("AGCUAG"); rnaList.add("GUCAGGUA");
//		beginRand.add("UGCAUA"); rnaList.add("GUCAGACGU"); //To Remove 
//		beginRand.add("CUGAUA"); rnaList.add("GUCAGAGCU"); //To Remove 
//		beginRand.add("GCAUCA"); rnaList.add("GUCAGAUCG");
//		beginRand.add("UGACAG"); rnaList.add("GUCAGAUCGAU");
//		beginRand.add("UGACUA"); rnaList.add("GUCAGAUCGAUGC"); //To Remove 
		beginRand.add("AGAGCU"); rnaList.add("GUCAGAUCGAUCG");
//		beginRand.add("AGCUAG"); rnaList.add("GUCAGAUCGAUCGAUCG");
//		beginRand.add("UGCAUA"); rnaList.add("GUCAGAUCGAUCGAUGC"); //To Remove 
//		beginRand.add("CUGAUA"); rnaList.add("GUCAGAUCGAUCGAUGCGCUA"); //To Remove 
		beginRand.add("UGCAGU"); rnaList.add("GUCAGAUCGAUCGAUGCCGCAU");

		
//		beginRand.add("UGCAGU"); rnaList.add("GUCAGAUCGAUCGAUGCCGCAUAGUGAUACAUCGAUCGUAGAUUUAUCGCGCG");

		
		int index = 0;
		for(String rna : rnaList) {
			Cytoplasm cyt = new Cytoplasm();
			Map<Character, Integer> charCount = new HashMap<Character, Integer>();
			String rnaMolStr = "";
			
			String completeRna = beginRand.get(index) + rna;
			
			for(int len = 0 ; len < completeRna.length(); len++) {
				char n = completeRna.charAt(len);
				if(charCount.containsKey(n)) {
					charCount.put(n, charCount.get(n) + 1 );
				} else {
					charCount.put(n,1);
				}
				rnaMolStr += neucleotideMap.get(n);
			}
			for(char n : charCount.keySet()) {
				cyt.put(new Molecule(neucleotideMap.get(n)), charCount.get(n));
			}
						
			cyt.put(new Molecule(rnaMolStr), 1);
			
			Map<String, Integer> outputMap = new HashMap<String, Integer>();
			outputMap.put(convertNucleotidesToMols(rna) + convertNucleotidesToMols(beginRand.get(index)), 2);

			score += getScore(cyt, outputMap, true);
			index++;
		}
		
		List<String> negativeTestCaseRNA = new ArrayList<String>();
		List<String> expectedRNA = new ArrayList<String>();
		
		negativeTestCaseRNA.add("UUUCAGCAUGAC"); //1.
		negativeTestCaseRNA.add("CGCAGUGUACGAG"); //2. To Remove Later
		negativeTestCaseRNA.add("CUAGAGGAGCGACGCCAU"); //3.  To Remove Later
		negativeTestCaseRNA.add("UCAUGGAUUUGACGUUAGGU"); //4.
//		negativeTestCaseRNA.add("ACGUGGAGGCAUAGAACGACAAUGUCCAGGA"); //5.
		
		index = 0;
		for(String rna : negativeTestCaseRNA) {
			Cytoplasm cyt = new Cytoplasm();
			Map<Character, Integer> charCount = new HashMap<Character, Integer>();
			Map<String, Integer> outputMap = new HashMap<String, Integer>();
			String rnaMolStr = "";
			for(int len = 0 ; len < rna.length(); len++) {
				char n = rna.charAt(len);
				if(charCount.containsKey(n)) {
					charCount.put(n, charCount.get(n) + 1 );
				} else {
					charCount.put(n,1);
				}
				rnaMolStr += neucleotideMap.get(n);
			}
			for(char n : charCount.keySet()) {
				cyt.put(new Molecule(neucleotideMap.get(n)), charCount.get(n));
				if(expectedRNA.size() == 0) {
					outputMap.put(neucleotideMap.get(n), charCount.get(n));
				}
			}
			cyt.put(new Molecule(rnaMolStr), 1);
			outputMap.put(rnaMolStr, 1);
			if(expectedRNA.size() > 0)
				outputMap.put( convertNucleotidesToMols(expectedRNA.get(index)), 1);
			score += getScore(cyt, outputMap, true);
			index++;
		}
						
		individual.fitness = score;
		individual.kozaFitness = individual.fitness;
		individual.kozaFitness = 1 / (1 + individual.kozaFitness);
		
//		System.out.println("Individual " + individual.id + " fitness: " + individual.fitness);

	}
	
}
