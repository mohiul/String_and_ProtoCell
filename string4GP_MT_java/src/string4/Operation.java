package string4;

import java.util.List;

import string4.Token.TokenKind;

public class Operation {

	/** The operator. */
	public Token op;
	
	/** The operands. */
	public List<Token> args;
	
	/** Index for jump instruction: set after parsing. */
	private int jumpTarget;

    /** Constructor for operations. */
    public Operation(Token op, List<Token> args) {
    	this.op = op;
    	this.args = args;
    	
    	//Transform arguments to appropriate operators
    	if(!op.isJump()) {
    		for(int i = 0; i < args.size(); i++) {
    			Token arg = args.get(i);
    			if(arg.isNumeric() && arg.numVal < 0) {
    				arg.numVal += 3;
    			} else if(arg.isOperator()) {
    				args.set(i, new Token(TokenKind.NUMBER, "", arg.kind.ordinal() % 8));
    			}
    		}
    	}
    	jumpTarget = -1;
    }

    /** Return the kind of operator in an Operation. */
    public TokenKind getKind()
    {
        return op.kind;
    }

    /** Return the operator in an Operation. */
    public Token getToken()
    {
        return op;
    }
    
    /** Return the value of the given operand (first is zero). */
    public String getValue(int i)
    {
        return (args.size() > i) ? args.get(i).value : "";
    }

    /** Return the arguments of an operation. */
    public List<Token> getArgs()
    {
        return args;
    }

    /** Set target for jump instruction. */
    public void setTarget(int target)
    {
        jumpTarget = target;
    }

    /** Get target from jump instruction. */
    public int getTarget()
    {
        return jumpTarget;
    }

    /** Convert to genotype. */
    public String toGene()
    {
        String result = op.toGene(false);
        for (Token tok : args)
            result += " " + tok.toGene(true);
        return result;
    }
    
    /** Equality for operations. */
    @Override
	public boolean equals(Object obj) {
    	Operation other = (Operation) obj;
        if (!this.op.equals(other.op) || this.args.size() != other.args.size())
            return false;
        int iThis = 0;
        int iOther = 0;
        while (iThis < this.args.size() && iOther < other.args.size())
        {
            if (!this.args.get(iThis).equals(other.args.get(iOther)))
                return false;
            ++iThis;
            ++iOther;
        }
        return true;
	}
    
    @Override
	public String toString() {
    	String toReturn = "";
    	toReturn += this.op.toString();
    	for(Token tok : this.args) {
    		toReturn += " " + tok.toString();
    	}
        if (this.jumpTarget >= 0)
            toReturn += " [" + this.jumpTarget + "]";
    	return toReturn;
	}
    	
}
