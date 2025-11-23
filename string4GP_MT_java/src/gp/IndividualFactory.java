package gp;

import java.util.HashSet;
import java.util.List;

public class IndividualFactory {

	private HashSet<Individual> deletedIndividuals;
	
	private static IndividualFactory factory = null;
	private IndividualFactory() {
		deletedIndividuals = new HashSet<Individual>();
	}
	
	public static IndividualFactory getInstance() {
		if(factory == null) {
			factory = new IndividualFactory();
		}
		return factory;			
	}
	
	public Individual getNewIndividual() {
		Individual toReturn = null;
		if(deletedIndividuals.size() == 0) {
			toReturn = new Individual();
		} else if(deletedIndividuals.size() > 0){			
			toReturn = deletedIndividuals.iterator().next();
			deletedIndividuals.remove(toReturn);
		}
		return toReturn;
	}
	
	public void deleteIndividuals(List<Individual> indvList) {
		for(Individual indv : indvList) {
			indv.reset();
		}
		deletedIndividuals.addAll(indvList);
	}
}
