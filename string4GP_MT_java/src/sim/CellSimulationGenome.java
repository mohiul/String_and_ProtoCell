package sim;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import org.apache.commons.math3.ode.FirstOrderDifferentialEquations;
import org.apache.commons.math3.ode.FirstOrderIntegrator;
import org.apache.commons.math3.ode.nonstiff.DormandPrince853Integrator;
import org.apache.commons.math3.random.RandomDataGenerator;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import sim.bond.BondEnergy;
import sim.ode.DiffusionODE;
import sim.ode.GeneDepressionODE;
import sim.ode.GeneExpressionODE;
import sim.vol.VolumeControl;
import string4.Cell;
import string4.Cytoplasm;
import string4.Enzyme;
import string4.Molecule;
import string4.Ribosome;
import util.GPUtils;
import util.Utils;

public class CellSimulationGenome extends Cell {

	boolean genomicSubsystem;
	boolean transportSubsystem;
	boolean metabolicSubsystem;
	
	enum Atoms {
		c, h, n, o, p, s
	}
	
	Map<String, List<Integer>> cytoplasmMolCountMap;
	Map<String, List<Integer>> environmentMolCountMap;
	
	int tend;
	List<Double> t;
	List<Double> temp;
	List<Double> volume;
	
	Map<String, List<Double>> timeByEnzyme;
	
	
	double absoluteTemperature;
	double temperature;
	double temperatureDelta;
	double currentVolume;

	List<String> enzymeNames;
	List<String> transporterNames;
	Set<String> transporterMolNames;
	
	Map<String, List<String>> enzymeByReactants;
	Map<String, List<String>> enzymeByProducts;
	Map<String, Double> enzymeByActivationEnergy;
	Map<String, Double> enzymeByReactantEnergy;
	Map<String, Double> enzymeByProductEnergy;
	
	Map<String, Enzyme> enzymeByNameMap;
	Map<String, Enzyme> enzymeByNameEToC;
	Map<String, Enzyme> enzymeByNameCToE;

	double deltaEnergyAtpToAdp;
	double deltaEnergyAdpToAtp;

	RandomDataGenerator generator;
	BondEnergy bondEnergy;
	
	double specificHeat;
	double massOfWater;
	double R;

	JsonNode cellJson;
	
	FirstOrderIntegrator dp853;
	Map<String, FirstOrderDifferentialEquations> differentialEqMap;
	Map<String, FirstOrderDifferentialEquations> differentialDepressionEqMap;
	int enzymeTimeMultiple;
	Map<String, Double> atomDiffusionRateMap;
	Map<String, Double> atomicRadiusMap;
	double tempDiffusionRate;
	
	static final String idealPromoter = "AGCUAGCUGAGCAUACGA";
	static final String start = "GUCAUU";
	static final String stop = "ACGUAU";
		
	static String[] promoters = {"AGAUAGCGCAGCCUAUUC",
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
							"GUCCUUUUACAGCAGGUG",
							"UGACUUGCUUAUCCGGCC",
							"CAGGUCUUUAGAAACAUC",
							"ACGCGAUCUCUGAUUCGU",
							"AUGAAGCUACCUGCUACA",
							"AAUAGACCGCGGUCGGGC",
							"AGGAAGCCACAAGGCUUC",
							"AUGAUCUAUCAAUCGUGU",
							"GCGAUUAAUCCGAGUGAG",
							"UCGGUCCGCCGCAGUGGU",
							"CUUCCGACCUGCUGAAAC",
							"CGUUUUGGACGUUGCGUG",
							"UCAACACGCGCUCCCAGC",
							"CGCUUCCCUGGUACUACG",
							"CACCAUUCAUUCGGAUUG",
							"GGUGUCCCCCCUGGUAUU",
							"UACCACUUGAUAAGCGGC",
							"UAAAGGGUCUAGGGGGUG",
							"GUUGGUUACCAAAAGUGA",
							"CCGAAGUACGCCCGAUCC",
							"GUCAGCAAUAUUUGGCCA"};
		
