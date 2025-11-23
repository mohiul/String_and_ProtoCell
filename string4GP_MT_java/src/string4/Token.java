package string4;

public class Token {

	/** Number of operators. */
	public static final int NUMOPS = 16;

	/** Tokens are either operators or operands (aka arguments). */
	public enum TokenKind {
		// Operators
		CUT, EMIT, JOIN_L, JOIN_R, JUMP, JUMP_F, JUMP_T, MATCH, MOVE, SENSE_E, SENSE_I, SHIFT_L, SHIFT_R, SITE_E,
		SITE_I, SHOW,

		// Operands
		NUMBER, // Must follow last operation.
		PATTERN,

		// Must be last.
		LAST_KIND
	};

	/**
	 * Mnemonic strings corresponding to token types. This list must match the
	 * TokenKind enumeration exactly.
	 */
	public static final String OPRNA[] = { 
			"AUCGAUCG", // cut
			"UCGAUCGA", // emit
			"CGAUCGAU", // joinl
			"GAUCGAUC", // joinr

			"ACACACAC", // jump
			"UGUGUGUG", // jumpf
			"CACACACA", // jumpt
			"GUGUGUGU", // match

			"AAAAGGGG", // move
			"GGGGCCCC", // sensee
			"CCCCUUUU", // sensei
			"UUUUAAAA", // shiftl

			"AAAUAUUU", // shiftr
			"GGAAACGU", // sitee
			"ACGUCAUG", // sitei
			"CAUGAUGA", // show

			// Operand mnemonics are defined but not used.
			"register", "pattern" };

	/**
	 * Mnemonic strings corresponding to token types. This list must match the
	 * TokenKind enumeration exactly.
	 */
	public final static String TOKVALS[] = { "cut", "emit", "joinl", "joinr", "jump", "jumpf", "jumpt", "match", "move", "sensee",
			"sensei", "shiftl", "shiftr", "sitee", "sitei", "show",

			// Operand mnemonics are defined but not used.
			"register", "pattern" };

	/** Number of operand types. */
	public static final int NUMTYPES = 4;

	/** Operand types. */
	public enum TypeKind {
		TYPE_REG, TYPE_PAT, TYPE_OP, TYPE_NUM
	};

	/** RNA for operand types: must match enumeration above. */
	public static final String TYPERNA[] = {
//			Old
//			"AAAAA", // Register
//			"UUUUU", // Pattern
//			"CCCCC", // Operator
//			"GGGGG"  // Number

//			New
			"AAGCU", // Register
			"AUUAC", // Pattern
			"AGCUG", // Operator
			"UAAGC" // Number
	};
	
    /** Public data: the kind of token. */
	public TokenKind kind;

    /** Public data: value of string token. */
	public String value;

    /** Public data: value of numeric token. */
	public int numVal;

    /** The token is a numeric operand of a jump. */
	public boolean jumpNum;

    /** Constructor for tokens. */
	public Token() {
    	kind = TokenKind.SHOW;
    	value = "";
    	numVal = 0;
    	jumpNum = false;
    }

    /** Constructor for tokens. */
	public Token(TokenKind kind) {
    	this.kind = kind;
    	value = "";
    	numVal = 0;
    	jumpNum = false;
    }

    /** Constructor for tokens. */
	public Token(TokenKind kind, String value) {
    	this.kind = kind;
    	this.value = value;
    	numVal = 0;
    	jumpNum = false;
    }
	
    /** Constructor for tokens. */
	public Token(TokenKind kind, String value, int numVal) {
    	this.kind = kind;
    	this.value = value;
    	this.numVal = numVal;
    	jumpNum = false;
    }
	
    /** Constructor for tokens. */
	public Token(TokenKind kind, String value, int numVal, boolean jumpNum) {
    	this.kind = kind;
    	this.value = value;
    	this.numVal = numVal;
    	this.jumpNum = jumpNum;
    }

    /** Decide whether token is an operator. */
	public boolean isOperator()
    {
        return kind.ordinal() < TokenKind.NUMBER.ordinal();
    }

    /** Decide whether a token is an operand. */
	public boolean isJump()
    {
        return kind == TokenKind.JUMP 
        		|| kind == TokenKind.JUMP_F 
        		|| kind == TokenKind.JUMP_T;
    }

    /** Decide whether token is a register. */
	public boolean isNumeric()
    {
        return kind == TokenKind.NUMBER;
    }

    /** Convert to gene. */
	public String toGene(boolean operand)
    {
        String result = "";
        switch (kind)
        {
        case NUMBER:
        {
            final int NUMLEN = 5;
            result = TYPERNA[TypeKind.TYPE_REG.ordinal()] + " ";
            int val = numVal;
            if (jumpNum)
            {
                result = TYPERNA[TypeKind.TYPE_NUM.ordinal()] + " ";
                val += 3;
            }
            char[] digits = "0".repeat(NUMLEN).toCharArray();
            if (0 <= val && val <= 7)
            {
                int sum = 0;
                while (sum < 2 * val)
                {
                    int ix;
                    do{
                        ix = (int) (Math.random() * NUMLEN);
                    }
                    while (digits[ix] == '3');
                    ++digits[ix];
                    sum = 0;
                    for (int i = 0; i < NUMLEN; ++i)
                        sum += digits[i] - '0';
                }
            }
            else
                System.out.println("Number out of range: " + val + ".\n");
            for (int i = 0; i < NUMLEN; ++i)
            {
                switch (digits[i])
                {
                default:
                case '0':
                    digits[i] = 'A';
                    break;
                case '1':
                    digits[i] = 'U';
                    break;
                case '2':
                    digits[i] = 'C';
                    break;
                case '3':
                    digits[i] = 'G';
                    break;
                }
            }
            result += new String(digits);
        }
        break;
        case PATTERN:
        {
            result = TYPERNA[TypeKind.TYPE_PAT.ordinal()] + " ";
            for (char ch : value.toCharArray())
            {
                switch (ch)
                {
                case 'c':
                    result += "AUC ";
                    break;
                case 'h':
                    result += "CAU ";
                    break;
                case 'n':
                    result += "GCU ";
                    break;
                case 'o':
                    result += "CUG ";
                    break;
                case 'p':
                    result += "CGA ";
                    break;
                case 's':
                    result += "UAG ";
                    break;
                case '*':
                    result += "UUU ";
                    break;
                case '?':
                    result += "AAA ";
                    break;
                case '>':
                    result += (Math.random() * 2) == 0 ? "CCC ": "GGG ";
                    break;
                default:
                    break;
                }
            }
            result += "CCC";
        }
        break;
        default:
        {
            if (operand)
                result = TYPERNA[TypeKind.TYPE_OP.ordinal()];
            result += " " + OPRNA[kind.ordinal()];
        }
        break;
        }
        return result;
    }
    
    /** Equality for tokens. */
    @Override
	public boolean equals(Object obj) {
    	Token other = (Token) obj;
        if (this.kind != other.kind)
            return false;
        switch (this.kind)
        {
        case NUMBER:
            return this.numVal == other.numVal;
        case PATTERN:
            return this.value.equals(other.value);
        default:
            return true;
        }
	}
    
    @Override
	public String toString() {
    	String toReturn = "";
    	
        if (this.isOperator())
        	toReturn += TOKVALS[this.kind.ordinal()];
        else if (this.isNumeric()){
            if (this.jumpNum)
            	toReturn += (this.numVal < 0 ? '-' : '+');
            toReturn += Math.abs(this.numVal);
        }
        else
        	toReturn += this.value;
        return toReturn;
	}

}

