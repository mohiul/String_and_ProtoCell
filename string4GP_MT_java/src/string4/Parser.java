package string4;

import java.util.ArrayList;
import java.util.List;

import string4.Token.TokenKind;

public class Parser {

	/** Determine whether character is a lower-case letter (used in keywords). */
	public boolean isLowerCase(char c) {
		return 'a' <= c && c <= 'z';
	}

	/** Determine whether character is a digit (0..9). */
	public boolean isDigit(char c) {
		return '0' <= c && c <= '9';
	}

	/** Determine whether character is a valid atom (c, h, n, o, p, s). */
	public boolean isAtom(char c) {
		for (int i = 0; i < Molecule.NUM_ATOMS; ++i)
			if (Molecule.ATOMS[i] == c)
				return true;
		return false;
	}

	/** Convert source code in readable mnemonic form to a sequence of Tokens. */
	public List<Token> sourceToTokens(String source, List<Token> tokens) {
		char[] sourceChArr = source.toCharArray();
		int ip = 0;
		while (true) {
			if (ip == sourceChArr.length)
				break;

			// Skip white space and non-printing characters.
			if (sourceChArr[ip] <= 32)
				++ip;

			// Skip comments ("// ... EOL").
			else if (sourceChArr[ip] == '/') {
				++ip;
				if (sourceChArr[ip] != '/')
					System.out.println("Stray '/' in program.\n");
				while (ip < sourceChArr.length && sourceChArr[ip] != '\n')
					++ip;
			}

			// Process operations (lower case strings).
			else if (isLowerCase(sourceChArr[ip])) {
				String keyword = "";
				while (ip < (sourceChArr.length - 1) && isLowerCase(sourceChArr[ip]))
					keyword += sourceChArr[ip++];

				TokenKind op = null;
				boolean found = false;
				for (int i = 0; i < TokenKind.NUMBER.ordinal(); ++i)
					if (Token.TOKVALS[i].equals(keyword)) {
						op = TokenKind.values()[i];
						found = true;
						break;
					}
				if (found)
					tokens.add(new Token(op));
				else
					System.out.println("Unexpected symbol: '" + keyword + "'.\n");
			} else if (isDigit(sourceChArr[ip])) {
				tokens.add(new Token(TokenKind.NUMBER, "", sourceChArr[ip++] - '0'));
			} else if (sourceChArr[ip] == '+') {
				ip++;
				if (isDigit(sourceChArr[ip]))
					tokens.add(new Token(TokenKind.NUMBER, "", sourceChArr[ip++] - '0'));
				else
					System.out.println("Digit expected after '+'.\n");
			} else if (sourceChArr[ip] == '-') {
				ip++;
				if (isDigit(sourceChArr[ip]))
					tokens.add(new Token(TokenKind.NUMBER, "", -(sourceChArr[ip++] - '0')));
				else
					System.out.println("Digit expected after '-'.\n");
			} else if (sourceChArr[ip] == '<') {
				while (sourceChArr[ip] == '<')
					++ip;
				String value = "";
				while (ip < (sourceChArr.length - 1)
						&& (isAtom(sourceChArr[ip]) || sourceChArr[ip] == '?' || sourceChArr[ip] == '*'))
					value += sourceChArr[ip++];
				while (ip < (sourceChArr.length - 1) && sourceChArr[ip] == '>')
					++ip;
				tokens.add(new Token(TokenKind.PATTERN, value));
			} else
				System.out.println("Unexpected symbol: '" + sourceChArr[ip++] + "'.\n");
		}
		return tokens;
	}

	/**
	 * Parse a sequence of tokens and return code as a vector of Operations. Each
	 * Operation has an operator and zero or more operands.
	 */
	public boolean tokensToCode(List<Token> tokens, List<Operation> code) {
		boolean failed = false;
		boolean stored = false;
		Token op = new Token();
		List<Token> operands = new ArrayList<Token>();
		boolean jumpOperand = false;
		for (Token tok : tokens) {
			if (tok.isOperator()) {
				if (op.isJump() && !jumpOperand) {
					operands.add(tok);
					jumpOperand = true;
				} else {
					if (stored) {
						code.add(new Operation(op, operands));
						operands = new ArrayList<Token>();
					} else
						stored = true;
					op = tok;
					jumpOperand = false;
				}
			} else if (tok.kind == TokenKind.NUMBER) {
				if (op.isJump())
					tok.jumpNum = true;
				if (stored)
					operands.add(tok);
				jumpOperand = true;
			} else if (tok.kind == TokenKind.PATTERN) {
				if (stored)
					operands.add(tok);
				jumpOperand = true;
			} else {
				failed = true;
				break;
			}
		}
		code.add(new Operation(op, operands));

		// Set jumps
		if (!failed) {
			setJumps(code);
		}
		return failed;
	}

	public void setJumps(List<Operation> code) {
		int it = 0;
		for (Operation oper : code) {
			Token tk = oper.getToken();
			if (tk.isJump()) {
				List<Token> args = oper.getArgs();
				int num = 0;
				TokenKind targOp = TokenKind.SHOW;
				switch (args.size()) {
				default:
				case 0:
//					System.out.println("Jump has no operands.\n");
					break;
				case 1:
					if (args.get(0).isNumeric())
						num = args.get(0).numVal;
					else if (args.get(0).isOperator())
						targOp = args.get(0).kind;
					break;
				case 2:
					if (args.get(0).isOperator() && args.get(1).isNumeric()) {
						num = args.get(1).numVal;
						targOp = args.get(0).kind;
					}
					break;
				}
				int target = -1;
				if (targOp == TokenKind.SHOW) {
					if (num == 0)
						target = code.size();
					else {
						target = it + num;
						if (target < 0)
							target = 0;
						else if (target > (int) code.size())
							target = code.size();
					}
				} else {
					int match = 0;
					if (num >= 0) {
						for (int js = it; js < code.size(); ++js) {
							if (code.get(js).getKind() == targOp) {
								target = js;
								++match;
								if (match > num)
									break;
							}
						}
					} else // n < 0
					{
						for (int js = it; js >= 0; --js) {
							if (code.get(js).getKind() == targOp) {
								target = js;
								++match;
								if (match >= -num)
									break;
							}
						}

					}
				}
				oper.setTarget(target);
			}
			it++;
		}
	}

}