	static String[] junks = {"GCAUUCAGC",
							"GUCACCAC",
							"AGCAGCUUG",
							"AAUUUUACAUCUGAA",
							"GUUAUAUAAUC",
							"AGUAGGUGUCC",
							"AGGGACUUCAUUAU",
							"AGAAGCGGUACGGGUGA",
							"UUCACUUAGCCACAUGG",
							"UACGGGCGG",
							"GAAAGCUCGA",
							"CCGCCACGUCUUACUAC",
							"CCUUGAGGACAUGGCGC",
							"UAUUUAUA",
							"GUCACUUG",
							"AGUUUU",
							"UCCAAUGCGGCGCAAC",
							"UUUUCAUUACC",
							"CCCUUACCGCCAU",
							"CGCAU",
							"GCACACGA",
							"CCAGAGAGACGUUUAGA",
							"GUAAUGCAAGAUGA",
							"UCCACUUGGGU",
							"AUCACUCCGAAGCGCG",
							"AGGUGGGACACAU",
							"UGUGACAG",
							"UCGGUAAUUUUCG",
							"AAACCAACGCG",
							"AAACUCCAAUCC",
							"UAUCCAUCACUUAUAG",
							"GUACCUGAG",
							"UCUAACGUAA",
							"UAGGCUU",
							"AUGACUGCCA"};
	
	Cytoplasm completeCyt;
	Cytoplasm completeEcm;
	VolumeControl volumeControl;
	
	StringBuilder executionLog;
	
	public CellSimulationGenome(Cytoplasm cyt, Cytoplasm ecm) {
		super(cyt, ecm);
	}
	
