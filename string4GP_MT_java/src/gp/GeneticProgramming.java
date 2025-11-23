package gp;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import util.GPUtils;

public class GeneticProgramming {

	int POPULATION_SIZE = 100;
	int GENOME_SIZE = 100;
	int PARENT_SIZE = (int) (POPULATION_SIZE * 0.4);
	int TOURNAMENT_SIZE = 5;
	int childPopSizeMultiple = 1;
	int threadPoolSize = 3;
	int NO_OF_GENERATION = 100;
	double REPRODUCTION_RATIO = 0.2;
	double CROSSOVER_RATIO = 0.8;
	double MUTATION_RATIO = 0.2;
	int MUTATION_STEPS = 20;
	StringBuilder stringBuilder;
	String testCase;
	List<Individual> population;
	Individual bestIndividual;
	String propIndividualGene;
	String populationFile;
	String evolutionFile;
	int startGeneration = 0;

	double timeForCompleteExec = 0;
	
	Mutation mutation;

	public GeneticProgramming(String propFile, StringBuilder sb, int execution) throws IOException {
		testCase = "";
		Properties props = new Properties();
		if(!propFile.isEmpty()) {
			FileInputStream in = new FileInputStream(propFile);
			props.load(in);
			in.close();
			
			POPULATION_SIZE = Integer.parseInt(props.getProperty("populationSize"));
			GENOME_SIZE = Integer.parseInt(props.getProperty("genomeSize"));
			PARENT_SIZE = (int) (POPULATION_SIZE * Double.parseDouble(props.getProperty("parentSizeRatio")));
			TOURNAMENT_SIZE = Integer.parseInt(props.getProperty("tournamentSize"));
			childPopSizeMultiple = Integer.parseInt(props.getProperty("childPopSizeMultiple"));
			NO_OF_GENERATION = Integer.parseInt(props.getProperty("noOfGeneration"));
			REPRODUCTION_RATIO = Double.parseDouble(props.getProperty("reproductionRatio"));
			CROSSOVER_RATIO = Double.parseDouble(props.getProperty("crossoverRatio"));
			MUTATION_RATIO = Double.parseDouble(props.getProperty("mutationRatio"));
			MUTATION_STEPS = Integer.parseInt(props.getProperty("mutationSteps"));
			threadPoolSize = Integer.parseInt(props.getProperty("threadPoolSize"));
			propIndividualGene = props.getProperty("bestIndividual");
			if(props.containsKey("populationFile")) {
				populationFile = props.getProperty("populationFile") + "_ex_" + execution + ".txt_population";
				evolutionFile = props.getProperty("populationFile") + "_ex_" + execution + ".txt";
			}
			
			testCase = props.getProperty("testCase");
			if(props.containsKey("startGeneration")) {
				startGeneration = Integer.parseInt(props.getProperty("startGeneration"));
			}
		}
		
		stringBuilder = sb;
		population = new ArrayList<>();
		bestIndividual = null;
		
		if(Cache.getInstance().maxScore == 0) {
			if (testCase.contentEquals("replicator")) {
//				Cache.getInstance().maxScore = 200;
			} else if (testCase.contentEquals("replicator2")) {
				Cache.getInstance().maxScore = 200;
			} else if (testCase.contentEquals("transformer")) {
//				Cache.getInstance().maxScore = 200;
			} else if (testCase.contentEquals("transporter")) {
//				Cache.getInstance().maxScore = 200;
			} else if (testCase.contentEquals("infoTransporter")) {
//				Cache.getInstance().maxScore = 200;
			} else if (testCase.contentEquals("translator")) {
				Cache.getInstance().maxScore = 86;
			}
			
		}

		mutation = new Mutation();
	}

	public void writeToFile(String fileName) throws IOException {
		if(evolutionFile != null && evolutionFile.length() > 0) {
			fileName = evolutionFile;
			Files.write(Paths.get(fileName), stringBuilder.toString().getBytes(), StandardOpenOption.APPEND);
			stringBuilder = new StringBuilder();
		} else {
			Files.write(Paths.get(fileName), stringBuilder.toString().getBytes());
		}
	}

