package gp;

public class Individual implements Comparable<Individual>{

	public static int totalIndv = 0;
	public int id;
	public String gene;
	public int fitness;
	public double kozaFitness;
	public String code;
	
	public Individual() {
		reset();
		id = totalIndv++;
	}

	public void reset() {
		gene = "";
		fitness = 0;
		kozaFitness = 0.0;
		code = "";
	}
	
	@Override
	public int compareTo(Individual o) {
		if(fitness == o.fitness && kozaFitness >= 0.9)
			return Integer.compare(code.length(), o.code.length());
		else
			return Double.compare(o.kozaFitness, kozaFitness);
	}
	
}
