package sim.bond;

import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.LinkedList;

public class BondEnergy {
	
	Map<String, Double> bondEnergy;
	public Double avogadro;
	public Double molarityOfAtom;
	
	public BondEnergy() {
		
		avogadro = Double.parseDouble("6.02214076E23");
		molarityOfAtom = 1.1 / Double.parseDouble("1.0E14");
		avogadro = avogadro*molarityOfAtom;
		System.out.println("avogadro: " + avogadro);
		
		bondEnergy = new HashMap<String, Double>();
		bondEnergy.put("c-c", Double.parseDouble("345E15")); // 345 KJ/mol
		bondEnergy.put("c-h", Double.parseDouble("415E15")); //  415 KJ/mol
		bondEnergy.put("c-n", Double.parseDouble("290E15")); //  290 KJ/mol
		bondEnergy.put("c-o", Double.parseDouble("350E15")); //  350 KJ/mol
		bondEnergy.put("c-p", Double.parseDouble("265E15")); //  265 KJ/mol
		bondEnergy.put("c-s", Double.parseDouble("260E15")); //  260 KJ/mol
		
		bondEnergy.put("h-c", Double.parseDouble("415E15")); //  415 KJ/mol
		bondEnergy.put("h-h", Double.parseDouble("436E15")); //  436 KJ/mol
		bondEnergy.put("h-n", Double.parseDouble("390E15")); //  390 KJ/mol
		bondEnergy.put("h-o", Double.parseDouble("469E15")); //  469 KJ/mol
		bondEnergy.put("h-p", Double.parseDouble("320E15")); //  320 KJ/mol
		bondEnergy.put("h-s", Double.parseDouble("340E15")); //  340 KJ/mol
		
		bondEnergy.put("n-c", Double.parseDouble("290E15")); //  290 KJ/mol
		bondEnergy.put("n-h", Double.parseDouble("390E15")); //  390 KJ/mol
		bondEnergy.put("n-n", Double.parseDouble("160E15")); //  160 KJ/mol
		bondEnergy.put("n-o", Double.parseDouble("200E15")); //  200 KJ/mol
		bondEnergy.put("n-p", Double.parseDouble("210E15")); //  210 KJ/mol
		bondEnergy.put("n-s", Double.parseDouble("0E15")); //  0 KJ/mol
		
		bondEnergy.put("o-c", Double.parseDouble("350E15")); //  350 KJ/mol
		bondEnergy.put("o-h", Double.parseDouble("469E15")); //  469 KJ/mol
		bondEnergy.put("o-n", Double.parseDouble("200E15")); //  200 KJ/mol
		bondEnergy.put("o-o", Double.parseDouble("140E15")); //  140 KJ/mol
		bondEnergy.put("o-p", Double.parseDouble("350E15")); //  350 KJ/mol
		bondEnergy.put("o-s", Double.parseDouble("265E15")); //  0 KJ/mol

		bondEnergy.put("p-c", Double.parseDouble("265E15")); //  265 KJ/mol
		bondEnergy.put("p-h", Double.parseDouble("320E15")); //  320 KJ/mol
		bondEnergy.put("p-n", Double.parseDouble("210E15")); //  210 KJ/mol
		bondEnergy.put("p-o", Double.parseDouble("350E15")); //  350 KJ/mol
		bondEnergy.put("p-p", Double.parseDouble("215E15")); //  215 KJ/mol
		bondEnergy.put("p-s", Double.parseDouble("230E15")); //  230 KJ/mol

		bondEnergy.put("s-c", Double.parseDouble("260E15")); //  260 KJ/mol
		bondEnergy.put("s-h", Double.parseDouble("340E15")); //  340 KJ/mol
		bondEnergy.put("s-n", Double.parseDouble("0E15")); //  0 KJ/mol
		bondEnergy.put("s-o", Double.parseDouble("265E15")); //  0 KJ/mol
		bondEnergy.put("s-p", Double.parseDouble("230E15")); // 230 KJ/mol
		bondEnergy.put("s-s", Double.parseDouble("215E15")); // 215 KJ/mol

	}
	
	public void printBondEnergy() {
		for(String bond : bondEnergy.keySet()) {
			System.out.println(bond + ": " + getBondEnergy(bond));
		}
	}
	
	public double getBondEnergy(String bond) {
//		System.out.println(bond + bondEnergy.get(bond));
//		System.out.println(bond + bondEnergy.get(bond)/avogadro);
		return bondEnergy.get(bond)/avogadro;
	}
	
	public double calculateInternalEnergy(String mol) {
		double totalEnergy = 0;
		
		for(int i = 0; i < mol.length() - 1; i++) {
			char c1 = mol.charAt(i);
			char c2 = mol.charAt(i + 1);
			double bondErg = getBondEnergy(c1 + "-" + c2);
			if(bondErg == 0)
				System.out.println("Bond Energy is: " + bondErg);
			totalEnergy += bondErg;
		}
		
		return totalEnergy;
	}
	
	public double calculateActivationEnergy(List<String> reactantMolList, List<String> productMolList) {
		
		Map<String, Integer> reactantBondCountMap = getAllBondCount(reactantMolList);		
		System.out.println(reactantBondCountMap);
		
		Map<String, Integer> productBondCountMap = getAllBondCount(productMolList);
		System.out.println(productBondCountMap);
		
		//Bond broken (cut)
		double bondBrokenEnergy = bondDiffEnergy(reactantBondCountMap, productBondCountMap, true);
		
		//Bond created
		bondBrokenEnergy += bondDiffEnergy(reactantBondCountMap, productBondCountMap, false);
		
		return bondBrokenEnergy;
	}

	private double bondDiffEnergy(Map<String, Integer> reactantBondCountMap, Map<String, Integer> productBondCountMap, boolean isCreated) {
		double bondDiffEnergy = 0;
		for(String bond : reactantBondCountMap.keySet()) {
//			System.out.println("bond: " + bond);
			int reactantBondCount = 0;
			if(reactantBondCountMap.keySet().contains(bond))
				reactantBondCount = reactantBondCountMap.get(bond);
			int productBondCount = 0;
			if(productBondCountMap.keySet().contains(bond))
				productBondCount = productBondCountMap.get(bond);
			if (isCreated) {
				if(reactantBondCount > productBondCount) {
					bondDiffEnergy += (reactantBondCount - productBondCount)*getBondEnergy(bond);
//					System.out.println("bondDiffEnergy: " + bondDiffEnergy);
				}
			} else {
				if(reactantBondCount < productBondCount) {
					bondDiffEnergy += (productBondCount - reactantBondCount)*getBondEnergy(bond);
				}
			}
		}
		return bondDiffEnergy;
	}

	private Map<String, Integer> getAllBondCount(List<String> reactantMolList) {
		Map<String, Integer> bondCountMap = new HashMap<>();
		
		for(String reactant : reactantMolList) {
			for(int i = 0; i < reactant.length(); i++) {
				char ch1 = reactant.charAt(i);
				if(i + 1 < reactant.length()) {
					char ch2 = reactant.charAt(i + 1);
					String bondChars = ch1 + "-" + ch2;
					if(!bondCountMap.containsKey(bondChars)) {
						bondCountMap.put(bondChars, 1);
					} else {
						bondCountMap.put(bondChars, bondCountMap.get(bondChars) + 1);
					}
				}
			}
		}
		return bondCountMap;
	}
}
