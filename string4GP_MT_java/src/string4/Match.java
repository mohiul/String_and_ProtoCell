package string4;

public class Match {

	/** Setting TRACING to 'true' provides a detailed report of the matching process. */
	public final boolean TRACING = false;

	/** Match two strings, returning 1.0 if they are identical and 0.0 otherwise. */
	public double matchString(String x, String y)
	{
		int toReturn = 0;
		if(x.compareTo(y) == 0)
			toReturn = 1;
	    return toReturn;
	}

	/** The target of the match: contains no wild characters. */
	public String targ;

	/** The pattern to match: may contain wild characters '?' and '*'. */
	public String patt;

	/** Match target to pettern, given initial indexes.
	    The pattern may contain ? (match 1) and * (match 0 or more).
	    After matching, the target may extend beyond the target.
	*/
	public double doMatchPart(int t, int p)
	{
	    if (p == patt.length())
	        return 1.0;
	    else if (t == targ.length())
	        return 0.0;
	    else if (targ.charAt(t) == patt.charAt(p) || patt.charAt(p) == '?')
	        return doMatchPart(t+1, p+1);
	    else if (patt.charAt(p) == '*')
	    {
	        int dt = (targ.length() - t);
	        int dp = (patt.length() - p);
	        int max = dt - dp + 2;
	        if (max > 0)
	        {
	            for (int n = 0; n < max; ++n)
	            {
	                double s = doMatchPart(t + n, p + 1);
	                if (s > 0.0)
	                    return s;
	            }
	        }
	        return 0.0;
	    }
	    else
	        return 0.0;
	}

	/** Match target to pettern.
	    The pattern may contain ? (match 1) and * (match 0 or more).
	    After matching, the target does not extend beyond the target.
	*/
	public double doMatchWhole(int t, int p)
	{
	    if (t == targ.length())
	    {
	        boolean allStars = true;
	        for (int q = p; q < patt.length(); ++q)
	            if (patt.charAt(q) != '*')
	            {
	                allStars = false;
	                break;
	            }
	        return allStars ? 1.0 : 0.0;
	    }
	    else if (p == patt.length())
	        return 0.0;
	    else if (patt.charAt(p) == '?' || patt.charAt(p) == targ.charAt(t))
	        return doMatchWhole(t + 1, p + 1);
	    else if (patt.charAt(p) == '*')
	    {
	        if (p + 1 == patt.length())
	            return 1.0;
	        int d = 0;
	        while (t + d < targ.length())
	        {
	            double s = doMatchWhole(t + d, p + 1);
	            if (s > 0.0)
	                return s;
	            ++d;
	        }
	        return 0.0;
	    }
	    else
	        return 0.0;
	}

	/** Match target to pattern.
	    The pattern may contain ? (match 1) and * (match 0 or more).
	    After matching, the target may extend beyond the pattern.
	*/
	public double matchPart(String t, String p)
	{
	    targ = t;
	    patt = p;
	    return doMatchPart(0, 0);
	}

	/** Match target to pattern.
	    The pattern may contain ? (match 1) and * (match 0 or more).
	    After matching, the target does not extend beyond the patern.
	*/
	public double matchWhole(String t, String p)
	{
	    targ = t;
	    patt = p;
	    return doMatchWhole(0, 0);
	}
	
}
