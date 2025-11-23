package sim.ode;

import org.apache.commons.math3.exception.DimensionMismatchException;
import org.apache.commons.math3.exception.MaxCountExceededException;
import org.apache.commons.math3.ode.FirstOrderDifferentialEquations;

public class DiffusionODE implements FirstOrderDifferentialEquations {

	private double p;
	private double o;

	public DiffusionODE(double diffusionRate, double o) {
		this.p = diffusionRate;
		this.o= o;
	}

	
	@Override
	public void computeDerivatives(double t, double[] c, double[] c0)
			throws MaxCountExceededException, DimensionMismatchException {
	    c0[0] = p* Math.abs(o - c[0]);

	}

	@Override
	public int getDimension() {
		return 1;
	}

}
