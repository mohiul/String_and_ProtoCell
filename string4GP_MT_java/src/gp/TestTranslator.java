package gp;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import string4.Cytoplasm;
import string4.Molecule;

public class TestTranslator extends Fitness{

	public TestTranslator(StringBuilder sb, Individual individual) {
		super(sb, individual);
	}

	@Override
	public void run() {		
		
		int totalScore = 0;
		
		String startCodon = "GUCAU";
		String endCodon = "ACGUA";
		
		List<String> rnaList = new ArrayList<String>();
		List<String> beginRand = new ArrayList<String>();
		List<String> endRand = new ArrayList<String>();
		
		beginRand.add("AGCUAG"); rnaList.add("AUG"); endRand.add("GCUAAGC");
//		beginRand.add("UGCAUA"); rnaList.add("AGUU"); endRand.add("AGCUAG");
//		beginRand.add("CUGAUA"); rnaList.add("GCUA"); endRand.add("UGCAUA"); //To Remove 
//		beginRand.add("GCAUCA"); rnaList.add("CGUG"); endRand.add("CUGAUA");  //To Remove 
		beginRand.add("CGAUCC"); rnaList.add("CUAGG"); endRand.add("GCAUCA");
//		beginRand.add("UGACAG"); rnaList.add("AGCU"); endRand.add("CGAUCC");  //To Remove 
//		beginRand.add("UGACUA"); rnaList.add("CUAUU"); endRand.add("UGACAG"); //To Remove 
		beginRand.add("AGAGCU"); rnaList.add("UGCAGU"); endRand.add("UGACUA"); 
//		beginRand.add("AGCUAG"); rnaList.add("AGCUA"); endRand.add("GCUAAGC"); //To Remove 
//		beginRand.add("UGCAUA"); rnaList.add("CAGAGCU"); endRand.add("GCUAAGC"); //To Remove 
//		beginRand.add("CUGAUA"); rnaList.add("UAGAGCU"); endRand.add("UGCAUA"); //To Remove 
//		beginRand.add("GCAUCA"); rnaList.add("CAUAUCG"); endRand.add("CUGAUA");
		beginRand.add("UGACAG"); rnaList.add("CAGAUCGAU"); endRand.add("GCAUCA");
//		beginRand.add("UGACUA"); rnaList.add("UGAAUCGAUGC"); endRand.add("UGACAG"); //To Remove 
		beginRand.add("AGAGCU"); rnaList.add("CGAAUCGAUCG"); endRand.add("UGACUA");
//		beginRand.add("AGCUAG"); rnaList.add("UUAAUCGAUCGAUCG"); endRand.add("AGAGCU"); //To Remove 
//		beginRand.add("UGCAUA"); rnaList.add("GGAAUCGAUCGAUGC"); endRand.add("AGCUAG");
//		beginRand.add("CUGAUA"); rnaList.add("UCAAUCGAUCGAUGCGCUA"); endRand.add("CUGAUA"); //To Remove 
		beginRand.add("UGCAGU"); rnaList.add("UACAUCGAUCGAUGCCGCAU"); endRand.add("AUGCUA");
		
//		beginRand.add("UGCAGU"); rnaList.add("UACAUCGAUCGAUGCCGCAUCUGCUCGUGCUAGCUGCGUCGGGCUCGCU"); endRand.add("AUGCUA");
//		beginRand.add("UGCAGU"); rnaList.add("UACAUCGAUCGAUGCCGCAUCUACUCAUCCUACUACUUCCAUCUCACU"); endRand.add("AUGCUA");
		
		
		String startCodonMols = convertNucleotidesToMols(startCodon);
		String endCodonMols = convertNucleotidesToMols(endCodon);
				
		int index = 0;
		for(String rna : rnaList) {
			Cytoplasm cyt = new Cytoplasm();
			Map<Character, Integer> charCount = new HashMap<Character, Integer>();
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
			}
			String inputMolStr = convertNucleotidesToMols(beginRand.get(index)) 
					+ startCodonMols 
					+ rnaMolStr 
					+ endCodonMols
					+ convertNucleotidesToMols(endRand.get(index));
			cyt.put(new Molecule(inputMolStr), 1);
			Map<String, Integer> outputMap = new HashMap<String, Integer>();
			outputMap.put(inputMolStr, 1);
			outputMap.put(rnaMolStr, 1);
			totalScore += getScore(cyt, outputMap, true);
			index++;
		}
		
		List<String> negativeTestCaseRNA = new ArrayList<String>();
		List<String> expectedRNA = new ArrayList<String>();
		
		negativeTestCaseRNA.add("AGAGCUGUCAUUAGCGGUCCCCCUA"); //1.
//		negativeTestCaseRNA.add("AGAGCUUCAUUAGCGGUCCCCCUA"); //2.
//		negativeTestCaseRNA.add("AGAGCUCAUUAGCGGUCCCCCUA"); //3.
		negativeTestCaseRNA.add("UCACACUUGAUUUCCUGCAA"); //4.
//		negativeTestCaseRNA.add("GGACGCGCGGAAUUUUUUGUAGACAGUGUUG"); //5.
		negativeTestCaseRNA.add("GAUCCCGUGAUCAGCUACGUAUGACUA"); //6.
		negativeTestCaseRNA.add("GAUCCCGUGAUCAGCUCGUAUGACUA"); //7.
//		negativeTestCaseRNA.add("GAUCCCGUGAUCAGCUGUAUGACUA"); //8.
		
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
			totalScore += getScore(cyt, outputMap, true);
			index++;
		}
		
		individual.fitness = totalScore;
		individual.kozaFitness = individual.fitness;
		individual.kozaFitness = 1 / (1 + individual.kozaFitness);
		
	}
		
}