	public CellSimulationGenome(JsonNode cellJsonNode, String genome) {
		super(new Cytoplasm(), new Cytoplasm());
		
		genomicSubsystem = cellJsonNode.get("genomic-subsystem").asBoolean();
		transportSubsystem = cellJsonNode.get("transport-subsystem").asBoolean();
		metabolicSubsystem = cellJsonNode.get("metabolic-subsystem").asBoolean();
				
		t = new ArrayList<Double>();
		t.add(0.0);
		tend = cellJsonNode.get("totalTime").asInt();
		
		bondEnergy = new BondEnergy();
		
		absoluteTemperature = cellJsonNode.get("absoluteTemperature").asDouble(); //Kelvin, 25 degrees.
		temperature = cellJsonNode.get("initialTemperature").asDouble();
		specificHeat = Double.parseDouble(cellJsonNode.get("specificHeat").asText());
		massOfWater = Double.parseDouble(cellJsonNode.get("massOfWater").asText());
		R = cellJsonNode.get("R").asDouble(); //Joules per kelvin per molecule
		
		temp = new ArrayList<Double>();
		temp.add(temperature);
		
		ObjectMapper objectMapper = new ObjectMapper();
		Map<String, Integer> cytoplasmJson = objectMapper.convertValue(cellJsonNode.get("cytoplasm"), 
				new TypeReference<Map<String, Integer>>(){});
		Map<String, Integer> completeCytoplasmJson = objectMapper.convertValue(cellJsonNode.get("completeCytoplasm"), 
				new TypeReference<Map<String, Integer>>(){});
		Map<String, Integer> environmentJson = objectMapper.convertValue(cellJsonNode.get("environment"), 
				new TypeReference<Map<String, Integer>>(){});
		Map<String, Integer> completeEnvironmentJson = objectMapper.convertValue(cellJsonNode.get("completeEnvironment"), 
				new TypeReference<Map<String, Integer>>(){});
		
		this.cytoplasmMolCountMap = initializeMedium(cytoplasmJson, this.cytoplasmMolCountMap, cyt);
		cyt.save();
		this.environmentMolCountMap = initializeMedium(environmentJson, this.environmentMolCountMap, ecm);
		ecm.save();
		
		enzymeByReactants = new HashMap<String, List<String>>();
		enzymeByProducts = new HashMap<String, List<String>>();
		enzymeByActivationEnergy = new HashMap<String, Double>();
		enzymeByReactantEnergy = new HashMap<String, Double>();
		enzymeByProductEnergy = new HashMap<String, Double>();
		
		enzymeNames = new ArrayList<String>();
		transporterNames = new ArrayList<String>();
		transporterMolNames = new HashSet<String>();
		timeByEnzyme = new HashMap<>();
		differentialEqMap = new HashMap<>();
		differentialDepressionEqMap = new HashMap<>();
		enzymeByNameMap = new HashMap<>();
		enzymeByNameEToC = new HashMap<>();
		enzymeByNameCToE = new HashMap<>();
		
		enzymeTimeMultiple = cellJsonNode.get("enzymeTimeMultiple").asInt();
		
		String genomeToBreak = genome;
		List<String> geneList = new ArrayList<>();
		
		for(String promoter : promoters) {
			int indx = genomeToBreak.indexOf(promoter + start);
			int startIndx = indx + promoter.length() + start.length();
			int stopIndx = genomeToBreak.indexOf(stop);
			String gene = genomeToBreak.substring(startIndx, stopIndx);			
			geneList.add(gene);
			genomeToBreak = genomeToBreak.substring(stopIndx + stop.length());
		}
		
		JsonNode enzymeInitialCount = cellJsonNode.get("enzymeInitialCount");

		int enzymeIterator = 1;
		for(String gene: geneList) {
			if(gene.length() > 0) {
				
				String enzymeName = "E" + enzymeIterator;
				
				//Complete Cytoplasm for testing
			    completeCyt = new Cytoplasm();
				initializeMedium(completeCytoplasmJson, null, completeCyt);
				completeCyt.save();
			    completeEcm = new Cytoplasm();
				initializeMedium(completeEnvironmentJson, null, completeEcm);
				completeEcm.save();
				
	            Enzyme enzyme = loadEnzymeFromGene(enzymeName, gene);
	            enzyme.needs();
	            StringBuilder testRunSb = new StringBuilder();
	            enzyme.run(testRunSb, maxSteps);
	            
	            System.out.println(testRunSb);
	            
	            List<String> reactants = enzyme.getInteriorCyt().getReactantMols();
	            reactants.addAll(enzyme.getExteriorCyt().getReactantMols());
	            List<String> products = enzyme.getInteriorCyt().getNewMols();
	            products.addAll(enzyme.getExteriorCyt().getNewMols());
	            
	            if(enzyme.getCytNeeds().size() == 1 
	            		&& enzyme.getEcmNeeds().size() == 0 
	            		&& reactants.size() == 1 
	            		&& products.size() == 1) {
	            	System.out.println("TransporterCToE!");
	        	    String mol = reactants.get(0);
	        	    enzymeName = "T_CToE_" + mol;
	        	    enzyme.setName(enzymeName);
	        	    enzymeByNameCToE.put(enzymeName, enzyme);
	        	    transporterNames.add(enzymeName);
	        	    transporterMolNames.add(mol);
	            } else if(enzyme.getCytNeeds().size() == 0 
	            		&& enzyme.getEcmNeeds().size() == 1 
	            		&& reactants.size() == 1 
	            		&& products.size() == 1) {
	            	System.out.println("TransporterEToC!");
	        	    String mol = reactants.get(0);
	        	    enzymeName = "T_EToC_" + mol;
	        	    enzyme.setName(enzymeName);
	        	    enzymeByNameEToC.put(enzymeName, enzyme);
					transporterNames.add(enzymeName);
	        	    transporterMolNames.add(mol);
	            } else {
	        	    enzymeByNameMap.put(enzymeName, enzyme);
					enzymeNames.add(enzymeName);
	            	System.out.println("Not Transporter!");	            	
	            }
	            	            
	            enzyme.setInteriorCyt(cyt);
	            enzyme.setExteriorCyt(ecm);
	            
				int enzymeMolCount = enzymeInitialCount.get(enzymeName).asInt();
				cyt.put(new Molecule(enzymeName), enzymeMolCount);
				List<Integer> molCountList = new ArrayList<Integer>();
				molCountList.add(enzymeMolCount);
				this.cytoplasmMolCountMap.put(enzymeName, molCountList);

				double reactantEnergy = 0;
				for(String reactant : reactants) {
					System.out.println("reactant: " + reactant);
					reactantEnergy += bondEnergy.calculateInternalEnergy(reactant);
				}
				
				double activationEnergy = reactantEnergy + bondEnergy.calculateActivationEnergy(reactants, products);

				double productEnergy = 0;
				for(String product : products) {
					System.out.println("product: " + product);
					productEnergy += bondEnergy.calculateInternalEnergy(product);
				}
								
				enzymeByReactants.put(enzymeName, reactants);
				enzymeByProducts.put(enzymeName, products);
				enzymeByActivationEnergy.put(enzymeName, activationEnergy);
				enzymeByReactantEnergy.put(enzymeName, reactantEnergy);
				enzymeByProductEnergy.put(enzymeName, productEnergy);
				
				List<Double> tForEnzyme = new ArrayList<Double>();
				tForEnzyme.add(0.0);
				timeByEnzyme.put(enzymeName, tForEnzyme);

				JsonNode enzymeConcentration = cellJsonNode.get("enzymeConcentration");
				double alpha = (1.0/enzyme.getGeneSize());
				System.out.println("enzyme.getGeneSize(): " + enzyme.getGeneSize() + " alpha: " + alpha);
				double beta = Utils.levenshteinDistance(idealPromoter, promoters[enzymeIterator - 1]) + 1;
				beta = 1/beta;
				System.out.println("beta: " + beta);
				int k = GPUtils.getRandomInt(enzymeConcentration.get("k_min").asInt(), 
						enzymeConcentration.get("k_max").asInt());
				int n = enzymeConcentration.get("n").asInt();
				
				differentialEqMap.put(enzymeName, new GeneExpressionODE(k, alpha, beta, n));
				differentialDepressionEqMap.put(enzymeName, new GeneDepressionODE(alpha/4));
			}
			enzymeIterator++;
		}
				
		generator = new RandomDataGenerator();
		dp853 = new DormandPrince853Integrator(1.0e-8, 100.0, 1.0e-10, 1.0e-10);
		atomDiffusionRateMap = objectMapper.convertValue(cellJsonNode.get("diffusionRate"), 
				new TypeReference<Map<String, Double>>(){});
		tempDiffusionRate = cellJsonNode.get("tempDiffusionRate").asDouble();
		atomicRadiusMap = objectMapper.convertValue(cellJsonNode.get("atomicRadius"), 
				new TypeReference<Map<String, Double>>(){});
		volumeControl = new VolumeControl(atomicRadiusMap);
		
		volume = new ArrayList<Double>();
		currentVolume = calculateVolume();
		volume.add(currentVolume);
		
	}