	void initializePopulation() {

		for (int p = 0; p < POPULATION_SIZE; p++) {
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
			Individual ind = IndividualFactory.getInstance().getNewIndividual();
			ind.gene = genome;
			population.add(ind);
		}

		if(propIndividualGene != null && propIndividualGene.length() > 0) {
			Individual propIndividual = new Individual();
			propIndividual.gene = propIndividualGene;
			population.set(population.size() - 1, propIndividual);			
		}
		
		//Insert fit individual
//		Individual dummyIndv = new Individual();
//		Replicator2
//		dummyIndv.gene = "ACGUCAUGAAGCUCCGCGAUUACUUUAUCAUCCUGCAUGCUGCUAUCAUCCUGGCUGCUAUCAUCCAUGCUGCUAUCAUCCAUCUGGCUGCUAUCAUCCUGCAUGCUGCUUUUCCCAAAUAUUUAAGCUGGGUCAUUACAUCAUCCUGCAUGCUGCUAUCAUCCUGGCUGCUAUCAUCCAUGCUGCUAUCAUCCAUCUGGCUGCUAUCAUCCUGCAUGCUGCUCCCAUCGAUCGAAGCUCGUGGAAGCUAAAAAGAUCGAUCAAGCUAAAAAAAGCUGGCGUUUUUAAAAAAGCUAAAAAAAAUAUUUAAGCUAAAAAAUUACAUCAUCUUUGCUGCUCCCUGUGUGUGAGCUGACGUCAUGUAAGCCUGUGAUCGAUCGAAGCUAAAAAAAGCUAAACAACGUCAUGAAGCUUCGUGAAGCUAAAAAUGUGUGUGAGCUGACGUCAUGUAAGCUUCGUGAUCGAUCAAGCUUUGUCAAGCUUCCCGGAUCGAUCAAGCUAAUUCAAGCUAAAAAAAAAGGGGAAGCUCAAAAAAGCUAAAAAAAAUAUUUAAGCUAAAAAAUUACAUCAUCUUUGCUGCUCCCUGUGUGUGAGCUGACGUCAUGUAAGCCGUUGAUCGAUCGAAGCUAAAAAAAGCUAAUAUACGUCAUGAAGCUGCAGCAAGCUAAAAAGAUCGAUCAAGCUAGCCUAAGCUCGGCAGAUCGAUCAAGCUUAGAAAAGCUAAAAAAAAAGGGGAAGCUAAUAUAAGCUAAAAAACACACACAGCUGAAAUAUUUUAAGCAUAUAACGUCAUGAAGCUUGGUCAAGCUAAAAAGAUCGAUCAAGCUCGACUAAGCUCUCGCGAUCGAUCAAGCUCAACAAAGCUAAAAA";
//		Replicator
//		dummyIndv.gene = "GGAAACGUAAGCUAAAAAAUUACAUCUUUCCCACGUCAUGAAGCUAAAAAACGUCAUGAAGCUAUAAUAUUACAUCUUUCCCAAAAGGGGAAGCUAAAAAAAGCUAACAA";
//		Transformer
//		dummyIndv.gene = "ACGUCAUGAAGCUAAAAAAUUACAUCUUUCCCACGUCAUGAAGCUUAUAAAUUACGCUUUUCCCACGUCAUGAAGCUAUUCAAUUACCGAUUUCCCGAUCGAUCAAGCUAAAAAAAGCUAAAUUGAUCGAUCAAGCUAAAAAAAGCUUUAAC";
//		Translator
//		dummyIndv.gene = "ACGUCAUGAAGCUGUGGCAUUACUUUAUCAUCCUGCAUGCUGCUAUCAUCCUGGCUGCUAUCAUCCAUGCUGCUAUCAUCCAUCUGGCUGCUAUCAUCCUGGCUGCUUUUAUCAUCCAUCUGGCUGCUAUCAUCCAUGCUGCUAUCAUCCUGCAUGCUGCUAUCAUCCUGGCUGCUAUCAUCCAUCUGGCUGCUUUUCCCAAAUAUUUAAGCUGUCGGAUUACAUCAUCCUGCAUGCUGCUAUCAUCCUGGCUGCUAUCAUCCAUGCUGCUAUCAUCCAUCUGGCUGCUAUCAUCCUGGCUGCUCCCAAAUAUUUAAGCUGGUCGAUUACAUCAUCUUUGCUGCUCCCAAAUAUUUAAGCUGCGUGAUUACAUCAUCUUUGCUGCUCCCAAAUAUUUAAGCUGCCGCAUUACAUCAUCUUUGCUGCUCCCAAAUAUUUAAGCUUCGGGAUUACAUCAUCUUUGCUGCUCCCAAAUAUUUAAGCUGCGCCAUUACAUCAUCUUUGCUGCUCCCAUCGAUCGAAGCUUCGGGAAGCUAAAAAAAAUAUUUAAGCUAAAAAAUUACAUCAUCCAUCUGGCUGCUAUCAUCCAUGCUGCUAUCAUCCUGCAUGCUGCUAUCAUCCUGGCUGCUAUCAUCCAUCUGGCUGCUCCCAUCGAUCGAAGCUAAAAAAAGCUGGGCGUUUUAAAAAAGCUAAAAAAAAUAUUUAAGCUAAAAAAUUACAUCAUCUUUGCUGCUCCCUGUGUGUGAGCUGACGUCAUGUAAGCCUGUGAUCGAUCGAAGCUAAAAAAAGCUACAAAACGUCAUGAAGCUCCGUCAAGCUAAAAAUGUGUGUGAGCUGACGUCAUGUAAGCGCAUCGAUCGAUCAAGCUGUUCUAAGCUAGGGUGAUCGAUCAAGCUUUCAAAAGCUAAAAAAAAAGGGGAAGCUAAAUUAAGCUAAAAAAAAUAUUUAAGCUAAAAAAUUACAUCAUCUUUGCUGCUCCCUGUGUGUGAGCUGACGUCAUGUAAGCUUCGGAUCGAUCGAAGCUAAAAAAAGCUUAAUAACGUCAUGAAGCUGUUCGAAGCUAAAAAGAUCGAUCAAGCUCAUCGAAGCUGUUGCGAUCGAUCAAGCUAAUUCAAGCUAAAAAAAAAGGGGAAGCUAUAUAAAGCUAAAAAACACACACAGCUGAAAUAUUUUAAGCUUAAAACGUCAUGAAGCUCCCUGAAGCUAAAAAGAUCGAUCAAGCUGGUAUAAGCUGUCCCGAUCGAUCAAGCUUAUUUAAGCUAAAAAGAUCGAUCAAGCUCCCGGAAGCUUAUUUGAUCGAUCAAGCUCCGGCAAGCUGGGGC";
//		population.set(population.size() - 1, dummyIndv);

//		Evolved Replicator
//		dummyIndv.gene = "AGACAUCAUAGGGCGCUAGCAUUUUUAUUGUGCUAUUUGUGGGGGGAUCAGGUUAUGUCAGAAAGGUCCUUGACUUUCUCCUAUGUGGGUAUCCACAAGGUAAUGUCAGAAAGGGGCUUUGACUUUGGGGGUGGAUCAGGUGAUGUCAGGCUUUGACUUUGACUUUCCCUUCUAGGAAUCAAUCGAAGGGGGCGGUGAGCACCGUAAGUUAUGGUAAGAAAAGGUGGUCACUUUCUGAAUUGUGGUGGGUCCAUGCAGGUAAUGUCAGAAAGGGUUGACUUUCCCUUAGGCUUAGGUUAUGUCAGAAAGGGGCUUGACUUUCUGUUUCCCGGAAUAGAUCAGGUUAUGUUCAGAAAACAGGUACUUUCUCCUAUGUGGGUAGAUCAGGUUAUGUUCAGAAAGGGGCUUUUGACUUUCUCCUAUGUGGGUACCUAUGAGCGAACAGGUAAUGUCAGAAAGGGGGCCAGGACUUUCCCUCAGUAGAAAGAUCAGGUUAUGUCAGAAGCAGGCUUGACUUUCUGAAUUGUGGGGGAGCGAACACGUAAUGUCGUUCAGAAUUGGAUUUUGACUUUCCCCUGCCGGAAUAGAUCAGGUUAUGUUAAGACAAUAACACAGGACUUUCUCCUAUGUGGGUCCACAGGGAAUAGAUCAGGUUAUGUCAGAAAGGGGCUACUUUCUGUUUCCCUUCUAGGUAAUGUCAGAAAGGGGCUUUGACUUUGGGGGUGGAUCAGGUUAUGUCAGAAAGGGGCUUGACUUUCUGGAUUGUGGGGGAGCGAACAGGUCAGGUAAGAAUUGGGUUUGACUGUGGGGGGAUGCUUUGACUGAUCAGGUUAUGUUAGAAUCGCGCUUGACUUUCUGAAUUGUGGGAGGGUAGCGAUCCCGUAAUGUACGGUUAGGGGGUCUUUGACUUACCCUUCUGGUAAUGGAUCAGGUAAUGUCAGAAAGGGGCUUGACUUUCUGUAUUGUGGGGAUAGAAGCGAUCACAAAGGGGAUAAGGGUCGCUGGGAUCGCCGAUGAGUUCCCCACAGUGACCUUGGCGUAGCGAUCAGGUAAUGUCAGAAAGGGGCUUUGACUUUGGGGGUGGCUCUCCCACACAAGCUAAUUGGGGACCUCGGUGGGCCGCGGAUUGAUGGGGAUAGAUCUCCGAAGGGGACAGGUUAUCGAGUGACUUUCCCCAGUCCCCAGAGAUAUCUGACCAUUUGGUAAGCGAUCUGGGGGGACAAAUGUUGGCGCAAUAACUCGUGGGGUUGGACAAUGUUUCUACAACACGGAACGGUAUGGGUGGGUCGGAGCCACUAUAGAUGGCCGGGGAUAGAUCUCACACCAUUUUCGGAUCAAGGCUUGACUUUCUGAAUUGUGGGGGAGCGAACACGUAAUGUCGUUCAGAAUUGGAUUUUGACUUUCCCCUGCCGGAAUAGAUCAGGUUAUGUUAAGACAAUAACACAGGACUUUCUCCUAUGUGGGUCCACAGGGAAUAGAUCAGGUUAUGUCAGAAAGGGGCUACUUUCUGUUUCCCUUCUAGGUAAUGUCAGAAAGGGGCUUUGACUUUGGGGGUGGAUCAGGUUAUGUCAGAAAGGGGCUUGACUUUCUGGAUUGUGGGGGAGCGAACAGGUCAGGUAAGAAUUGGGUUUGACUGUGGGGGGAUGCUUUGACUGAUCAGGUUAUGUUAGACUCUCCCACACAAGCUAACACGUAAUGUCGUCAGAAUUGGAUUUUGACUUUCCCCUGCCUCUCCUCGAUCUGGGGGUGUUAAGACAAUAACACAGGACUUUCUCCUAUGUGGGUCCACAGGGAAGCUUGACUUUCUGUAUUGUGGGGAUAGAGUCGUUCAGAAGUAUCCCAUGU";
//		population.set(population.size() - 1, dummyIndv);
		evaluateFitness(population);

		Collections.sort(population);
	}

