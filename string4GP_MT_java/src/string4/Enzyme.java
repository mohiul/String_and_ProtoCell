package string4;

import java.util.ArrayList;
import java.util.List;

import string4.Molecule.RegKind;
import string4.Token.TokenKind;

public class Enzyme {
	
	/** MAX_INDEX restricts the number of exterior/interior sites and registers. */
	public static final int MAX_INDEX = 9;

    /** Name of the enzyme. */
    private String name;

    /** Code that determines the enzyme's behaviur. */
    private List<Operation> code;

    /** Medium within the cell. */
    private Cytoplasm interior;

    /** Medium in which the cell is embedded. */
    private Cytoplasm exterior;

    /** Program counter for execution. */
    private int pc;

    /** Condition register in [0,1]. */
    private double condReg;

    /** Cell's registers. */
    private Molecule[] regs;

    /** Number of times executed. */
    private int numRuns;

    /** Genome. */
    private String genome;
	
    private Parser parser;
    private Match match;
    
    private List<String> cytNeeds;
    private List<String> ecmNeeds;

	/** Construct an enzyme with no code. */
    public Enzyme(String name, Cytoplasm interior, Cytoplasm exterior) {
        this.name = name;
        this.interior = interior;
        this.exterior = exterior;
        this.condReg = 0.0;
        this.numRuns = 0;
        parser = new Parser();
        match = new Match();
        initializeRegisters();
        code = new ArrayList<Operation>();
    }

	private void initializeRegisters() {
		regs = new Molecule[MAX_INDEX];
        for(int i = 0; i < MAX_INDEX; i++) {
        	regs[i] = new Molecule();
        }
	}

    /** Construct an enzyme from assembled code. */
    public Enzyme(String name, List<Operation> code, Cytoplasm interior, Cytoplasm exterior) {
    	this.name = name;
    	this.code = code;
    	this.interior = interior;
    	this.exterior = exterior;
    	this.condReg = 0.0;
    	this.numRuns = 0;
        parser = new Parser();
        match = new Match();
        parser.setJumps(code);
        initializeRegisters();
        code = new ArrayList<Operation>();

    }
    
    /** Construct and initialize an enzyme from source code and environments (interior and exterior). */
    public Enzyme(String name, String source, Cytoplasm interior, Cytoplasm exterior) {
    	this.name = name;
    	this.interior = interior;
    	this.exterior = exterior;
    	this.condReg = 0.0;
    	this.numRuns = 0;
    	parser = new Parser();
    	match = new Match();
    	initializeRegisters();
        code = new ArrayList<Operation>();
        boolean failed = compile(source);
        if (failed)
        	System.out.println("Source code for enzyme '" + name + "' failed to compile.");
    }
    
    /** Return enzyme's name. */
    public String getName()
    {
        return name;
    }

    public void setName(String enzymeName)
    {
        this.name= enzymeName;
    }
    
    /** Change the code. */
    public void setCode(List<Operation> newCode)
    {
        code = newCode;
    }

    /** Return genome: must call encode() first. */
    public String getGenome()
    {
        return genome;
    }

    /** Return code. */
    public List<Operation> getCode()
    {
        return code;
    }

    /** Setting TRACING to TRUE produces detailed reports of certain aspects of execution. */
    final boolean TRACING = true;

    /** Convert the source of an enzyme to executable code. */
    public boolean compile(String source)
    {
        List<Token> tokens = new ArrayList<Token>();
        tokens = parser.sourceToTokens(source, tokens);
        return parser.tokensToCode(tokens, code);
    }

    /** Report name and number of times executed. */
    public String reportRuns()
    {
        return name + "=" + numRuns;
    }
    
    @Override
	public String toString() {
    	String toReturn = "";
    	toReturn += this.condReg;
        for (int i = 0; i < MAX_INDEX; ++i)
            if ( ! this.regs[i].empty())
        		toReturn += " " + i + "->" + this.regs[i].toString();
        return toReturn;    	
	}

