package sim.ode;

import org.apache.commons.math3.exception.DimensionMismatchException;
import org.apache.commons.math3.exception.MaxCountExceededException;
import org.apache.commons.math3.ode.FirstOrderDifferentialEquations;

public class GeneExpressionODEV1 implements FirstOrderDifferentialEquations {

	private int k;
	private double alpha;
	private double beta;
	private int n;

	public GeneExpressionODEV1(int k, double alpha, double beta, int n) {
		this.k = k;
		this.alpha = alpha;
		this.beta = beta;
		this.n = 1;
	}

	
	@Override
	public void computeDerivatives(double t, double[] c, double[] c0)
			throws MaxCountExceededException, DimensionMismatchException {
	    c0[0] = this.beta/(1 + Math.pow(c[0]/k, n));

	}

	@Override
	public int getDimension() {
		return 1;
	}

}
