import util.Utils;

public class TestMED {

	public static void main(String[] args) {
		String lhs = "AGCUAGCUGAGCAUACGA";
		String rhs =  "AGAUAGCGCAGCCUAUUC";
		int dist = Utils.levenshteinDistance(lhs, rhs);
		System.out.println(dist);
	}

}
