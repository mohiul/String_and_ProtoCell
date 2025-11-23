package measure;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import gp.Mutation;
import string4.Ribosome;

public class Evolvability {
	
	protected Mutation mutation;
//	protected Comparison comparison;
	
	public static void main(String[] args) throws IOException{
		Evolvability evo = new Evolvability();
		evo.calculateEvolvability();
	}
	
	public Evolvability() throws IOException {
		mutation = new Mutation();
//		comparison = new Comparison();
	}
	
	// Programs with random genomes
	void calculateEvolvability() throws IOException
	{
	    final int LEN = 100;
	    final int SAMPLE_SIZE = 50;
	    final int STEP_SIZE = 20;
	    final int WALK_SIZE = 50;
	    final int STABILIZATION_SIZE = 1000;
	    final double VARIANCE_LIMIT = 0.01;

	    double totalEvolAllSamples = 0;
	    List<Double> totalEvolSamples = new ArrayList<Double>();
	    
	    for (int n = 0; n < SAMPLE_SIZE; ++n)
	    {
	        String genome1 = getRandomGenome(LEN);
			Ribosome rib1 = new Ribosome(genome1);
			rib1.transcribe();
			String idealcode = rib1.showCode();
			System.out.println("genome1: " + genome1 + "\n" + idealcode);

	        String genome2 = getRandomGenome(LEN);
			Ribosome rib2 = new Ribosome(genome2);
			rib2.transcribe();
			String startcode = rib2.showCode();
			System.out.println("genome2: " + genome2 + "\n" + startcode);

			double startDiff = levenshteinDistance(startcode, idealcode);
//			System.out.println("startDiff: " + startDiff);
			
			int walks = 0;
			double totalEvolvability = 0;
	        while (walks < WALK_SIZE)
	        {
				int steps = 0;
				double diff = 0;
				double prev = 0;
				boolean first = true;
				String prevGenome = genome2;
				LimitedSizeQueue<Double> queue = new LimitedSizeQueue<Double>(STABILIZATION_SIZE);
				while (steps < STEP_SIZE)
				{
					genome2 = mutation.pointMutation(genome2);
					Ribosome rib3 = new Ribosome(genome2);
					rib3.transcribe();
					String code = rib3.showCode();
					diff = levenshteinDistance(code, idealcode);

					if (first || diff < prev)
		            {
		                prev = diff;
		            	prevGenome = genome2;
		                ++steps;
		            } else {
		            	genome2 = prevGenome;
		            }
					
					boolean stabilization = false;
					queue.add(prev);
					if(queue.size() == STABILIZATION_SIZE ) {
//						System.out.println("queue: " + queue);
						double sum = 0;
						for(double value : queue) {
							sum += value;
						}
						double mean = sum/STABILIZATION_SIZE;
						
						double sumSquare = 0;
						for(double value : queue) {
							sumSquare += Math.pow(value - mean, 2);
						}
						double variance = sumSquare/(STABILIZATION_SIZE - 1);
						if(variance < VARIANCE_LIMIT) {
							stabilization = true;
//							System.out.println("variance: " + variance);
						}
					}
		            
					if(diff == 0 || stabilization) {
//		            	System.out.println( "n: " + n + " walks " + walks + " steps " + steps + " genome: " + genome2 + " diff: " + diff + " ");
		            	break;
		            }

		            first = false;
				}
				double q = diff/startDiff;
				double E = (1 - q)/(1 + steps);
				totalEvolvability += E;
				walks++;
	        }
	        double avgEvolvability = totalEvolvability/WALK_SIZE;
	        System.out.println( "Average Evolvability: " + avgEvolvability);
	        totalEvolAllSamples += avgEvolvability;
	        totalEvolSamples.add(avgEvolvability);
	    }
	    double avgTotalEvolvability = totalEvolAllSamples/SAMPLE_SIZE;
	    
	    double sum = 0;
	    for(double sample : totalEvolSamples) {
	    	sum += Math.pow(sample - avgTotalEvolvability, 2);
	    }
	    double deviation = Math.sqrt(sum/(SAMPLE_SIZE-1));
	    System.out.println("Average Total Evolvability: " + avgTotalEvolvability);
	    System.out.println("Total Evolvability Standard Deviation: " + deviation);
	}

	private String getRandomGenome(final int LEN) {
		String genome = "";
		for (int loc = 0; loc != LEN; ++loc)
		{
		    int basenum = util.GPUtils.getRandomInt(0, 4);
		    switch (basenum)
		    {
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
		return genome;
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
	
}