    /** Implement the jump instruction.
        \param label is the target of the jump.
        \param next is the 'next operation' flag.
        The jump may or may not be executed, depending on the result of pattern matching.
        If it succeeds, pc is set to the target location and next becomes 'false'.
        Otherwise, neither argument is changed.
     */
    boolean jump(String label, boolean next)
    {
        double best = 0.0;
        int target = code.size();
//        for (vector<Operation>::iterator it = code.begin(); it != code.end(); ++it)
        int it = 0;
        for (Operation oper : code)
        {
            double matchVal = match.matchString(oper.getArgs().get(0).value, label);
            if (best < matchVal)
            {
                best = matchVal;
                target = it;
            }
            it++;
        }
        if (target != code.size())
        {
            pc = target;
            next = false;
        }
        return next;
    }

    /** Report at end of execution. */
    void terminate(StringBuilder sb, String message)
    {
        for (int i = 0; i < MAX_INDEX; ++i)
        	regs[i] = emit(regs[i]);
        if ( ! interior.empty())
        	if (sb != null ) sb.append("\nCyt: " + interior.toString());
        if ( ! exterior.empty())
        	if (sb != null ) sb.append("\nECM: " + exterior.toString());
        if (sb != null ) sb.append("\n" + (message.isEmpty() ? "" : message) + "\n");
    }

    /** Implement emit operations,
        sending a molecule into the internal or external environment.
        The copy of the molecule in the cell is destroyed.
        Registers are emitted to the cytoplasm.*/
    Molecule emit(Molecule m)
    {
        switch (m.kind)
        {
        case K_EXT:
            m = exterior.move(m);
            break;
        case K_REG:
        case K_INT:
            m = interior.move(m);
            break;
        }
        return m;
    }

    /** Implement move operation. */
    void move(int src, int dst)
    {
    	regs[dst] = emit(regs[dst]);
        regs[dst] = regs[src];
        regs[src] = new Molecule();
    }

    /** Display code. */
    public String showCode()
    {
        String toReturn = "";
        int it = 0;
        for(Operation oper : code) {
        	toReturn += "  " + it + "  " + oper.toString() + "\n";
        	it++;
        }
        return toReturn;
    }

    /** Return genome in readable form. */
    String displayGenome()
    {
        String toReturn = "";
        int it = 0;
        for(Operation oper : code) {
        	toReturn += "  " + it + "   " + oper.toGene() + "\n";
        	it++;
        }
        return toReturn;
    }

    public String toGene()
    {
        String toReturn = "";
        for(Operation oper : code) {
        	toReturn += oper.toGene();
        }
        return toReturn;
    }
    
    /** Construct genome with bases only. */
    public int encode()
    {
        int bases = 0;
        genome = "";
        int bad = 0;
        for (Operation oper : code)
        {
            String grp = oper.toGene();
            int ig = 0;
            for (char g : grp.toCharArray()) {
                switch (g)
                {
                case 'A':
                case 'U':
                case 'G':
                case 'C':
                    genome += g;
                    ++bases;
                    break;
                case ' ':
                case '\n':
                    break;
                default:
                    ++bad;
                    System.out.println(ig + " -> " + g + "\n");
                    break;
                }
                ig++;
            }
        }
        assert(bad == 0);
        return bases;
    }

    /** Display cytoplasm and extracellular matrix. */
    void showEnv(StringBuilder sb)
    {
        if (sb != null ) sb.append("Cyt: " + interior.toString() + "\nECM: " + exterior.toString() + "\n");
    }

    /** Return strings corresponding to the molecules that the enzyme needs to function. */
    public void needs()
    {
    	cytNeeds = new ArrayList<String>();
    	ecmNeeds = new ArrayList<String>();
        for(Operation oper : code)
        {
            if (oper.getKind() == TokenKind.SITE_I && oper.getArgs().size() == 2)
            {
                Token arg = oper.getArgs().get(1);
                if (arg.kind == TokenKind.PATTERN)
                    cytNeeds.add(arg.value);
            }
            else if (oper.getKind() == TokenKind.SITE_E && oper.getArgs().size() == 2)
            {
                Token arg = oper.getArgs().get(1);
                if (arg.kind == TokenKind.PATTERN)
                    ecmNeeds.add(arg.value);
            }
        }
    }