	private Enzyme loadEnzymeFromGene(String enzymeName, String gene) {
		gene = gene.replace(start, "").replace(stop, "");
		System.out.println(gene);
		Ribosome rib = new Ribosome(gene);
		rib.transcribe();
		System.out.println(rib.showCode() + "\n");		
	    return new Enzyme(enzymeName, rib.getCode(), completeCyt, completeEcm);
	}
	
	private Map<String, List<Integer>> initializeMedium(Map<String, Integer> mediumJson, 
			Map<String, List<Integer>> mediumMolCount, 
			Cytoplasm medium) {
		mediumMolCount = new HashMap<String, List<Integer>>();
		
		for(String molecule : mediumJson.keySet()) {
			int molCount = mediumJson.get(molecule);
			medium.put(new Molecule(molecule), molCount);
			if(mediumMolCount.containsKey(molecule)) {
				List<Integer> molCountList = mediumMolCount.get(molecule);
				molCountList.add(molCount);
			} else {
				List<Integer> molCountList = new ArrayList<Integer>();
				molCountList.add(molCount);
				mediumMolCount.put(molecule, molCountList);
			}
		}
		return mediumMolCount;
	}
	
	private double calculateReactionRate(double inverseA, double activationEnergy, double temperature) {
//		System.out.println("R: " + R);
		//It should be 1.0E12, instead of 1.0E15, as it is a conversion from pico to unit(Joules)
		double picoConv = Double.parseDouble("1.0E15");
		activationEnergy = activationEnergy*bondEnergy.avogadro/picoConv;
		return (1.0/inverseA)*Math.exp((-1)*activationEnergy/(R*temperature));
	}
	
	private void calculateReactEnergy(double activationEnergy, double reactantEnergy, double productEnergy) {
		double deltaEnergy = reactantEnergy - productEnergy;
		double deltaT = deltaEnergy/(specificHeat*massOfWater);
		temperature += deltaT;
	}
	
