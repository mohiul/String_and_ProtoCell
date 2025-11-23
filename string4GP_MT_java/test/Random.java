
import org.apache.commons.math3.random.RandomDataGenerator;

public class Random {

	public static void main(String[] args) {
		RandomDataGenerator generator = new RandomDataGenerator();
		for(int r = 0; r < 100; r++)
			System.out.println("random: " + generator.nextExponential(0.0000769));
	}

}
