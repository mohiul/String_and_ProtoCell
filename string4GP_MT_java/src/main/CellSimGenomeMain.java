package main;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import gp.Mutation;
import sim.CellSimulationGenome;

public class CellSimGenomeMain {
	
	static int MUTATION_STEPS = 20;

	public static void main(String[] args) throws IOException {
		String jsonString = Files.readString(Paths.get("cellConfig/configGenome.json"));
//		String jsonString = Files.readString(Paths.get("cellConfig/configGenome-0-env.json"));
//		String jsonString = Files.readString(Paths.get("cellConfig/configGenome-min.json"));
//		String jsonString = Files.readString(Paths.get("cellConfig/configGenome-mutate.json"));
		ObjectMapper objectMapper = new ObjectMapper();
		JsonNode cellJsonNode = objectMapper.readTree(jsonString).get("cell");
		
		System.out.println(cellJsonNode);
		String genome = cellJsonNode.get("genome").asText();
//		genome = applyMutation(genome);
		CellSimulationGenome cellSimulation = new CellSimulationGenome(cellJsonNode, genome);
		cellSimulation.simulate();
		
	}
	
	public static String applyMutation(String genome) {
		int mutationSteps = 0;
		Mutation mutation = new Mutation();
		while(mutationSteps < MUTATION_STEPS) {
//			int random = GPUtils.getRandomInt(0, 100);
//			if(random >= 0 && random < 70) {
				genome = mutation.pointMutation(genome);
//			} else if(random >= 70 && random < 86) {
//				genome = mutation.insertion(genome);
//			} else if(random >= 86 && random < 100) {
//				genome = mutation.deletion(genome);				
//			}
			mutationSteps++;
		}
		return genome;
	}

}
