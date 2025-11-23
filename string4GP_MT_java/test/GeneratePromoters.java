import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import util.GPUtils;
import util.Utils;

public class GeneratePromoters {

	static final String promoter = "AGCUAGCUGAGCAUACGA";
	static final String start = "GUCAUU";
	static final String stop = "ACGUAU";
	
	static final int GENOME_SIZE = promoter.length();
	
	static Map<String, Integer> savedPromoter;
	
	public static void main(String[] args) {
		List<Integer> generateValue = new LinkedList<>();
		savedPromoter = new  HashMap<>();
		for(int i = 0; i <= 50; i++)
			generateValue.add(i);
		
		for(int i = 0; i < 100; i++) {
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
			if(!genome.contains(start) && !genome.contains(stop)) {
				Integer distance = Utils.levenshteinDistance(promoter, genome);
				if(distance > 0 && generateValue.contains(distance)) {
					savedPromoter.put(genome, distance);
//					generateValue.remove(distance);
//					System.out.println("genome: " + genome + " distance: " + distance);
				}
			}
		}
		
		for(String promoter : savedPromoter.keySet()) {
			System.out.println("promoter: " + promoter + ": " + savedPromoter.get(promoter));
		}
		System.out.println("Total: " + savedPromoter.size());
	}
	
}
