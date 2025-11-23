package report;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FilenameFilter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ConvertReport {

	public static void main(String[] args) throws FileNotFoundException, IOException {
		List<String> problems = new ArrayList<String>();
//		problems.add("transformer");
//		problems.add("transporter");
		problems.add("replicator");
//		problems.add("translator");
//		problems.add("replicator2_c20_m80");
//		problems.add("slurm");
//		problems.add("translator_c0_m100");
//		problems.add("translator_c20_m80");
//		problems.add("translator_c50_m50");
//		problems.add("translator_c80_m20");
//		problems.add("translator_c100_m0");

		List<String[]> solnTypes = new ArrayList<String[]>();
//		solnTypes.add(new String [] {"\\graham\\results_21_09_29\\pop2k\\replicator", "", "fitness"});
//		solnTypes.add(new String [] {"\\results_21_09_17\\replicator\\pop2k", "", "fitness"});
//		solnTypes.add(new String [] {"\\xoverRatio\\c80_m20", "", "fitness"});
//		solnTypes.add(new String [] {"\\results_2022_06_17\\out\\1", "", "fitness"});
//		solnTypes.add(new String [] {"\\results_2022_06_17\\out\\2", "", "fitness"});
//		solnTypes.add(new String [] {"\\results_2022_06_17\\out\\3", "", "fitness"});
		solnTypes.add(new String [] {"\\results_2022_09_04\\replicator", "", "fitness"});
		
//		solnTypes.add(new String [] {"\\results_2021_11_02\\1", "", "timeForCompleteExec"});
//		solnTypes.add(new String [] {"\\results_mt_21_11_03", "", "timeForCompleteExec"});
//		solnTypes.add(new String [] {"\\results_2021_11_02\\16", "", "timeForCompleteExec"});
//		solnTypes.add(new String [] {"\\results_2021_11_02\\32", "", "timeForCompleteExec"});
//		solnTypes.add(new String [] {"\\results_2021_11_02\\64", "", "timeForCompleteExec"});
		
		for(String problem : problems){
			for(String[] solnType : solnTypes){
				writeToFile(problem, solnType[0], solnType[1], solnType[2]);
			}
		}
	}

	private static void writeToFile(String problem, String dirName, String solnType, String strPattern) throws FileNotFoundException, IOException {
		String dirPath = "C:\\Users\\mohiu\\PhdResearch\\Protocell\\resultString4" + dirName;
		
		File dir = new File(dirPath);
		File [] files = dir.listFiles(new FilenameFilter() {
		    @Override
		    public boolean accept(File dir, String name) {
		        return name.startsWith(problem + solnType);
		    }
		});
		BufferedWriter writer = Files.newBufferedWriter(Paths.get(dirPath + "/" + problem + solnType));
		for (File file : files) {
			try (BufferedReader br = new BufferedReader(new FileReader(file))) {
			    String line;
			    boolean first = true;
//			    String numPattern = "([0-9]+).([0-9]+)([eE][-+]?[0-9]+)?";
//			    String numPattern = "([0-9]+)$";
			    String numPattern = "([0-9]+)";
			    while ((line = br.readLine()) != null) {
			    	Pattern p = Pattern.compile(strPattern + ": " + numPattern);
			    	Matcher m = p.matcher(line);
			    	if (m.find()){
				    	Pattern p1 = Pattern.compile(numPattern);
				    	Matcher m1 = p1.matcher(m.group(0));
				    	if (m1.find()){
				    		if(!first){
				    			writer.write("\t");
				    		} else {
				    			first = false;
				    		}
				    		writer.write(m1.group(0));
				    	}
			    	}
			    }
			}
    		writer.write("\n");
		}
		writer.close();
	}
}
