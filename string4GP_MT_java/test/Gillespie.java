
import java.util.ArrayList;
import java.util.List;
import java.util.stream.DoubleStream;

import org.apache.commons.math3.random.RandomDataGenerator;

public class Gillespie {

	List<Double> A;
	List<Double> B;
	List<Double> C;
	List<Double> D;
	
	int tend;
	List<Double> t;
	
	double k1;
	double k2;
	
	RandomDataGenerator generator;
	
	public Gillespie() {
		
		A = new ArrayList<Double>();
		B = new ArrayList<Double>();
		C = new ArrayList<Double>();
		D = new ArrayList<Double>();
		
		A.add(100.0);
		B.add(100.0);
		C.add(100.0);
		D.add(100.0);
		
		t = new ArrayList<Double>();
		t.add(0.0);
		
		tend = 10;
		
		k1 = 0.3;
		k2 = 0.01;
		
		generator = new RandomDataGenerator();
	}
	
	public void simulate() {
		
		while (t.get(t.size() - 1) < tend) {

			double props[] = new double[2];
			props[0] = k1 * A.get(A.size() - 1) * B.get(B.size() - 1);
			props[1] = k2 * Math.pow(B.get( B.size() - 1 ),2) * C.get(C.size() - 1);
			
	        double prop_sum = DoubleStream.of(props).sum();
	
	        if (prop_sum == 0)
	        	break;

			double lambda = 1/prop_sum;
			double tau = generator.nextExponential(lambda);

	        t.add(t.get(t.size() - 1) + tau);
	
	        double rand = Math.random();
	
	        if (rand * prop_sum <= props[0]) {
                A.add(A.get(A.size() - 1) - 1);
                B.add(B.get(B.size() - 1) - 1);
                C.add(C.get(C.size() - 1) + 2);
                D.add(D.get(D.size() - 1));
	        } else if ( (rand * prop_sum > props[0]) && (rand * prop_sum <= props[0] + props[1])) {
	        	A.add(A.get(A.size() - 1));
	        	B.add(B.get(B.size() - 1) - 2);
	        	C.add(C.get(C.size() - 1) - 1);
	        	D.add(D.get(D.size() - 1) + 1);        	
	        }
		}
		
		System.out.println(A);
		System.out.println(B);
		System.out.println(C);
		System.out.println(D);
		System.out.println(t);
		
	}
}
