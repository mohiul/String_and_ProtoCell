package string4;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

import gp.Individual;
import gp.IndividualFactory;
import gp.Mutation;
import util.GPUtils;
import util.Utils;

import java.io.BufferedReader;

public class String4 {
	
	public static void main3(String[] args) throws IOException {
		String gene = "ACGUCAUGAAGCUAAAAAAUUACAUCCAU";
		String target = "shiftl 7 o";

		System.out.print(gene + " & ");
		Ribosome rib = new Ribosome(gene);
		rib.transcribe();
		String prog = rib.showCodeAsString();
		System.out.print(prog + " & ");
		System.out.print(Utils.levenshteinDistance(target, prog) + " & ");
		
		for(int i = 0; i < 10; i++) {
			gene = applyMutation(gene);
			System.out.print(gene + " & ");
			rib = new Ribosome(gene);
			rib.transcribe();
			prog = rib.showCodeAsString();
			System.out.print(prog + " & ");
			System.out.print(Utils.levenshteinDistance(target, prog) + " & ");
		}
	}
	
	public static String applyMutation(String genome) {
		Mutation mutation = new Mutation();
		genome = mutation.pointMutation(genome);
		return genome;
	}
	
	public static void main(String[] args) throws IOException {
	    if (args.length > 0)
	    {
	    	String fileName = new String(args[0]);
	        String repName = fileName + ".rep";
	        System.out.println("Report file: '" + repName + "'.\n");
	        FileWriter reportWriter = new FileWriter(repName);

			Cytoplasm cyt = new Cytoplasm();
			Cytoplasm ecm = new Cytoplasm();

			Cell c = new Cell(cyt, ecm);
			StringBuilder sb = new StringBuilder();
	        c.readTestFile(sb, fileName);
			if (sb != null ) sb.append("\nExecution:\n");
	        c.run(sb);
			reportWriter.append(sb);
	        reportWriter.close();
	    }
		else {
			System.out.println("No file name argument.");
		}
	}

	public static void main1(String[] args) throws IOException {
	    if (args.length > 0)
	    {
	    	String fileName = new String(args[0]);
	        String repName = fileName + ".rep";
	        System.out.println("Report file: '" + repName + "'.\n");
	        FileWriter reportWriter = new FileWriter(repName);

			Cytoplasm cyt = new Cytoplasm();
			Cytoplasm ecm = new Cytoplasm();

			Cell c = new Cell(cyt, ecm);

			ecm.put(new Molecule("chho"), 10);
			cyt.put(new Molecule("n"), 10);
			cyt.put(new Molecule("o"), 10);
			cyt.put(new Molecule("p"), 1);
			cyt.put(new Molecule("oso"), 1);
			c.maxCycles = 2;

//			Ribosome rib = new Ribosome("CCCCUUUUAUUACCGACCCUGUGUGUGUAAGCUUCUUACGUCAUGAAGCUAAAAAAUUACGCUCCCACGUCAUGAAGCUUUAAAAUUACCUGCCCGAUCGAUCAAGCUAAAAAAAGCUAUUAA");
			Ribosome rib = new Ribosome("GGAAACGUAAGCUAAAAAAUUACAUCUUUCCCACGUCAUGAAGCUAAAAA");
			rib.transcribe();
			System.out.println(rib.showCode() + "\n");

			c.enzymes.add(new Enzyme("trans-2", rib.getCode(), cyt, ecm));

			StringBuilder sb = new StringBuilder("\nExecution:\n");
			c.run(sb);
			reportWriter.append(sb);
	        reportWriter.close();

		}
		else
			System.out.println("No file name argument.");

	}

	public static void main0(String[] args) throws IOException {
	    if (args.length > 0)
	    {
	    	String fileName = new String(args[0]);
	    	String targetPhenotype = new String(args[1]);
	        FileWriter reportWriter = new FileWriter("distances.out");
//	        FileWriter csvWriter = new FileWriter("vre.csv");
	        
	        FileReader inFile = new  FileReader(fileName);
	        BufferedReader inStream = new BufferedReader(inFile);
	        String inString;
//	        csvWriter.append("Genotype,Fitness,Phenotype\n");
	        while ((inString = inStream.readLine()) != null) {
	        	System.out.println(inString);	        	
				Ribosome rib = new Ribosome(inString);
				rib.transcribe();
				String stringCode = rib.showCodeAsString();
				int distance = Utils.levenshteinDistance(stringCode, targetPhenotype);
				System.out.println(stringCode + ", " + distance + "\n");
				reportWriter.append(stringCode + ", "+ distance + "\n");
				
				String geneSeparated = "";
				for(int i = 0; i < inString.length(); i++) {
					geneSeparated += inString.charAt(i);
					if(i < inString.length() - 1)
						geneSeparated += " ";
				}
				
//				csvWriter.append("\"" + geneSeparated + "\"," + distance + ",\"" + stringCode + "\"\n");
	        }
	        inStream.close();
	        reportWriter.close();
//	        csvWriter.close();
		}
		else
			System.out.println("No file name argument.");

	}

	public static void main2(String[] args) throws IOException {
	    if (args.length > 0)
	    {
	    	int length = Integer.parseInt(args[0]);
	    	int quantity = Integer.parseInt(args[1]);
	    	
			for (int p = 0; p < quantity;) {
				String genome = "";
				for (int loc = 0; loc != length; ++loc) {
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
				Ribosome rib = new Ribosome(genome);
				rib.transcribe();
				String stringCode = rib.showCodeAsString();
				if(stringCode.length() > 0) {
					System.out.println(stringCode);
					p++;
				}
			}
	    }
	}
}