	void evaluateFitness(List<Individual> indvList) {
		if (threadPoolSize == 0) {
			evaluateFitnessSingleThread(indvList);
		} else if (threadPoolSize > 0){
			evaluateFitnessMultiThread(indvList);
		}
	}

	void evaluateFitnessSingleThread(List<Individual> indvList) {
		int i = 0;
		while (i < indvList.size()) {

			Fitness fitnessEvalulator = null;
			Individual indv = indvList.get(i);
			if (testCase.contentEquals("replicator")) {
				fitnessEvalulator = new TestReplicator(null, indv);
			} else if (testCase.contentEquals("replicator2")) {
				fitnessEvalulator = new TestReplicator2(null, indv);
			} else if (testCase.contentEquals("transformer")) {
				fitnessEvalulator = new TestTransformer(null, indv);
			} else if (testCase.contentEquals("transporter")) {
				fitnessEvalulator = new TestTransporter(null, indv);
			} else if (testCase.contentEquals("infoTransporter")) {
				fitnessEvalulator = new TestInfoTransporter(null, indv);
			} else if (testCase.contentEquals("translator")) {
				fitnessEvalulator = new TestTranslator(null, indv);
			}

			if (fitnessEvalulator != null) {
				try {
					fitnessEvalulator.run();
				} catch (Throwable e) {
					e.printStackTrace();
					System.out.println("gene: " + fitnessEvalulator.individual.gene );
					System.out.println("code: " + fitnessEvalulator.individual.code );
					System.out.println("Fitness: " + fitnessEvalulator.individual.fitness);
				}
			}
			i++;
		}
	}

