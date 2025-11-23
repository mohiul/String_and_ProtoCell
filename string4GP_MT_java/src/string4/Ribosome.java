package string4;

import java.util.ArrayList;
import java.util.List;

import string4.Token.TokenKind;
import util.Utils;

public class Ribosome {

	/** Genome. */
	private String genome;

	/** Index into genome. */
	private int pos;
    private int index;
    boolean opseen;
    TokenKind op;

	/** Transcribed code. */
	private List<Operation> code;

	final int NUMATOMS = 10;
	final String AtomCodes[] =
	{
	    "AUC", // c
	    "CAU", // h
	    "GCU", // n
	    "CUG", // o
	    "CGA", // p
	    "UAG", // s
	    "UUU", // *
	    "AAA", // ?
	    "CCC", // >
	    "GGG"  // >
	};

	final char AtomVals[] =
	{
	    'c', 'h', 'n', 'o', 'p', 's', '*', '?', '>', '>'
	};
	
	enum MatchKind { MATCH_FAIL, MATCH_OP, MATCH_TYPE };
	
    public Ribosome(String genome) {
    	this.genome = genome; 
    	this.pos = 0;
    	code = new ArrayList<Operation>();
    }
    
    /** Return code. */
    public List<Operation> getCode()
    {
        return code;
    }

	int mutDist(String a, String b)
	{
	    int dist = 0;
	    int ia = 0;
	    int ib = 0;
	    while (ia < a.length() && ib < b.length())
	    {
	        if (a.charAt(ia) != b.charAt(ib))
	            ++dist;
	        ++ia;
	        ++ib;
	    }
	    return dist;
	}

	/** Display code. */
	public String showCode()
	{
	    StringBuilder builder = new StringBuilder();
	    int line = 0;
	    for (Operation op : code) {
	    	builder.append("  " + line + "  " + op.toString() + "\n");
	    	line++;
	    }
	    return builder.toString();
	}

	/** Display code as string. */
	public String showCodeAsString()
	{
	    StringBuilder builder = new StringBuilder();
	    for (Operation op : code) {
	    	builder.append(op.toString() + " ");
	    }
	    return builder.toString();
	}
	
	// Return numeric value of sequence of 5 bases.
	int numVal()
	{
		int max = 5;
		int length = genome.length();
		if(pos + max > genome.length()) max = length - pos;
	    String seq = Utils.subCharSequence(genome, pos, max);
	    int val = 0;
	    for (int i = 0; i < max; ++i)
	    {
	        switch (seq.charAt(i))
	        {
	        default:
	        case 'A':
	            val += 0;
	            break;
	        case 'U':
	            val += 1;
	            break;
	        case 'C':
	            val += 2;
	            break;
	        case 'G':
	            val += 3;
	            break;
	        }
	    }
//	    cerr << pos << " NUM  " << seq << ' ' << val << endl;
	    return val/2;
	}

	/** Search genome for an operation or an operand type. */
	MatchKind matchOpType()
	{
//	    cerr <<  genome.substring(0, pos+12) << '\n' << setw(pos+1) << '^' << endl;
		MatchKind result = MatchKind.MATCH_FAIL;
	    String rna = Utils.subCharSequence(genome, pos, 8);
	    for (int i = 0; i < Token.NUMOPS; ++i)
	    {
	        if (mutDist(Token.OPRNA[i], rna) <= 2)
	        {
	            result = MatchKind.MATCH_OP;
	            index = i;
	            return result;
	        }
	    }
	    if(opseen) {
	    	rna = Utils.subCharSequence(genome, pos, 5);
	    	for (int i = 0; i < Token.NUMTYPES; ++i)
	    	{
	    		if (mutDist(Token.TYPERNA[i], rna) <= 2)
	    		{
	    			result = MatchKind.MATCH_TYPE;
	    			index = i;
	    			return result;
	    		}
	    	}
	    }
	    return result;
//	    cerr << "Match fail\n";
	}

	/** Match one argument, given its type. */
	Token matchArg(int type)
	{
	    switch (type)
	    {
	    default:
	    case 0: // Register
	        int val = numVal();
	        pos += 5;
	        return new Token(TokenKind.NUMBER, "", val);

	    case 1: // Pattern
	        String atoms = "";
	        while (true)
	        {
	            String atm = Utils.subCharSequence(genome, pos, 3);
	            pos += 3;
	            if (pos >= genome.length() || atm.equalsIgnoreCase("CCC") || atm.equalsIgnoreCase("GGG"))
	                break;
	            char ac = 'c';
	            for (int i = 0; i != NUMATOMS; ++i)
	                if (mutDist(atm, AtomCodes[i]) <= 1)
	                {
	                    ac = AtomVals[i];
	                    break;
	                }
	            if(ac == '>') 
	            	break;
	            atoms += ac;
	        }
	        return new Token(TokenKind.PATTERN, atoms);

	    case 2: // Operator
	        String op = Utils.subCharSequence(genome, pos, 8);
	        pos += 8;
	        boolean found = false;
	        int opix = 0;
	        for (int i = 0; i < Token.NUMOPS; ++i)
	        {
	            if (mutDist(Token.OPRNA[i], op) <= 2)
	            {
	                found = true;
	                opix = i;
	                break;
	            }
	        }
	        if (found)
	            return new Token(TokenKind.values()[opix]);
	        else
	            return new Token(TokenKind.SHOW);
	        
	    case 3: // Number
	        val = numVal() - 3;
	        pos += 5;
	        return new Token(TokenKind.NUMBER, "", val, true);
	    }
	}

	/** Convert genome to String 4 code. */
	public void transcribe()
	{
	    pos = 0;
	    index = 0;
	    opseen = false;
	    op = null;
	    List<Token> args = new ArrayList<Token>();
	    while (pos + 8 <= genome.length())
	    {
	    	MatchKind mk = matchOpType();
	        switch (mk)
	        {

	        default:
	        case MATCH_FAIL:
	            ++pos;
	            break;

	        case MATCH_OP:
	            pos += 8;
	            if (opseen){
	                args = createOperation(args);
	            }
	            op = TokenKind.values()[index];
	            opseen = true;
	            break;

	        case MATCH_TYPE:
	            {
	                pos += 5;
	                Token tok = matchArg(index);
	                args.add(tok);
	                if(args.size() == 2 ) {
		                args = createOperation(args);
	                }
	            }
	            break;
	        }
	    }
	    if(op != null) {
	    	createOperation(args);
	    }
	}

	private List<Token> createOperation(List<Token> args) {
		Operation oper = new Operation(new Token(op), args);
		code.add(oper);
		op = null;
		opseen = false;
		return new ArrayList<Token>();
	}
	
}
