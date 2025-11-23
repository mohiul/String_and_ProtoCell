import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import util.GPUtils;

public class GenerateJunk {

	static final String promoter = "AGCUAGCUGAGCAUACGA";
	static final String start = "GUCAUU";
	static final String stop = "ACGUAU";
	
	static List<String> promoters = new ArrayList<>(Arrays.asList("AGAUAGCGCAGCCUAUUC",
					"AUCUAGCAGCCCAUCACC",
					"AGAAGUUAGGGAAAACGC",
					"GCCGGCAGCUGAGAUAGC",
					"GAAGUUUGCAGUGUAUCA",
					"CUAGUCGGAGGUUCGCGC",
					"AGGUGCCGCCCAAAAGUG",
					"GGGCCUCAGCGGGCUAGU",
					"CAUCCCUAUUACCGACGA",
					"CUUUACUGCGACUUUUGC",
					"GAGGUCCGGCCUUUCGGA",
					"CAUCUAGGGAUGGGGACU",
					"AUGAAGCCGCGUGCCCAC",
					"UUGCGCCUACACCAAACU",
					"AAUAGACCGCGGUCGGGC",
					"AGGAAGCCACAAGGCUUC",
					"AUGAUCUAUCAAUCGUGU",
					"GCGAUUAAUCCGAGUGAG",
					"UCGGUCCGCCGCAGUGGU",
					"CUUCCGACCUGCUGAAAC",
					"CGUUUUGGACGUUGCGUG",
					"UCAACACGCGCUCCCAGC",
					"UAUUAGGACGUAGGUGCU",
					"UUUUGUCGCGGGUGCAGC",
					"GUGAAGGGGAAAGGAGUG",
					"CCGAAGUACGCCCGAUCC",
					"GUCAGCAAUAUUUGGCCA"));
	
	static final int MAX_JUNK_SIZE = promoter.length();
	
	static List<String> savedJunk = new ArrayList<>();
	
	public static void main(String[] args) {
		for(int i = 0; i < 22; i++) {
			int GENOME_SIZE = GPUtils.getRandomInt(5, MAX_JUNK_SIZE);
			String genome = "";
			for (int loc = 0; loc != GENOME_SIZE; ++loc) {
				int basenum = GPUtils.getRandomInt(0, 4);
				switch (basenum) {
				default:
				case 0:
					genome += "C";
					break;
				case 1:
					genome += "A";
					break;
				case 2:
					genome += "U";
					break;
				case 3:
					genome += "G";
					break;
				}
			}
			if(!genome.contains(start) && !genome.contains(stop) && !promoters.contains(genome)) {
				savedJunk.add(genome);
//				System.out.println("genome: " + genome + " distance: " + levenshteinDistance(promoter, genome));
			}
		}
		
		for(String junk : savedJunk) {
			System.out.println(junk);
		}
		System.out.println("Total: " + savedJunk.size());
	}
	
}
