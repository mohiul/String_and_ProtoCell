import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import string4.Enzyme;
import string4.Ribosome;

public class GenerateGenome {
	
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
			"AAUAGACCGCGGUCGGGC",
			"AGGAAGCCACAAGGCUUC",
			"AUGAUCUAUCAAUCGUGU",
			"GCGAUUAAUCCGAGUGAG",
			"UCGGUCCGCCGCAGUGGU",
			"CUUCCGACCUGCUGAAAC",
			"CGUUUUGGACGUUGCGUG",
			"UCAACACGCGCUCCCAGC"};
//			"UAUUAGGACGUAGGUGCU",
//			"UUUUGUCGCGGGUGCAGC",
//			"GUGAAGGGGAAAGGAGUG"};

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
			"CGCAU",
			"GCACACGA",
			"CCAGAGAGACGUUUAGA",
			"GUAAUGCAAGAUGA",
			"UCCACUUGGGU",
			"AUCACUCCGAAGCGCG",
			"AGGUGGGACACAU",
			"UGUGACAG"};	
	
//	static String[] transporters = {"T-C-E-chho", "T-C-E-chn", "T-C-E-coo", "T-C-E-hho", 
//			"T-E-C-chho", "T-E-C-chn", "T-E-C-coo", "T-E-C-hho"};
	static String[] transporters = {"T-C-E-cchnn", "T-C-E-ccohnn", "T-C-E-cconn",
			"T-E-C-cchnn", "T-E-C-ccohnn", "T-E-C-cconn"};

	public static void main(String[] args) throws IOException {
		String jsonString = Files.readString(Paths.get("cellConfig/config.json"));
		ObjectMapper objectMapper = new ObjectMapper();
		JsonNode cellJsonNode = objectMapper.readTree(jsonString).get("cell");
		
//		System.out.println(cellJsonNode);
		
		List<Map<String, JsonNode>> enzymeList = objectMapper.convertValue(cellJsonNode.get("enzymes"), 
				new TypeReference<List<Map<String, JsonNode>>>(){});
		
		String genome = "";
		
		int p = 0;
		for(Map<String, JsonNode> enzymeConfig : enzymeList) {
//			System.out.println(enzymeConfig);
			String enzymeName = enzymeConfig.get("program").asText();
			Enzyme enzyme = loadEnzymeFromFile(enzymeName);
//			System.out.println(enzyme.toGene());
			
			genome += junks[p] + promoters[p++] + start + enzyme.toGene() + stop;
		}

		for(String transporter : transporters) {
			Enzyme enzyme = loadEnzymeFromFile(transporter);
//			System.out.println(enzyme.toGene());
			genome += junks[p] + promoters[p++] + start + enzyme.toGene() + stop;
		}
		
		genome = genome.replaceAll("\\s","");
		System.out.println("genome: " + genome);
		System.out.println("Process genome");
		processGenome(genome);
	}
	
	private static void processGenome(String genome) {
		String genomeToBreak = genome;
		int enzymeCount = 1;
		for(String promoter : promoters) {
			System.out.println("genomeToBreak: " + genomeToBreak);
			int indx = genomeToBreak.indexOf(promoter + start);
			int startIndx = indx + promoter.length() + start.length();
			int stopIndx = genomeToBreak.indexOf(stop);
			
			System.out.println("promoter: " + promoter);
			System.out.println("startIndx: " + startIndx);
			System.out.println("stopIndx: " + stopIndx);
			
			String gene = genomeToBreak.substring(startIndx, stopIndx);
			
			Ribosome rib = new Ribosome(gene);
			rib.transcribe();
			System.out.println("E" + enzymeCount++ + "\n" + rib.showCode() + "\n");
			
			if(genomeToBreak.length() > 0)
				genomeToBreak = genomeToBreak.substring(stopIndx + stop.length());
		}
	}

	private static Enzyme loadEnzymeFromFile(String enzymeName) throws FileNotFoundException {
		String codeFileName = "strProgs/" + enzymeName + ".str";
		File codeFile = new File(codeFileName);
		Enzyme enzyme = null;
		if (!codeFile.exists())
		    System.out.println("Could not open " + codeFileName + "\n");
		else
		{
		    Scanner codeScanner = new Scanner(codeFile);
		    String code = codeScanner
		    		.useDelimiter("")
		    		.tokens()
		    		.reduce("", String::concat);
		    codeScanner.close();
		    enzyme = new Enzyme(enzymeName, code, null, null);
		}
		return enzyme;
	}
	
}
