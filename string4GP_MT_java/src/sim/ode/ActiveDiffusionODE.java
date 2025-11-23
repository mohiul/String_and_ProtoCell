package sim.ode;

import org.apache.commons.math3.exception.DimensionMismatchException;
import org.apache.commons.math3.exception.MaxCountExceededException;
import org.apache.commons.math3.ode.FirstOrderDifferentialEquations;

public class ActiveDiffusionODE implements FirstOrderDifferentialEquations {

	private double p;
	private int o;
	private int ribCon;

	public ActiveDiffusionODE(double diffusionRate, int o, int ribCon) {
		this.p = diffusionRate;
		this.o= o;
		this.ribCon = ribCon;
	}

	
	@Override
	public void computeDerivatives(double t, double[] c, double[] c0)
			throws MaxCountExceededException, DimensionMismatchException {
//	    c0[0] = ribCon*p*Math.abs(o - c[0]);
	    c0[0] = ribCon*p*c[0];

	}

	@Override
	public int getDimension() {
		return 1;
	}

}