	public void simulate() throws IOException {
		
		String simFileToWriteCSV = "..\\gillespie\\data\\gillespie_data";
		String diffFileToWriteCSV = "..\\gillespie\\data\\diffusion_data";
		String envFileToWriteCSV = "..\\gillespie\\data\\environment_data";
		String simReport = "simulation";
		simFileToWriteCSV = Utils.createFile(simFileToWriteCSV, "csv");
		diffFileToWriteCSV = Utils.createFile(diffFileToWriteCSV, "csv");
		envFileToWriteCSV = Utils.createFile(envFileToWriteCSV, "csv");
		simReport = Utils.createFile(simReport, "rep");
		executionLog = new StringBuilder();
		
		int loop = 0;
		boolean firstLoop = true;
		while (t.get(t.size() - 1) < tend) {

			List<Double> propensities = new ArrayList<>();
			
			double prop_sum = 0;
			
			for(String enzymeName : enzymeNames) {
				
				List<String> reactants = enzymeByReactants.get(enzymeName);
				//Calculate Reaction Rate
				int totalReactantLength = 0;
				for(String reactant : reactants) {
					totalReactantLength += reactant.length();
				}
				double reactionRate = calculateReactionRate(totalReactantLength, 
						enzymeByActivationEnergy.get(enzymeName), 
						absoluteTemperature + temperature);
//				System.out.println(enzymeName + " reactionRate: " + reactionRate);
				double prop = reactionRate;
				
				if(reactants.size() > 0 ) {
					double reactantCountMultiple = 1;
					for(String reactant : reactants) {
						List<Integer> reactantCountList = cytoplasmMolCountMap.get(reactant);
						int reactantCount = 0;
						if(reactantCountList != null)
							reactantCount = reactantCountList.get(reactantCountList.size() - 1);
						reactantCountMultiple *= reactantCount;
//						System.out.println("enzymeName: " + enzymeName + " prop: " + prop + " reactantCount: " + reactantCount + " reactantCountMultiple: " + reactantCountMultiple);
					}					
					double power = 1/(double)reactants.size();
					prop *= Math.pow(reactantCountMultiple, power);
				} else {
					prop = 0;
				}
				
				List<Integer> enzymeCountList = cytoplasmMolCountMap.get(enzymeName);
				prop *= enzymeCountList.get(enzymeCountList.size() - 1);
				propensities.add(prop);
				prop_sum += prop;
			}
			
//			System.out.println("propensities: " + propensities);
			if (prop_sum == 0) {
				System.out.println("prop_sum: " + prop_sum + " breaking! propensities: " + propensities);
				break;
			}

			double propsSums[] = new double[enzymeNames.size()];

			double sum = 0.0;
			int i = 0;
			for (double prop : propensities) {
				sum += prop;
				propsSums[i] = sum;
				i++;
			}
//			System.out.println("prop_sum: " + prop_sum);
			double lambda = 1 / prop_sum;
			double tau = generator.nextExponential(Math.abs(lambda));
			double timeToAdd = t.get(t.size() - 1) + tau;
			t.add(timeToAdd);

		    double rand = new Random().nextDouble();
			
			double propValueToCompare = rand * prop_sum;

			int enzymeToExecute = 0;			
			if (propValueToCompare > propsSums[0]) {
				for(int e = 1; e < enzymeNames.size(); e++) {
					if ((propValueToCompare > propsSums[e - 1]) && (propValueToCompare <= propsSums[e])) {
						enzymeToExecute = e;
						break;
					}
				}
			}
			
			String executingEnzyme = enzymeNames.get(enzymeToExecute);
//			System.out.println("executingEnzyme: " + executingEnzyme);
			if(metabolicSubsystem)
				enzymeByNameMap.get(executingEnzyme).run(executionLog, maxSteps);
			
			Map<String, Integer> molCountMap = cyt.getAllMolecules();
			for(String molecule : cytoplasmMolCountMap.keySet()) {
				List<Integer> molCountList =  cytoplasmMolCountMap.get(molecule);
				if (genomicSubsystem && (enzymeNames.contains(molecule) 
						|| enzymeByNameCToE.keySet().contains(molecule) 
						|| enzymeByNameEToC.keySet().contains(molecule))) {
					//Update Enzyme concentration
					Integer executingEnzymeCount = molCountList.get(molCountList.size() - 1);
					double[] y = new double[] { executingEnzymeCount };
					
					List<Double> enzymeTimeline = timeByEnzyme.get(molecule);
					double tauForEnzyme = generator.nextExponential(lambda/(executingEnzymeCount*enzymeTimeMultiple));
					double timeToAddForEnzyme = enzymeTimeline.get(enzymeTimeline.size() - 1) + tauForEnzyme;
					enzymeTimeline.add(timeToAddForEnzyme);
					int newMolCount = executingEnzymeCount;
						dp853.integrate(differentialEqMap.get(molecule), 0.0, y, timeToAddForEnzyme, y);
						newMolCount = (int) Math.round(y[0]);
					if(GPUtils.getRandomInt(0, 100) == 1 && GPUtils.getRandomInt(0, 2) == 1){
						dp853.integrate(differentialDepressionEqMap.get(molecule), 0.0, y, timeToAddForEnzyme, y);
						newMolCount -= (int) Math.round(y[0]) - executingEnzymeCount;
					}
					if(newMolCount <= 1) newMolCount = 2;
					//Update temperature based on ribozyme creation and degradation.
					if(newMolCount != executingEnzymeCount)
						updateTempForRibozyme(executingEnzymeCount, newMolCount, molecule);
					molCountList.add(newMolCount);
					molCountMap.put(molecule, newMolCount);
				} else {
					molCountList.add(molCountMap.get(molecule));
				}
			}
			
			//Update external molecule
			Map<String, Integer> envMolCountMap = ecm.getAllMolecules();
			environmentMolCountMap.get("chho").add(envMolCountMap.get("chho"));
			environmentMolCountMap.get("hho").add(envMolCountMap.get("hho"));
			environmentMolCountMap.get("coo").add(envMolCountMap.get("coo"));
			environmentMolCountMap.get("chn").add(envMolCountMap.get("chn"));
			environmentMolCountMap.get("cchnn").add(envMolCountMap.get("cchnn"));
			environmentMolCountMap.get("ccohnn").add(envMolCountMap.get("ccohnn"));
			environmentMolCountMap.get("cconn").add(envMolCountMap.get("cconn"));
			
			if(metabolicSubsystem)
				calculateReactEnergy(enzymeByActivationEnergy.get(executingEnzyme), 
						enzymeByReactantEnergy.get(executingEnzyme), 
						enzymeByProductEnergy.get(executingEnzyme));
			temp.add(temperature);
			
			if(transportSubsystem)
				diffuseHeat(timeToAdd);
			performPassiveDiffusion(timeToAdd);
			if(transportSubsystem && GPUtils.getRandomInt(1, 100) == 1) 
				performActiveDiffusion(timeToAdd);
			volume.add(calculateVolume());
			
			if(loop > 0 && loop % 200 == 0) {
				System.out.println("Loop: " + loop);
				System.out.println("t.get(t.size() - 1): " + t.get(t.size() - 1));
				writeToFile(simFileToWriteCSV, diffFileToWriteCSV, envFileToWriteCSV, firstLoop);
				Utils.writeToFile(simReport, executionLog.toString());
				executionLog = new StringBuilder();
				if(firstLoop) firstLoop = false;
			}
			
			loop++;
		}
		
		writeToFile(simFileToWriteCSV, diffFileToWriteCSV, envFileToWriteCSV, firstLoop);
		Utils.writeToFile(simReport, executionLog.toString());
		System.out.println("Loop exited t.get(t.size() - 1): " + t.get(t.size() - 1));
				
	}

