package gp;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class Cache {

	private static Cache instance;	
	public Map<String, Integer> distanceMap;
	public Map<Integer, List<List<Integer>>> permutationMap;
	public Map<Integer, List<List<Integer>>> permutationOf2Map;
	public Integer maxScore;
	
	private Cache() {
		distanceMap = new ConcurrentHashMap<String, Integer>();
		permutationMap = new ConcurrentHashMap<Integer, List<List<Integer>>>();
		permutationOf2Map = new ConcurrentHashMap<Integer, List<List<Integer>>>();
		maxScore = 0;
	}
	
	public static Cache getInstance() {
		if(instance == null) {
			instance = new Cache();
		}
		return instance;
	}
}
