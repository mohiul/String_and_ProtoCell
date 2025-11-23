package main;

import java.io.FileInputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Properties;
import java.util.Set;

import gp.GeneticProgramming;

public class Main {

	public static String printPropsReturnTestCase(String propFile, StringBuilder sb) throws IOException {

		Properties props = new Properties();
		FileInputStream in = new FileInputStream(propFile);
		props.load(in);
		in.close();

		Set<String> keys = props.stringPropertyNames();
		for (String key : keys) {
			System.out.println(key + " : " + props.getProperty(key));
			sb.append(key + " : " + props.getProperty(key) + "\n");
		}
		return props.getProperty("testCase") + "_" + props.getProperty("fileExtension");
	}

	public static void main(String[] args) throws IOException {
		String prop = "input.properties";
		int execution = 1;
		if (args.length > 0) {
			prop = new String(args[0]);
		}
		if (args.length > 1) {
			execution = Integer.parseInt(args[1]);
		}

		StringBuilder sb = new StringBuilder();
		System.out.println("Executing properties: " + prop);
		sb.append("Executing properties: " + prop + "\n");
		String testCase = printPropsReturnTestCase(prop, sb);

		DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy_MM_dd_HH");
		LocalDateTime now = LocalDateTime.now();

		String fileName = testCase + "_" + dtf.format(now) + "_ex_" + execution + ".txt";
		sb.append("\nReporting to " + fileName + "\n\n");
		
		GeneticProgramming gp = new GeneticProgramming(prop, sb, execution);
		try {
			gp.run(fileName);
		} catch (Throwable e) {
			e.printStackTrace();			
		} finally {
			gp.writeToFile(fileName);
			gp.writePopulationToFile(fileName);
		}

	}

}