	protected void updateTempForRibozyme(int molCount, int newMolCount, String molecule) {
		String gene = "";
		if(molecule.startsWith("E")) {
			gene = enzymeByNameMap.get(molecule).toGene().replaceAll("\\s","");
		} else if (molecule.startsWith("T_E")) {			
			gene = enzymeByNameEToC.get(molecule).toGene().replaceAll("\\s","");
		} else if (molecule.startsWith("T_C")) {
			gene = enzymeByNameCToE.get(molecule).toGene().replaceAll("\\s","");
		}
		double internalEnergy = bondEnergy.getBondEnergy("n-c")*(gene.length() - 1);
		double deltaT = internalEnergy/(specificHeat*massOfWater);
//		Update temperature only when Ribozyme breaks down.
		if(newMolCount < molCount ) {
			temperature += deltaT*(molCount - newMolCount);			
		}
	}

	protected void performPassiveDiffusion(double timeToAdd) {
		for(Atoms atom : Atoms.values() ) { 
			diffuseMolecule(timeToAdd, atom.name(), false);

		}
	}
	protected void performActiveDiffusion(double timeToAdd) {
		
		Map<String, Boolean> transporterNameFlagMap = new HashMap<String, Boolean>();
		
		for(String enzyme: enzymeByNameCToE.keySet())
			transporterNameFlagMap.put(enzyme, true);
		for(String enzyme: enzymeByNameEToC.keySet())
			transporterNameFlagMap.put(enzyme, false);
		
		performActiveDiffusion(timeToAdd, transporterNameFlagMap);
	}
	protected void performActiveDiffusion(double timeToAdd, Map<String, Boolean> transporterNameFlagMap) {
		List<String> enzymes = new ArrayList<>(transporterNameFlagMap.keySet());
		List<Double> propensities = new ArrayList<>();		
		double prop_sum = 0;

		for(String enzymeName : enzymes) {
			boolean cToE = transporterNameFlagMap.get(enzymeName);
			List<String> reactants = enzymeByReactants.get(enzymeName);
			String mol = reactants.get(0);
			double prop = atomDiffusionRateMap.get(mol);
			
			List<Integer> reactantCountList = null;
			if(cToE)
				reactantCountList = cytoplasmMolCountMap.get(mol);
			else 
				reactantCountList = environmentMolCountMap.get(mol);
			int reactantCount = 0;
			if(reactantCountList != null)
				reactantCount = reactantCountList.get(reactantCountList.size() - 1);
			prop *= reactantCount;
			
			List<Integer> enzymeCountList = cytoplasmMolCountMap.get(enzymeName);
			prop *= enzymeCountList.get(enzymeCountList.size() - 1);
			
			propensities.add(prop);
			prop_sum += prop;
		}
		
		if (prop_sum == 0) {
			System.out.println("prop_sum: " + prop_sum + " breaking! propensities: " + propensities);
			return;
		}

		double propsSums[] = new double[enzymes.size()];

		double sum = 0.0;
		int i = 0;
		for (double prop : propensities) {
			sum += prop;
			propsSums[i] = sum;
			i++;
		}

		double rand = new Random().nextDouble();
		double propValueToCompare = rand * prop_sum;

		int enzymeToExecute = 0;			
		if (propValueToCompare > propsSums[0]) {
			for(int e = 1; e < enzymes.size(); e++) {
				if ((propValueToCompare > propsSums[e - 1]) && (propValueToCompare <= propsSums[e])) {
					enzymeToExecute = e;
					break;
				}
			}
		}
		String enzymeName = enzymes.get(enzymeToExecute);
		String mol = enzymeByReactants.get(enzymeName).get(0);
		boolean cToE = transporterNameFlagMap.get(enzymeName);

		if(cToE) {
			enzymeByNameCToE.get(enzymeName).run(executionLog, maxSteps);
			int ecmCount = ecm.getAllMolecules().get(mol);
			//TODO Put the transported molecule back into the environment. Uncomment to enable no change in environment
			if(ecmCount > 0)
				ecm.getAllMolecules().put(mol, ecmCount - 1);
			
		} else {
			enzymeByNameEToC.get(enzymeName).run(executionLog, maxSteps);			
			//TODO Put the transported molecule back into the environment. Uncomment to enable no change in environment
			ecm.getAllMolecules().put(mol, ecm.getAllMolecules().get(mol) + 1);
		}
	}

