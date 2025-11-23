package sim.ode;

import org.apache.commons.math3.exception.DimensionMismatchException;
import org.apache.commons.math3.exception.MaxCountExceededException;
import org.apache.commons.math3.ode.FirstOrderDifferentialEquations;

public class GeneDepressionODE implements FirstOrderDifferentialEquations {

	private double alpha;

	public GeneDepressionODE(double alpha) {
		this.alpha = alpha;
	}

	
	@Override
	public void computeDerivatives(double t, double[] c, double[] c0)
			throws MaxCountExceededException, DimensionMismatchException {
	    c0[0] = this.alpha*c[0];

	}

	@Override
	public int getDimension() {
		return 1;
	}

}
