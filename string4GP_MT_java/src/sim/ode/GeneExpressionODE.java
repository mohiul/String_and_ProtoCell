package sim.ode;

import org.apache.commons.math3.exception.DimensionMismatchException;
import org.apache.commons.math3.exception.MaxCountExceededException;
import org.apache.commons.math3.ode.FirstOrderDifferentialEquations;

public class GeneExpressionODE implements FirstOrderDifferentialEquations {

	private int k;
	private double alpha;
	private double beta;
	private int n;
	private double l;

	public GeneExpressionODE(int k, double alpha, double beta, int n) {
		this.k = k;
		this.alpha = alpha;
		this.beta = beta;
		this.n = n;
		this.l = 0.05;
	}

	
	@Override
	public void computeDerivatives(double t, double[] c, double[] c0)
			throws MaxCountExceededException, DimensionMismatchException {
	    c0[0] = l + this.beta/(1 + Math.pow(c[0]/k, n)) - this.alpha*c[0];
//	    c0[0] = l + this.beta/(1 + Math.pow(c[0]/k, n));

	}

	@Override
	public int getDimension() {
		return 1;
	}

}