    /** Execute the enzyme's program. */
    public void run(StringBuilder sb, int maxSteps)
    {
        ++numRuns;
        pc = 0;
        condReg = 1.0;
        boolean next = true;
        int steps = 0;
        if (TRACING)
        	if (sb != null ) sb.append(" " + name + " | " + this.toString() + "\n");
        while (true)
        {
            int savePC = pc;
            if (++steps > maxSteps)
            {
                terminate(sb, "Terminated: maximum steps exceeded.");
                break;
            }
            if (pc == code.size())
            {
                terminate(sb, "");
                break;
            }
            TokenKind k1 = TokenKind.NUMBER, k2 = TokenKind.NUMBER;
            String v1 = "", v2 = "";
            int i1 = 0, i2 = 0;
            int numArgs = code.get(pc).getArgs().size();
            if (numArgs > 0)
            {
                Token tok = code.get(pc).getArgs().get(0);
                k1 = tok.kind;
                v1 = tok.value;
                i1 = tok.numVal;
            }
            if (numArgs > 1)
            {
                Token tok = code.get(pc).getArgs().get(1);
                k2 = tok.kind;
                v2 = tok.value;
                i2 = tok.numVal;
            }
            switch (numArgs)
            {

            // Operators with no operands.
            case 0:
                switch (code.get(pc).getKind())
                {
                case CUT:
                	regs[1] = regs[0].cut(regs[1]);
                    break;
                case EMIT:
                    for (int i = 0; i < MAX_INDEX; ++i)
                    	regs[i] = emit(regs[i]);
                    break;
                case JOIN_L:
                	regs[1] = regs[0].joinLeft(regs[1]);
                    break;
                case JOIN_R:
                	regs[1] = regs[0].joinRight(regs[1]);
                    break;
                case JUMP:
                    if (code.get(pc).getTarget() >= 0)
                    {
                        savePC = pc;
                        pc = code.get(pc).getTarget();
                        next = false;
                    }
                    break;
                case JUMP_F:
                    if (condReg < Molecule.THRESHOLD && code.get(pc).getTarget() >= 0)
                    {
                        savePC = pc;
                        pc = code.get(pc).getTarget();
                        next = false;
                    }
                    break;
                case JUMP_T:
                    if (condReg >= Molecule.THRESHOLD && code.get(pc).getTarget() >= 0)
                    {
                        savePC = pc;
                        pc = code.get(pc).getTarget();
                        next = false;
                    }
                    break;
                case MATCH:
                    condReg = match.matchString(regs[0].chars, regs[1].chars);
                    break;
                case MOVE:
                    move(0, 1);
                    break;
                case SENSE_E:
                    // NOP
                    break;
                case SENSE_I:
                    // NOP
                    break;
                case SHIFT_L:
                    condReg = regs[0].shiftLeft("");
                    break;
                case SHIFT_R:
                    condReg = regs[0].shiftRight("");
                    break;
                case SITE_E:
                    // NOP
                    break;
                case SITE_I:
                    // NOP
                    break;
                case SHOW:
                	if(sb!= null) sb.append(this.toString());
                    break;
                default:
                	System.out.println("Illegal operation (" + code.get(pc).getKind() + ").\n");
                    break;
                }
                break;

            // Operators with one operand.
            case 1:
                switch (code.get(pc).getKind())
                {
                case CUT:
                    if (k1 == TokenKind.NUMBER)
                    	regs[1] = regs[i1].cut(regs[1]);
                    break;
                case EMIT:
                    if (k1 == TokenKind.NUMBER)
                    	regs[i1] = emit(regs[i1]);
                    break;
                case JOIN_L:
                	regs[i1] = regs[0].joinLeft(regs[i1]);
                    break;
                case JOIN_R:
                	regs[i1] = regs[0].joinRight(regs[i1]);
                    break;
                case JUMP:
                    if (code.get(pc).getTarget() >= 0)
                    {
                        savePC = pc;
                        pc = code.get(pc).getTarget();
                        next = false;
                    }
                    break;
                case JUMP_F:
                    if (condReg < Molecule.THRESHOLD && code.get(pc).getTarget() >= 0)
                    {
                        savePC = pc;
                        pc = code.get(pc).getTarget();
                        next = false;
                    }
                    break;
                case JUMP_T:
                    if (condReg >= Molecule.THRESHOLD && code.get(pc).getTarget() >= 0)
                    {
                        savePC = pc;
                        pc = code.get(pc).getTarget();
                        next = false;
                    }
                    break;
                case MATCH:
                    if (k1 == TokenKind.NUMBER)
                        condReg = match.matchString(regs[0].chars, regs[i1].chars);
                    break;
                case MOVE:
                    move(0, i1);
                    break;
                case SENSE_E:
                    if (k1 == TokenKind.PATTERN)
                        condReg = exterior.hasExact(v1);
                    break;
                case SENSE_I:
                    if (k1 == TokenKind.PATTERN)
                        condReg = interior.hasExact(v1);
                    break;
                case SHIFT_L:
                    switch (k1)
                    {
                    case NUMBER:
                        condReg = regs[i1].shiftLeft("");
                        break;
                    case PATTERN:
                        condReg = regs[0].shiftLeft(v1);
                        break;
                    default:
                        break;
                    }
                    break;
                case SHIFT_R:
                    switch (k1)
                    {
                    case NUMBER:
                        condReg = regs[i1].shiftRight("");
                        break;
                    case PATTERN:
                        condReg = regs[0].shiftRight(v1);
                        break;
                    default:
                        break;
                    }
                    break;
                case SITE_E:
                    if (k1 == TokenKind.NUMBER)
                        regs[i1].setKind(RegKind.K_EXT);
                    break;
                case SITE_I:
                    if (k1 == TokenKind.NUMBER)
                        regs[i1].setKind(RegKind.K_INT);
                    break;
                case SHOW:
                	if(sb!= null) sb.append( "CR =" + "  " + condReg);
                    switch (k1)
                    {
                    default:
                    case NUMBER:
                    	if(sb!= null) sb.append(" " + regs[i1].toString() + "\n");
                        break;
                    case PATTERN:
                    	if(sb!= null) sb.append("\nCyt: " + interior.toString() + "ECM: " + exterior.toString());
                        break;
                    }
                    break;
                default:
                	System.out.println("Illegal operation (" + code.get(pc).getKind() + ").\n");
                    break;
                }
                break;

            // Operators with two operands.
            case 2:
                switch (code.get(pc).getKind())
                {
                case CUT:
                    if (k1 == TokenKind.NUMBER && k2 == TokenKind.NUMBER)
                    	regs[i2] = regs[i1].cut(regs[i2]);
                    break;
                case EMIT:
                    if (k1 == TokenKind.NUMBER)
                    	regs[i1] = emit(regs[i1]);
                    if (k2 == TokenKind.NUMBER)
                    	regs[i2] = emit(regs[i2]);
                    break;
                case JOIN_L:
                	regs[i2] = regs[i1].joinLeft(regs[i2]);
                    break;
                case JOIN_R:
                	regs[i2] = regs[i1].joinRight(regs[i2]);
                    break;
                case JUMP:
                    if (code.get(pc).getTarget() >= 0)
                    {
                        savePC = pc;
                        pc = code.get(pc).getTarget();
                        next = false;
                    }
                    break;
                case JUMP_F:
                    if (condReg < Molecule.THRESHOLD && code.get(pc).getTarget() >= 0)
                    {
                        savePC = pc;
                        pc = code.get(pc).getTarget();
                        next = false;
                    }
                    break;
                case JUMP_T:
                    if (condReg >= Molecule.THRESHOLD && code.get(pc).getTarget() >= 0)
                    {
                        savePC = pc;
                        pc = code.get(pc).getTarget();
                        next = false;
                    }
                    break;
                case MATCH:
                    if (k1 == TokenKind.NUMBER)
                    {
                        if (k2 == TokenKind.NUMBER)
                            condReg = match.matchString(regs[i1].chars, regs[i2].chars);
                        else if (k2 == TokenKind.PATTERN)
                            condReg = match.matchPart(regs[i1].chars, v2);
                    }
                    else if (k1 == TokenKind.PATTERN && k2 == TokenKind.NUMBER)
                        condReg = match.matchPart(regs[i2].chars, v1);
                    break;
                case MOVE:
                    move(i1, i2);
                    break;
                case SENSE_E:
                    // NOP
                    break;
                case SENSE_I:
                    // NOP
                    break;
                case SHIFT_L:
                    if (k1 == TokenKind.NUMBER && k2 == TokenKind.PATTERN)
                        condReg = regs[i1].shiftLeft(v2);
                    else if (k2 == TokenKind.NUMBER && k1 == TokenKind.PATTERN)
                        condReg = regs[i2].shiftLeft(v1);
                    break;
                case SHIFT_R:
                    if (k1 == TokenKind.NUMBER && k2 == TokenKind.PATTERN)
                        condReg = regs[i1].shiftRight(v2);
                    else if (k2 == TokenKind.NUMBER && k1 == TokenKind.PATTERN)
                        condReg = regs[i2].shiftRight(v1);
                    break;
                case SITE_E:
                {
                    if (k1 == TokenKind.NUMBER)
                    {
                        Molecule m = new Molecule();
                        if (k2 == TokenKind.NUMBER) {
                        	exterior.setTempMol(m);
                            condReg = exterior.getCopy(regs[i2].chars);
                        	m = exterior.getTempMol();
                        } else if (k2 == TokenKind.PATTERN) {
                        	exterior.setTempMol(m);
                            condReg = Global.SIMULATION ? exterior.getExact(v2) : exterior.getExactFirst(v2);
                        	m = exterior.getTempMol();
                        } else
                            condReg = 0.0;
                        if (condReg > Molecule.THRESHOLD)
                        {
                        	regs[i1] = emit(regs[i1]);
                            m.setKind(RegKind.K_EXT);
                            regs[i1] = m;
                        }
                    }
                }
                break;
                case SITE_I:
                {
                    if (k1 == TokenKind.NUMBER)
                    {
                        Molecule m = new Molecule();
                        if (k2 == TokenKind.NUMBER) {
                        	interior.setTempMol(m);
                            condReg = interior.getCopy(regs[i2].chars);
                        	m = interior.getTempMol();
                        } else if (k2 == TokenKind.PATTERN) {
                        	interior.setTempMol(m);
                            condReg = Global.SIMULATION ? interior.getExact(v2) : interior.getExactFirst(v2);
                        	m = interior.getTempMol();
                    	} else
                            condReg = 0.0;
                        if (condReg > Molecule.THRESHOLD)
                        {
                        	regs[i1] = emit(regs[i1]);
                            m.setKind(RegKind.K_INT);
                            regs[i1] = m;
                        }
                    }
                }
                break;
                case SHOW:
                	if(sb!= null) sb.append( "CR =" + "  " + condReg);
                    switch (k1)
                    {
                    default:
                    case NUMBER:
                    	if(sb!= null) sb.append( " " + regs[i1].toString() + "\n" );
                        break;
                    case PATTERN:
                    	if(sb!= null) sb.append("\nCyt: " + interior.toString() + "ECM: " + exterior.toString());
                        break;
                    }
                    switch (k2)
                    {
                    default:
                    case NUMBER:
                    	if(sb!= null) sb.append( " " + regs[i2].toString() + "\n" );
                        break;
                    case PATTERN:
                    	if(sb!= null) sb.append("\nCyt: " + interior.toString() + "ECM: " + exterior.toString());
                        break;
                    }
                    break;
                default:
                	System.out.println("Illegal operation (" + code.get(pc).getKind() + ").\n");
                    break;
                }
                break;
            default:
                break;
            }

            if (TRACING)
            {
                if (sb != null ) sb.append(code.get(savePC)).append(" | " + this.toString() + "\n");
            }

            if (next)
                ++pc;
            else
                next = true;
        }
    }

    public List<String> getCytNeeds() {
		return cytNeeds;
	}

    public List<String> getEcmNeeds() {
		return ecmNeeds;
	}
    
    public void setInteriorCyt(Cytoplasm cyt) {
    	this.interior = cyt; 
    }
    
    public void setExteriorCyt(Cytoplasm ecm) {
    	this.exterior = ecm; 
    }
    
    public Cytoplasm getInteriorCyt() {
    	return this.interior; 
    }
    
    public Cytoplasm getExteriorCyt() {
    	return this.exterior; 
    }
    
    public int getProgramSize() {
    	return code.size();
    }

    public int getGeneSize() {
    	return toGene().length();
    }
    
}