	protected void diffuseMolecule(double timeToAdd, String mol, boolean executeEnzyme) {
		List<Integer> envCountList = environmentMolCountMap.get(mol);
		List<Integer> cytCountList = cytoplasmMolCountMap.get(mol);
		
		int output = ecm.getAllMolecules().get(mol);
		int input = cyt.getAllMolecules().get(mol);
		
		if(transportSubsystem) {
			int more = output;
			int less = input;
			
			boolean flipped = false;
			if(more < less) {
				int temp = more;
				more = less;
				less = temp;
				flipped = true;
			}
			
			FirstOrderDifferentialEquations ode = new DiffusionODE(atomDiffusionRateMap.get(mol), more);
			
			double[] y = new double[] { less }; // initial state
			dp853.integrate(ode, 0.0, y, timeToAdd, y); // now y contains final state at time t=16.0
			int newLess = (int)Math.floor(y[0]);
			more = more - (newLess - less);
			if(flipped) {
				input = more;
			} else {
				input = newLess;
			}
		}
		
		envCountList.add(output);
		cytCountList.add(input);
		cyt.getAllMolecules().put(mol, input);
		ecm.getAllMolecules().put(mol, output);
	}

	private int getExponentForNumber(double number)
	{
	    String numberAsString = String.format("%.16e", number);
	    return Integer.parseInt(numberAsString.substring(numberAsString.indexOf('e') + 1));
	}
	
	protected void diffuseHeat(double timeToAdd) {
		double factorToMult = 1;
		if(Math.abs(factorToMult) > 0) {
			int factor = getExponentForNumber(temperature);
			String factorStr = "1.0E" + (-1 * factor);
			factorToMult = Double.parseDouble(factorStr);
		}
		double diffTemp = temperature * factorToMult;
		
		double more = diffTemp;
		double less = 0;
		
		if(more < less) {
			double temp = more;
			more = less;
			less = temp;
		}
		
		FirstOrderDifferentialEquations ode = new DiffusionODE(tempDiffusionRate, more );
		
		double[] y = new double[] { less }; // initial state
		dp853.integrate(ode, 0.0, y, timeToAdd, y); // now y contains final state at time t=16.0
		double newTemp = y[0];
		temperature = newTemp / factorToMult;
	}
	
	protected double calculateVolume() {
		return volumeControl.calculateVol(cyt.getAllMolecules());
	}
	
