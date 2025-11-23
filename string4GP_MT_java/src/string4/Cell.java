package string4;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

public class Cell {

    /** The last token read from a test file. */
    private String token;

    /** Molecules within the cell. */
    public Cytoplasm cyt;

    /** Molecules in the cell's environment. */
    public Cytoplasm ecm;

    /** Enzymes active within the cell. */
    public List<Enzyme> enzymes;

    /** Number of times to execute all enzymes. */
    public int maxCycles;

    /** Number of steps to allow before aborting enzyme, */
    protected int maxSteps;

    /** Cell constructor. */
    public Cell(Cytoplasm cyt, Cytoplasm ecm) {
    	this.cyt = cyt;
    	this.ecm = ecm;
    	maxCycles = 100;
    	maxSteps = 1000;
    	enzymes = new ArrayList<Enzyme>();
    }

    /** Set token to the next String in the input file. */
    void next(Scanner s)
    {
        if (s.hasNext())
            token = s.next();
    }

    /** Check that the String contains only digits. */
    boolean isNumeric(String s)
    {
        boolean num = true;
        for (char c : s.toCharArray())
            if (c < '0' || c > '9')
            {
                num = false;
                break;
            }
        return num;
    }

    /** Return the value of a decimal String. */
    int getValue(String s)
    {
        int value = 0;
        for (char c : s.toCharArray())
            value = 10 * value + (c - '0');
        return value;
    }

    /** Check that a String contains only CHNOPS atoms. */
    boolean isMolecule(String s)
    {
        boolean mol = true;
        for (char c : s.toCharArray())
        {
            boolean atom = false;
            for (int i = 0; i < Molecule.NUM_ATOMS; ++i)
                if (c == Molecule.ATOMS[i])
                {
                    atom = true;
                    break;
                }
            if (!atom)
            {
                mol = false;
                break;
            }
        }
        return mol;
    }

    /** Read a test file that defines contents of the ECM and cytoplasm,
        and the enzymes to be executed. 
     * @throws FileNotFoundException */
    public void readTestFile(StringBuilder sb, String fileName) throws FileNotFoundException
    {
        cyt = new Cytoplasm();
        ecm = new Cytoplasm();
        fileName += ".test";
        if (sb != null ) if (sb != null ) sb.append( "Processing: '" + fileName + "'.\n");
        File file = new File(fileName);
        if (!file.exists())
        {
            System.out.println("Unable to open file '" + fileName + "'.\n");
            return;
        }
        Scanner scanner = new Scanner(file);

        next(scanner);
        boolean noEnd = true;
        while (scanner.hasNext())
        {
            if (token.equals("#ecm") || token.equals("#cyt") || token.equals("#len") || token.equals("#enz"))
            {
                String dir = token;
                next(scanner);
                int num;
                while (scanner.hasNext() && token.charAt(0) != '#')
                {
                    if (isNumeric(token))
                    {
                        num = getValue(token);
                        next(scanner);
                    }
                    else
                        num = 1;
                    if (dir.equals("#ecm"))
                    {
                        if (isMolecule(token))
                        {
                            ecm.put(new Molecule(token), num);
                            if (sb != null ) sb.append( "ECM: " + num + " * " + token + "\n");
                        }
                        else
                            System.out.println("Illegal molecule: '" + token + "'.\n");
                        next(scanner);
                    }
                    else if (dir.equals("#cyt"))
                    {
                        if (isMolecule(token))
                        {
                            cyt.put(new Molecule(token), num);
                            if (sb != null ) sb.append( "CYT: " + num + " * " + token + "\n");
                        }
                        else
                            System.out.println("Illegal molecule: '" + token + "'.\n");
                        next(scanner);
                    }
                    else if (dir.equals("#len"))
                    {
                        maxCycles = num;
                        if (sb != null ) sb.append( num + " cycles.\n" );
                    }
                    else if (dir.equals("#enz"))
                    {
                        if (sb != null ) sb.append( "Enzyme: " + num + " * " + token + "\n");
                        String codeFileName = token + ".str";
                        File codeFile = new File(codeFileName);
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
                            for (int n = 0; n < num; ++n)
                                enzymes.add(new Enzyme(token, code, cyt, ecm));
                        }
                        next(scanner);
                    }
                }
            }
            else if (token.equals("#end"))
            {
                noEnd = false;
                break;
            }
            else
            {
                System.out.println("Unexpected symbol: '" + token + "'.\n");
                break;
            }
        }
        scanner.close();
        if (noEnd)
            System.out.println("Warning: #end directive expected.\n");

        Set<String> names = new HashSet<String>();
        for(Enzyme enzyme : enzymes)
        {
        	enzyme.encode();
            String name = enzyme.getName();
            if (!names.contains(name))
            {
                names.add(name);
                if (sb != null ) sb.append( "\n" + name + ":\n" + enzyme.showCode() + "\nGenome:\n" + enzyme.displayGenome());
            }
        }
    }

    /** Execute the enzymes in the cell. */
    public void run(StringBuilder sb)
    {
        long currentTime = System.currentTimeMillis();
        if (sb != null ) {
        	int tot = cyt.showAtoms(sb, "Cyt") + ecm.showAtoms(sb, "ECM");
        	sb.append( "Tot: " + tot + "\n\n");
        }
        if ( ! cyt.empty())
            if (sb != null ) sb.append( "Cyt: " + cyt.toString() + "\n");
        if ( ! ecm.empty())
            if (sb != null ) sb.append( "ECM: " + ecm.toString() + "\n");
        if (sb != null ) sb.append("\n");
        cyt.save();
        ecm.save();

        int tries = 0;
        int runs = 0;
        int enzNum = enzymes.size();
        for (int nc = 0; nc < maxCycles * enzNum; ++nc)
        {
            ++tries;
            int e = (int) (Math.random() * enzNum);
            Enzyme enzyme = enzymes.get(e);
            enzyme.needs();
            List<String> cytNeeds = enzyme.getCytNeeds();
            List<String> ecmNeeds = enzyme.getEcmNeeds();
            boolean canRun = true;
            for(String mol : cytNeeds)
                if (cyt.hasExact(mol) == 0.0)
                {
                    canRun = false;
                    break;
                }
            if (canRun)
            {
                for(String mol : ecmNeeds)
                    if (ecm.hasExact(mol) == 0.0)
                    {
                        canRun = false;
                        break;
                    }
            }
            if (canRun)
            {
                ++runs;
                enzymes.get(e).run(sb, maxSteps);
            }
        }

        if (sb != null ) {
        	int tot = cyt.showAtoms(sb, "Cyt") + ecm.showAtoms(sb, "ECM");
        	sb.append( "Tot: " + tot + "\n\nFinal vs initial cytoplasm:\n");
        }
        if (sb != null ) sb.append(cyt.compare());
        if (sb != null ) sb.append( "\nFinal vs initial ECM:\n");
        if (sb != null ) sb.append(ecm.compare());

        if (sb != null ) sb.append( "\nRuns:");
        for(Enzyme enzyme : enzymes)
            if (sb != null ) sb.append( "  " + enzyme.reportRuns() );
        if (sb != null ) sb.append( "\nRate:  " + runs + "/" + tries + " = " +
           (100.0 * runs / tries) + "%.\n");

        if (sb != null ) sb.append( "Execution time: " + (System.currentTimeMillis()-currentTime) + " msec\n");

    }
    
}
