package gp;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import string4.Cell;
import string4.Cytoplasm;
import string4.Enzyme;
import string4.Molecule;
import string4.Ribosome;
import util.GPUtils;

public abstract class Fitness implements Runnable{

	protected StringBuilder sb;
	protected Individual individual;
	
	protected Map<Character, String> neucleotideMap;
	protected Map<String, Character> molToNeucleotideMap;
		
	public Fitness(StringBuilder sb, Individual individual) {
		this.sb = sb;
		this.individual = individual;
		neucleotideMap = new HashMap<Character, String>();
		molToNeucleotideMap = new HashMap<String, Character>();
		
		neucleotideMap.put('A',"cchonn");
		neucleotideMap.put('C',"cchnn");
		neucleotideMap.put('G',"ccohnn");
		neucleotideMap.put('U',"cconn");
		
		molToNeucleotideMap.put("cchonn", 'A');
		molToNeucleotideMap.put("cchnn", 'C');
		molToNeucleotideMap.put("ccohnn", 'G');
		molToNeucleotideMap.put("cconn", 'U');

	}
	
    public abstract void run();

	public int getScore(List<Molecule> inputMols,
			String output,
			int outputMolExpCount) {

		Cytoplasm cyt = new Cytoplasm();
		Cytoplasm ecm = new Cytoplasm();

		Cell cell = new Cell(cyt, ecm);

		for (Molecule ml : inputMols){
			ecm.put(ml, 1);
		}

		cell.maxCycles = 1;

		Ribosome rib = new Ribosome(individual.gene);
		rib.transcribe();
		individual.code = rib.showCode();

		cell.enzymes.add(new Enzyme("test", rib.getCode(), cyt, ecm));
		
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

	public int getScore(Cytoplasm cyt, Map<String, Integer> outputMap, boolean convertMolsToBases) {
		Cytoplasm ecm = new Cytoplasm();
		return getScore(cyt, ecm, outputMap, convertMolsToBases);
	}
	
	public int getScore(Cytoplasm cyt, Cytoplasm ecm, Map<String, Integer> outputMap, boolean convertMolsToBases) {

		Cell cell = new Cell(cyt, ecm);

		cell.maxCycles = 1;

//		System.out.println("individual.gene: " + individual.gene);
		
		Ribosome rib = new Ribosome(individual.gene);
		rib.transcribe();
		individual.code = rib.showCode();
//		System.out.println("individual.code: \n" + individual.code);

		cell.enzymes.add(new Enzyme("translator", rib.getCode(), cyt, ecm));
		
		cell.run(sb);
		
		if(!cyt.isChanged() && Cache.getInstance().maxScore > 0) {
			return Cache.getInstance().maxScore;
		}
		
		Map<String, Integer> allMols = cyt.getAllMolecules();
		
		List<String> actual = new ArrayList<String>();
		List<String> expected = new ArrayList<String>();
		
		for(String mol : allMols.keySet()) {
			int count = allMols.get(mol);
			for(int i = 0; i < count; i++) {
				actual.add(mol);
			}
		}

		for(String mol : outputMap.keySet()) {
			int count = outputMap.get(mol);
			for(int i = 0; i < count; i++) {
				expected.add(mol);
			}
		}
		
		List<String> larger = null;
		List<String> smaller = null;
		
		if(actual.size() >= expected.size()) {
			larger = actual;
			smaller = expected;
		} else {
			larger = expected;
			smaller = actual;
		}
		
		List<List<Integer>> permutations = GPUtils.getPermutationsOf2Cache(larger.size());
		List<Integer> distances = new ArrayList<Integer>();
		for(List<Integer> onePermutation : permutations) {
			int distance = 0;
			int i = 0;
			for(; i < smaller.size(); i++) {
				String smallerMol = smaller.get(i);
				if(convertMolsToBases) smallerMol = convertMolsToNucleotides(smallerMol);
				String largerMol = larger.get(onePermutation.get(i));
				if(convertMolsToBases) largerMol = convertMolsToNucleotides(largerMol);
				distance += levenshteinDistanceCache(smallerMol, largerMol);
			}
			for(; i < onePermutation.size(); i++) {
				String largerMol = larger.get(onePermutation.get(i));
				if(convertMolsToBases) largerMol = convertMolsToNucleotides(largerMol);
				distance += largerMol.length();
			}
			distances.add(distance);
		}
		
		Collections.sort(distances);
		int score = distances.get(0);
				
		return score;

	}

	private int levenshteinDistanceCache(String lhs, String rhs) {
		int dist = 0;
		if(Cache.getInstance().distanceMap.containsKey(lhs + "-" + rhs)) {
			dist = Cache.getInstance().distanceMap.get(lhs + "-" + rhs);
		} else {
			dist = levenshteinDistance(lhs, rhs);
			Cache.getInstance().distanceMap.put(lhs + "-" + rhs, dist);
		}
		return dist;
	}

	public int levenshteinDistance (CharSequence lhs, CharSequence rhs) {                          
	    int len0 = lhs.length() + 1;                                                     
	    int len1 = rhs.length() + 1;                                                     
	                                                                                    
	    // the array of distances                                                       
	    int[] cost = new int[len0];                                                     
	    int[] newcost = new int[len0];                                                  
	                                                                                    
	    // initial cost of skipping prefix in String s0                                 
	    for (int i = 0; i < len0; i++) cost[i] = i;                                     
	                                                                                    
	    // dynamically computing the array of distances                                  
	                                                                                    
	    // transformation cost for each letter in s1                                    
	    for (int j = 1; j < len1; j++) {                                                
	        // initial cost of skipping prefix in String s1                             
	        newcost[0] = j;                                                             
	                                                                                    
	        // transformation cost for each letter in s0                                
	        for(int i = 1; i < len0; i++) {                                             
	            // matching current letters in both strings                             
	            int match = (lhs.charAt(i - 1) == rhs.charAt(j - 1)) ? 0 : 1;             
	                                                                                    
	            // computing cost for each transformation                               
	            int cost_replace = cost[i - 1] + match;                                 
	            int cost_insert  = cost[i] + 1;                                         
	            int cost_delete  = newcost[i - 1] + 1;                                  
	                                                                                    
	            // keep minimum cost                                                    
	            newcost[i] = Math.min(Math.min(cost_insert, cost_delete), cost_replace);
	        }                                                                           
	                                                                                    
	        // swap cost/newcost arrays                                                 
	        int[] swap = cost; cost = newcost; newcost = swap;                          
	    }                                                                               
	                                                                                    
	    // the distance is the cost for transforming all letters in both strings        
	    return cost[len0 - 1];                                                          
	}
	
	protected String convertNucleotidesToMols(String nucleotideSeq) {
		String molsToReturn = "";
		for(int len = 0 ; len < nucleotideSeq.length(); len++) {
			molsToReturn += neucleotideMap.get(nucleotideSeq.charAt(len));
		}
		return molsToReturn;
	}
	
	protected String convertMolsToNucleotides(String molSeq) {
		String basesToReturn = "";
		
		while(molSeq.length() > 0) {
			String selectedMol = "";
			for(String mol : molToNeucleotideMap.keySet()) {
				if(molSeq.startsWith(mol)) {
					selectedMol = mol;
					break;
				}
			}
			basesToReturn += molToNeucleotideMap.get(selectedMol);
			molSeq = molSeq.substring(selectedMol.length());
		}
		return basesToReturn;
	}
	
    public Double jaroWinklerDistance(final CharSequence left, final CharSequence right) {
        final double defaultScalingFactor = 0.1;
        final double percentageRoundValue = 100.0;

        if (left == null || right == null) {
            throw new IllegalArgumentException("Strings must not be null");
        }

        int[] mtp = matches(left, right);
        double m = mtp[0];
        if (m == 0) {
            return 0D;
        }
        double j = ((m / left.length() + m / right.length() + (m - mtp[1]) / m)) / 3;
        double jw = j < 0.7D ? j : j + Math.min(defaultScalingFactor, 1D / mtp[3]) * mtp[2] * (1D - j);
        return Math.round(jw * percentageRoundValue) / percentageRoundValue;
    }

    /**
     * This method returns the Jaro-Winkler string matches, transpositions, prefix, max array.
     *
     * @param first the first string to be matched
     * @param second the second string to be machted
     * @return mtp array containing: matches, transpositions, prefix, and max length
     */
    private int[] matches(final CharSequence first, final CharSequence second) {
        CharSequence max, min;
        if (first.length() > second.length()) {
            max = first;
            min = second;
        } else {
            max = second;
            min = first;
        }
        int range = Math.max(max.length() / 2 - 1, 0);
        int[] matchIndexes = new int[min.length()];
        Arrays.fill(matchIndexes, -1);
        boolean[] matchFlags = new boolean[max.length()];
        int matches = 0;
        for (int mi = 0; mi < min.length(); mi++) {
            char c1 = min.charAt(mi);
            for (int xi = Math.max(mi - range, 0), xn = Math.min(mi + range + 1, max.length()); xi < xn; xi++) {
                if (!matchFlags[xi] && c1 == max.charAt(xi)) {
                    matchIndexes[mi] = xi;
                    matchFlags[xi] = true;
                    matches++;
                    break;
                }
            }
        }
        char[] ms1 = new char[matches];
        char[] ms2 = new char[matches];
        for (int i = 0, si = 0; i < min.length(); i++) {
            if (matchIndexes[i] != -1) {
                ms1[si] = min.charAt(i);
                si++;
            }
        }
        for (int i = 0, si = 0; i < max.length(); i++) {
            if (matchFlags[i]) {
                ms2[si] = max.charAt(i);
                si++;
            }
        }
        int transpositions = 0;
        for (int mi = 0; mi < ms1.length; mi++) {
            if (ms1[mi] != ms2[mi]) {
                transpositions++;
            }
        }
        int prefix = 0;
        for (int mi = 0; mi < min.length(); mi++) {
            if (first.charAt(mi) == second.charAt(mi)) {
                prefix++;
            } else {
                break;
            }
        }
        return new int[] { matches, transpositions / 2, prefix, max.length() };
    }
	
}