	private StringBuilder writeToFile(String simFileToWrite, 
			String diffFileToWrite, 
			String envFileToWrite, 
			boolean firstLoop) throws IOException {
		StringBuilder sbCSV = new StringBuilder();
		StringBuilder diffSbCSV = new StringBuilder();
		StringBuilder envSbCSV = new StringBuilder();
		Set<String> molSet = cytoplasmMolCountMap.keySet();
		if(firstLoop) {
			sbCSV.append("t,temp,volume,");
			for(String molecule : molSet) {
				sbCSV.append(molecule + ",");
			}
			sbCSV.append("\n");
			
			diffSbCSV.append("t,");
			for(Atoms atom : Atoms.values() ) { 
				diffSbCSV.append(atom.name() + "_cyt,");
				diffSbCSV.append(atom.name() + "_env,");
			}
			diffSbCSV.append("\n");

			envSbCSV.append("t,");
			envSbCSV.append("chho" + "_cyt,");
			envSbCSV.append("chho" + "_env,");
			envSbCSV.append("coo" + "_cyt,");
			envSbCSV.append("coo" + "_env,");
			envSbCSV.append("chn" + "_cyt,");
			envSbCSV.append("chn" + "_env,");
			envSbCSV.append("hho" + "_cyt,");
			envSbCSV.append("hho" + "_env,");
			envSbCSV.append("cchnn" + "_cyt,");
			envSbCSV.append("cchnn" + "_env,");
			envSbCSV.append("ccohnn" + "_cyt,");
			envSbCSV.append("ccohnn" + "_env,");
			envSbCSV.append("cconn" + "_cyt,");
			envSbCSV.append("cconn" + "_env,");
			envSbCSV.append("\n");
			
		}
		int i = 0;
		if(!firstLoop) {
			i = 1;
		}
		for(; i < t.size(); i++){			
			sbCSV.append(t.get(i) + ",");
			diffSbCSV.append(t.get(i) + ",");
			envSbCSV.append(t.get(i) + ",");
			
			sbCSV.append(temp.get(i) + ",");
			sbCSV.append(volume.get(i) + ",");
			
			for(String molecule : molSet) {
				sbCSV.append(cytoplasmMolCountMap.get(molecule).get(i) + ",");
			}
			sbCSV.append("\n");
			
			for(Atoms atom : Atoms.values() ) { 
				diffSbCSV.append(cytoplasmMolCountMap.get(atom.name()).get(i) + ",");
				diffSbCSV.append(environmentMolCountMap.get(atom.name()).get(i) + ",");
			}			
			diffSbCSV.append("\n");

			envSbCSV.append(cytoplasmMolCountMap.get("chho").get(i) + ",");
			envSbCSV.append(environmentMolCountMap.get("chho").get(i) + ",");
			envSbCSV.append(cytoplasmMolCountMap.get("coo").get(i) + ",");
			envSbCSV.append(environmentMolCountMap.get("coo").get(i) + ",");
			envSbCSV.append(cytoplasmMolCountMap.get("chn").get(i) + ",");
			envSbCSV.append(environmentMolCountMap.get("chn").get(i) + ",");
			envSbCSV.append(cytoplasmMolCountMap.get("hho").get(i) + ",");
			envSbCSV.append(environmentMolCountMap.get("hho").get(i) + ",");
			envSbCSV.append(cytoplasmMolCountMap.get("cchnn").get(i) + ",");
			envSbCSV.append(environmentMolCountMap.get("cchnn").get(i) + ",");
			envSbCSV.append(cytoplasmMolCountMap.get("ccohnn").get(i) + ",");
			envSbCSV.append(environmentMolCountMap.get("ccohnn").get(i) + ",");
			envSbCSV.append(cytoplasmMolCountMap.get("cconn").get(i) + ",");
			envSbCSV.append(environmentMolCountMap.get("cconn").get(i) + ",");
			envSbCSV.append("\n");

			
			if(i % 50 == 0) {
				Utils.writeToFile(simFileToWrite, sbCSV.toString());
				Utils.writeToFile(diffFileToWrite, diffSbCSV.toString());
				Utils.writeToFile(envFileToWrite, envSbCSV.toString());
				sbCSV = new StringBuilder();
				diffSbCSV = new StringBuilder();
				envSbCSV = new StringBuilder();
			}

		}
				
		Utils.writeToFile(simFileToWrite, sbCSV.toString());
		Utils.writeToFile(diffFileToWrite, diffSbCSV.toString());
		
		//Clean up
		int lastIndex = t.size();
		int indexBeforeLast = t.size() - 1;
		t = t.subList(indexBeforeLast, lastIndex);
		temp = temp.subList(indexBeforeLast, lastIndex);
		volume = volume.subList(indexBeforeLast, lastIndex);
		for(String molecule : molSet) {
			List<Integer> molCountList = cytoplasmMolCountMap.get(molecule).subList(indexBeforeLast, lastIndex);
			cytoplasmMolCountMap.put(molecule, molCountList);
		}
		
		Set<String> envMolSet = environmentMolCountMap.keySet();		
		for(String molecule : envMolSet) {
			List<Integer> molCountList = environmentMolCountMap.get(molecule).subList(indexBeforeLast, lastIndex);
			environmentMolCountMap.put(molecule, molCountList);
		}
		//Clean up complete
	
		return sbCSV;
	}
	
}
