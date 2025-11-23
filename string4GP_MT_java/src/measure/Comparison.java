package measure;

import java.util.List;

import string4.Operation;
import string4.Token;

public class Comparison {
	
	protected int diff;
	protected int total;
	
	// Measure phenotype distance, i.e., difference between programs.
	public double compare(List<Operation> x, List<Operation> y)
	{
	    int ix = 0;
	    int iy = 0;
	    diff = 0;
	    total = 0;		
	    while (ix < x.size() && iy < y.size())
	    {
	        compare(x.get(ix), y.get(iy));
	        ++ix;
	        ++iy;
	    }
	    return diff / total;
	}
	
    /** Compare operations, i.e., compute phenotype distance. */
    void compare(final Operation x, final Operation y)
    {
        compare(x.op, y.op);
        int ix = 0;
        int iy = 0;
        while (ix < x.args.size() && iy < y.args.size())
        {
            compare(x.args.get(ix), y.args.get(iy));
            ++ix;
            ++iy;
        }
    }
    
    /** Compare tokens (phenotype distance). */
	void compare(final Token x, final Token y)
    {
        if (x.equals(y))
            ++total;
        else if (x.kind == y.kind){
            switch (x.kind)
            {
            case NUMBER:
                if (x.numVal != y.numVal)
                    diff += 1;
                break;
            case PATTERN:
                if (x.value != y.value)
                    diff += 2;
                break;
            default:
                break;
            }
            ++total;
        } else if (x.isOperator() && y.isOperator()){
            if (x.kind != y.kind)
                diff += 3;
            total += 1;
        } else {
            diff += 4;
            ++total;
        }
    }

}
