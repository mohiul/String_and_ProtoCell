import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import sim.bond.BondEnergy;

class BondEnergyTest {

	@Test
	void testCalculateInternalEnergy() {
		BondEnergy bondEnergy = new BondEnergy();
		double energy = bondEnergy.calculateInternalEnergy("chho");
		System.out.println("energy: " + energy);
	}

	@Test
	void testCalculateActivationEnergy() {
		BondEnergy bondEnergy = new BondEnergy();
		List<String> reactantList = new ArrayList<String>();
		reactantList.add("chho");
		reactantList.add("popopochhochnho");
		List<String> productList = new ArrayList<String>();
		productList.add("pochho");
		productList.add("popochhochnho");

		double energy = bondEnergy.calculateActivationEnergy(reactantList, productList);
		System.out.println("energy: " + energy);
	}

	@Test
	void testCalculateBondEnergy() {
		BondEnergy bondEnergy = new BondEnergy();
		bondEnergy.printBondEnergy();
	}
	
}