	void evaluateFitnessMultiThread(List<Individual> indvList) {
		
		ExecutorService executorService = Executors.newFixedThreadPool(threadPoolSize);
		
		List<Fitness> fitnessEvals = new ArrayList<Fitness>();
		int i = 0;
		while (i < indvList.size()) {
	
			Fitness fitnessEvalulator = null;
			Individual indv = indvList.get(i);
		    if(testCase.equalsIgnoreCase("replicator")){
		    	fitnessEvalulator = new TestReplicator(null, indv);
		    } else if(testCase.equalsIgnoreCase("replicator2")) {
		    	fitnessEvalulator = new TestReplicator2(null, indv);
		    } else if(testCase.equalsIgnoreCase("transformer")) {
		    	fitnessEvalulator = new TestTransformer(null, indv);
		    } else if(testCase.equalsIgnoreCase("transporter")) {
		    	fitnessEvalulator = new TestTransporter(null, indv);
			} else if (testCase.contentEquals("infoTransporter")) {
				fitnessEvalulator = new TestInfoTransporter(null, indv);
		    } else if(testCase.equalsIgnoreCase("translator")) {
		    	fitnessEvalulator = new TestTranslator(null, indv);
		    }
		    fitnessEvals.add(fitnessEvalulator);
		    executorService.execute(fitnessEvalulator);
			i++;
		}
		executorService.shutdown();
		try {
			executorService.awaitTermination(24L, TimeUnit.HOURS);
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
		
	}

	List<Individual> parentSelection() {
		List<Individual> parentPool = new ArrayList<Individual>();
		List<Individual> programs = new ArrayList<Individual>(population);
		
		if(bestIndividual != null ) {
			parentPool.add(bestIndividual);
			programs.remove(0);
		}

		while (parentPool.size() < PARENT_SIZE) {
			List<Individual> tournamentPrograms = new ArrayList<Individual>();
			List<Individual> newPrograms = new ArrayList<Individual>(programs);
			while (tournamentPrograms.size() < TOURNAMENT_SIZE && newPrograms.size() > 0) {

				int index = GPUtils.getRandomInt(0, newPrograms.size() - 2);
				tournamentPrograms.add(newPrograms.get(index));
				newPrograms.remove(index);
			}
			Collections.sort(tournamentPrograms);
			Individual winner = tournamentPrograms.get(0);
			parentPool.add(winner);
			programs.remove(winner);
		}		
		
		return parentPool;
	}

	void applyMutation(Individual parentInd, List<Individual> children) {
		String gene = parentInd.gene;
		int mutationSteps = 0;
		while(mutationSteps < MUTATION_STEPS) {
			int random = GPUtils.getRandomInt(0, 100);
			if(random >= 0 && random < 70) {
				gene = mutation.pointMutation(gene);
			} else if(random >= 70 && random < 86) {
				gene = mutation.insertion(gene);
			} else if(random >= 86 && random < 100) {
				gene = mutation.deletion(gene);				
			}
			mutationSteps++;
		}
		Individual indv = IndividualFactory.getInstance().getNewIndividual();
		indv.gene = gene;
		children.add(indv);
	}

	/** Convert an index in [0,63] to a codon (triple of nucleotides). */
	String indexToCodon(int index) {
		String codon = "";
		for (int i = 0; i < 3; ++i) {
			String nuc = "";
			switch (index % 4) {
			case 0:
				nuc = "A";
				break;
			case 1:
				nuc = "C";
				break;
			case 2:
				nuc = "G";
				break;
			case 3:
				nuc = "U";
				break;
//        default:
//            cerr << "Illegal index: " << index << ".\n";
			}
			codon = nuc + codon;
			index /= 4;
		}
		return codon;
	}

	/** Return a random nucleotide (U,C, G, or U). */
	char randomNucleotide() {
		int k = GPUtils.getRandomInt(0, 4);
		switch (k) {
		default:
		case 0:
			return 'A';
		case 1:
			return 'C';
		case 2:
			return 'G';
		case 3:
			return 'U';
		}
	}

	List<Individual> createChildPopMutationOnly(List<Individual> parentPool) {
		List<Individual> children = new ArrayList<Individual>();

		for (Individual parent : parentPool)
			for (int i = 0; i < childPopSizeMultiple; i++) {
				applyMutation(parent, children);
			}
		
		return children;
	}

	List<Individual> createChildPop2(List<Individual> parentPool) {
		
		List<Individual> children = new ArrayList<Individual>();

		for (Individual parent1 : parentPool) {
			for (Individual parent2 : parentPool) {
				if(!parent1.gene.equalsIgnoreCase(parent2.gene)) {
					for (int i = 0; i < childPopSizeMultiple; i++) {
						int random = GPUtils.getRandomInt(0, 99);
						if(random < MUTATION_RATIO){
							applyMutation(parent1, children);							
						} else if(random >= (100 - CROSSOVER_RATIO)) {
							HGTCrossover(children, parent1, parent2);
						}
					}
				}
			}			
		}
		return children;
	}

	List<Individual> createChildPop(List<Individual> parentPool) {
		
		List<Individual> children = new ArrayList<Individual>();

		int i = 0;
		while(i < parentPool.size()) {
			for (int m = 0; m < childPopSizeMultiple; m++) {
				int random = GPUtils.getRandomInt(0, 99);
				if(random < MUTATION_RATIO){
						applyMutation(parentPool.get(i), children);							
				} else if(random >= (100 - CROSSOVER_RATIO)) {
					int nextParentIndx = i + 1;
					if(nextParentIndx >= parentPool.size()) 
						nextParentIndx = 0;
						Individual parent1 = parentPool.get(i);
						Individual parent2 = parentPool.get(nextParentIndx);
						if(m%2 == 0) {
							Individual temp = parent1;
							parent1 = parent2;
							parent2 = temp;
						}
						HGTCrossover(children, parent1, parent2);
				}
			}
			i++;
		}
				
		return children;
	}
	
	List<Individual> HGTCrossover(List<Individual> children, Individual ind1, Individual ind2) {
		
		int gene1Length = ind1.gene.length();
		int gene2Length = ind2.gene.length();

		//Gene 1
		int firstIndex = GPUtils.getRandomInt(0, gene1Length);
		int secondIndex = GPUtils.getRandomInt(firstIndex, gene1Length);
		
		if((secondIndex - firstIndex) > gene2Length) {
			secondIndex = GPUtils.getRandomInt(firstIndex, firstIndex + gene2Length);
		}
		
		String subGene = ind1.gene.substring(firstIndex, secondIndex);
		
		//Gene 2
		Individual child1 = IndividualFactory.getInstance().getNewIndividual();
		int startIndex = GPUtils.getRandomInt(0, gene2Length - (secondIndex - firstIndex));
		child1.gene = ind2.gene.substring(0, startIndex) + subGene + ind2.gene.substring(startIndex + subGene.length());		
		children.add(child1);
		
//		Individual child2 = IndividualFactory.getInstance().getNewIndividual();
//		child2.gene = ind2.gene;
//		children.add(child2);
		
		return children;
	}
	
	void childrenSelection(List<Individual> parentPopulation, List<Individual> children) {

		evaluateFitness(children);
		Collections.sort(children);
		
		int toIndex = (int) (POPULATION_SIZE - (POPULATION_SIZE * REPRODUCTION_RATIO));
				
		IndividualFactory.getInstance().deleteIndividuals(children.subList(toIndex, children.size()));		
		children = children.subList(0, toIndex);

		int popIndex = 0;
		List<Individual> toDelete = new ArrayList<Individual>();
		for (Individual parent : parentPopulation) {
			boolean exist = false;
			for (Individual child : children) {
				if (parent.gene.length() == child.gene.length() && parent.gene.equalsIgnoreCase(child.gene)) {
					exist = true;
					break;
				}
			}

			if (!exist) {
				children.add(parent);
			} else {
				toDelete.add(parent);
			}
			if (children.size() == POPULATION_SIZE) {
				this.population = children;
				toDelete.addAll(parentPopulation.subList(popIndex + 1, parentPopulation.size()));
				break;
			}
			popIndex++;
		}
		
		IndividualFactory.getInstance().deleteIndividuals(toDelete);
		Collections.sort(this.population);
	}

	public void run(String fileName) throws FileNotFoundException, IOException {
		long begin = System.currentTimeMillis();

		if(populationFile != null 
				&& populationFile.length() > 0
				&& (new File(populationFile)).exists()) {
			loadPopulationFromFile();
		} else {
			initializePopulation();
		}
//		Utils.printPopulation(population);
		int generation = startGeneration;
		while (generation < (startGeneration + NO_OF_GENERATION)) {
			List<Individual> parentPool = parentSelection();			
			List<Individual> children = createChildPop(parentPool);
//			Utils.printPopulation(children);
			
			childrenSelection(population, children);
//			Utils.printPopulation(population);
			
			System.out.println("GENERATION: " + generation);
			stringBuilder.append("\n\nGeneration: " + generation);
			bestIndividual = population.get(0);
			
			stringBuilder.append(" fitness: " + bestIndividual.fitness);
			stringBuilder.append(" koza fitness: " + bestIndividual.kozaFitness);
			stringBuilder.append(" gene: " + bestIndividual.gene + "\n");
			stringBuilder.append(bestIndividual.code + "\n");
			stringBuilder.append("Gen: " + generation + " ends");

			System.out.println(" fitness: " + bestIndividual.fitness);
			System.out.println(" koza fitness: " + bestIndividual.kozaFitness);
			System.out.println(" gene: " + bestIndividual.gene + "\n");
			System.out.println(bestIndividual.code + "\n");
			System.out.println("Individual.totalIndv: " + Individual.totalIndv);
			generation++;
			System.gc();
			
			writeToFile(fileName);
			writePopulationToFile(fileName);
		}

		timeForCompleteExec += (System.currentTimeMillis() - begin) / 1000;

		System.out.println("timeForCompleteExec: " + timeForCompleteExec + " sec");
	}

	private void loadPopulationFromFile() throws FileNotFoundException, IOException {
		try (BufferedReader br = new BufferedReader(new FileReader(populationFile))) {
		    String line;
		    while ((line = br.readLine()) != null) {
				Individual ind = IndividualFactory.getInstance().getNewIndividual();
				ind.gene = line;
				population.add(ind);
		    }
		}		
		
		try (BufferedReader br = new BufferedReader(new FileReader(evolutionFile))) {
		    String line;
		    String lastLine = "";
		    while ((line = br.readLine()) != null) {
		    	lastLine = line;
		    }
		    
		    String numPattern = "([0-9]+)";
	    	Pattern p = Pattern.compile("Gen: " + numPattern);
	    	Matcher m = p.matcher(lastLine);
	    	if (m.find()){
		    	Pattern p1 = Pattern.compile(numPattern);
		    	Matcher m1 = p1.matcher(m.group(0));
		    	if (m1.find()){
		    		System.out.println("Start GeNeration: " + m1.group(0));
		    		startGeneration = Integer.parseInt(m1.group(0)) + 1;
		    	}
	    	}
		    
		}
	}

	public void writePopulationToFile(String fileName) throws IOException {
		StringBuilder sb = new StringBuilder();
		for(Individual individual : population) {
			sb.append(individual.gene + "\n");
		}
		String fileToWrite = fileName + "_population";
		if(populationFile != null && populationFile.length() > 0) {
			fileToWrite = populationFile;
		}
		Files.write(Paths.get(fileToWrite), sb.toString().getBytes());
	}

}
