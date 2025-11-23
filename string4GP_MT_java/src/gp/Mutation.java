package gp;

import util.GPUtils;

public class Mutation {

	public String pointMutation(String gene)
	{
	    int loc =  GPUtils.getRandomInt(0, gene.length());
	    char val = gene.charAt(loc);
	    char newChar = ' ';
		do {
			int nc = GPUtils.getRandomInt(0, 4);
			switch (nc) {
			default:
			case 0:
				newChar = 'A';
				break;
			case 1:
				newChar = 'U';
				break;
			case 2:
				newChar = 'C';
				break;
			case 3:
				newChar = 'G';
				break;
			}
		} while (newChar == val);
	    StringBuilder geneSb = new StringBuilder(gene);
	    geneSb.setCharAt(loc, newChar);
	    return geneSb.toString();
	}
	
	public String insertion(String gene)
	{
	    int loc =  GPUtils.getRandomInt(0, gene.length());
	    char val = gene.charAt(loc);
	    char newChar = ' ';
		do {
			int nc = GPUtils.getRandomInt(0, 4);
			switch (nc) {
			default:
			case 0:
				newChar = 'A';
				break;
			case 1:
				newChar = 'U';
				break;
			case 2:
				newChar = 'C';
				break;
			case 3:
				newChar = 'G';
				break;
			}
		} while (newChar == val);
		return gene.substring(0, loc) + newChar + gene.substring(loc);
	}
	
	public String deletion(String gene)
	{
	    int loc =  GPUtils.getRandomInt(0, gene.length());
	    StringBuilder sb = new StringBuilder(gene);
		return sb.deleteCharAt(loc).toString();
	}
	
}
