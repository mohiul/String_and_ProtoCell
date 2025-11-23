import sim.bond.BondEnergy;

public class atpToAdp {

	public static void main(String[] args) {
		BondEnergy bondEnergy = new BondEnergy();
		double deltaEnergy = bondEnergy.calculateInternalEnergy("chho")
				+ bondEnergy.calculateInternalEnergy("popopochhochncchonn") 
				- bondEnergy.calculateInternalEnergy("pochho") 
				- bondEnergy.calculateInternalEnergy("popochhochncchonn");
		System.out.println("deltaEnergy: " + deltaEnergy);

	}

}
