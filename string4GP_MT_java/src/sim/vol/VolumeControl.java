package sim.vol;

import java.util.Map;

public class VolumeControl {
	
	Map<String, Double> atomicRadiusMap;
	
	public VolumeControl(Map<String, Double> atomicRadiusMap) {
		this.atomicRadiusMap = atomicRadiusMap;
	}

	public double calculateVol(Map<String, Integer> allMolecules) {
		double totalVol = 0;
		for(String mol : allMolecules.keySet()) {
			double vol = calculateVolMol(mol);
			int count = allMolecules.get(mol);
			totalVol += vol*count;
		}
		return totalVol;
	}
	
	protected double calculateVolMol(String mol) {
		double totalRadi = 0;
		if(!mol.startsWith("E") && !mol.startsWith("T")) {
			for(int i = 0; i < mol.length(); i++) {
				totalRadi += atomicRadiusMap.get(Character.toString(mol.charAt(i)));
			}
		}
		return (4/3)*Math.PI*Math.pow(totalRadi, 3);
	}
	
}
