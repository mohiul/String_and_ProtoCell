package string4;

public class Molecule {

	/** Threshold value for pattern matching and jumping. */
	public static final double THRESHOLD = 0.2;

	/** The number of distinct atoms recognized by the simulation. */
	public static final int NUM_ATOMS = 6;

	/** Atoms recognized by the simulation. */
	public static final char ATOMS[] = { 'c', 'h', 'n', 'o', 'p', 's' };

	/**
	 * Atomic bond strengths, in KJ/mol, assumed symmetrical. All bonds are assumed
	 * to be single.
	 */
	public static final double BONDS[][] = {
			// C H N O P S
			{ 345, 415, 290, 350, 265, 260 }, // C
			{ 415, 436, 390, 469, 320, 340 }, // H
			{ 290, 390, 160, 200, 210, 464 }, // N
			{ 350, 469, 200, 140, 350, 521 }, // O
			{ 265, 320, 210, 350, 215, 230 }, // P
			{ 260, 340, 464, 521, 230, 215 }, // S
	};

	/** Relative abundance of atoms, unnormalized, carbon = 100. */
	public static final int ABUNDANCE[] = { 100, 200, 50, 150, 20, 20 };

	/**
	 * The type of the register in which the molecule is stored. It may be a simple
	 * register, an internal site, or an external site.
	 */
	public enum RegKind {
		K_REG, K_INT, K_EXT
	};

	/** The molecule = String of lower-case letters. */
	public String chars;

	/** The current reading position. */
	int pos;

	/** The kind of register in which the molecule is stored. */
	RegKind kind;

	/** Return index of a given character, 'c' => 0, etc. */
	public static int index(char c) {
		switch (c) {
		case 'c':
			return 0;
		case 'h':
			return 1;
		case 'n':
			return 2;
		case 'o':
			return 3;
		case 'p':
			return 4;
		case 's':
			return 5;
		default:
			return -1;
		}
	}

	/** Return a random atom, respecting abundance. */
	String randAtom() {
		double tot = 0.0;
		for (int i = 0; i < NUM_ATOMS; ++i)
			tot += ABUNDANCE[i];
		double r = Math.random() * tot;
		tot = 0.0;
		for (int i = 0; i < NUM_ATOMS; ++i) {
			tot += ABUNDANCE[i];
			if (tot > r)
				return "" + ATOMS[i];
		}
		return "?";
	}

	private Match match;

	/** Construct a default molecule with no atoms and zero index. */
	public Molecule() {
		this.chars = "";
		this.pos = 0;
		this.kind = RegKind.K_REG;
		match = new Match();
	}

	/**
	 * Construct a general molecule from a string of atoms and an optional position.
	 */
	public Molecule(String chars) {
		this.chars = chars;
		this.pos = 0;
		this.kind = RegKind.K_REG;
		match = new Match();
	}

	/**
	 * Construct a general molecule from a string of atoms and an optional position.
	 */
	public Molecule(String chars, int pos) {
		this.chars = chars;
		this.pos = pos;
		this.kind = RegKind.K_REG;
		match = new Match();
	}

	/** Copy constructor for molecules. */
	public Molecule(final Molecule other) {
		chars = other.chars;
		pos = other.pos;
		kind = other.kind;
		match = new Match();
	}

	/** A molecule is empty if it has no atoms. */
	public boolean empty() {
		return chars.isEmpty();
	}

	/** Return kind. */
	public RegKind getKind() {
		return kind;
	}

	/** Change kind. */
	public void setKind(RegKind newKind) {
		kind = newKind;
	}

	/** Set atoms in molecule. */
	public void setChars(String newChars) {
		chars = newChars;
	}

	/** Remove characters and position at left. */
	public void clear() {
		chars = "";
		pos = 0;
	}

	/**
	 * Adjust the position of the cut point of a molecule. The cut point p always
	 * satisfies 0 <= p <= L, where L is the length of the molecule. If a pattern is
	 * provided, the cutpoint is moved until a match is found. Otherwise, it is
	 * moved to the start of the molecule. The ondition register records the result:
	 * 0 = no shift; 1 = shift.
	 */
	public double shiftLeft(String patt) {
		double cr = 0.0;
		if (patt.length() == 0) {
			pos = 0;
			cr = 1.0;
		} else if (pos == 0)
			cr = 0.0;
		else {
			int ic = pos - 1;
			while (true) {
				String strToMatch = chars.substring(ic);
				double score = match.matchPart(strToMatch, patt);
				if (score > 0.0) {
					pos = ic;
					cr = score;
					break;
				} else if (ic > 0)
					--ic;
				else
					break;
			}
		}
		return cr;
	}

	/**
	 * Adjust the position of the cut point of a molecule. The cut point p always
	 * satisfies 0 <= p <= L, where L is the length of the molecule. If a pattern is
	 * provided, the cutpoint is moved until a match is found. Otherwise, it is
	 * moved to the end of the molecule. The ondition register records the result: 0
	 * = no shift; 1 = shift.
	 */
	public double shiftRight(String patt) {
//            cerr << "Shift " << *this << ' ' << patt << endl;
		double cr = 0.0;
		if (patt.length() == 0) {
			pos = chars.length();
			cr = 1.0;
		} else if (pos == chars.length())
			cr = 0.0;
		else {
			cr = 0.0;
			int ic = pos + 1;
			while (ic < chars.length()) {
				double score = match.matchPart(chars.substring(ic), patt);
				if (score > 0.0) {
					pos = ic;
					cr = score;
					break;
				} else
					++ic;
			}
		}
		return cr;
	}

	/** Cut the molecule at the current position and return the right part. */
	public Molecule cut(Molecule right) {
		pos = pos <= chars.length() ? pos : chars.length();
		String sl = chars.substring(0, pos);
		String sr = chars.substring(pos);
		chars = sl;
		pos = sl.length();
		right.setChars(sr);
		right.pos = 0;
		return right;
	}

	/**
	 * Prepend the given molecule to this molecule. Set the current position to the
	 * join point. Molecule m loses its atoms.
	 */
	public Molecule joinLeft(Molecule m) {
		String res = m.chars + chars;
		chars = res;
		pos = m.chars.length();
		m.clear();
		return m;
	}

	/**
	 * Append the given molecule to this molecule. Set the current position to the
	 * join point. Molecule m loses its atoms.
	 */
	public Molecule joinRight(Molecule m) {
		pos = chars.length();
		chars += m.chars;
		m.clear();
		return m;
	}
	
	@Override
	public String toString() {
		String toReturn = "";
		switch (this.kind) {
		case K_INT:
			toReturn += "I";
			break;
		case K_EXT:
			toReturn += "E";
			break;
		default:
			break;
		}
		toReturn += '[';
		char[] charsArr = chars.toCharArray();
		for (int i = 0; i < charsArr.length; i++) {
			if (i == this.pos)
				toReturn += '|';
			toReturn += charsArr[i];
		}
		if (this.pos == this.chars.length())
			toReturn += '|';
		toReturn += ']';
		return toReturn;
	}

}
