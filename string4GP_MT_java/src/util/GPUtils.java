package util;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import gp.Cache;
import gp.Individual;

public class GPUtils {

	public static int getRandomInt(int min, int max) {
		return (int) (Math.random() * (max - min) + min);
	}

	public static void printPopulation(Collection<Individual> population) {
		System.out.println( "population.size(): " + population.size());
		for(Individual indv : population) {
			System.out.println(indv.id + " " + indv.fitness + " " + indv.gene);
		}
	}
    public static List<List<Integer>> getPermutationsCache(final int max){
    	List<List<Integer>> permutations = null;
		if(Cache.getInstance().permutationMap.containsKey(max)) {
			permutations = Cache.getInstance().permutationMap.get(max);
		} else {
			permutations = getPermutations(max);
			Cache.getInstance().permutationMap.put(max, permutations);
		}
		return permutations;

    }

    public static List<List<Integer>> getPermutationsOf2Cache(final int max){
    	List<List<Integer>> permutations = null;
		if(Cache.getInstance().permutationOf2Map.containsKey(max)) {
			permutations = Cache.getInstance().permutationOf2Map.get(max);
		} else {
			permutations = getPermutationsof2(max);
			Cache.getInstance().permutationOf2Map.put(max, permutations);
		}
		return permutations;

    }
    
    public static List<List<Integer>> getPermutationsof2(final int max){
    	List<List<Integer>> permutations = new ArrayList<List<Integer>>();
    	int[] array = new int[max];
    	for(int i = 0; i < max; i++) {
    		array[i] = i;
    	}
    	
    	for(int i = 0; i < array.length; i++) {
        	for(int j = 0; j < array.length; j++) {
        		if(i != j) {
        			List<Integer> permOf2List = new ArrayList<Integer>();
        			permOf2List.add(array[i]);
        			permOf2List.add(array[j]);
        			for(int k = 0; k < array.length; k++) {
        				if(k != i && k != j)
        					permOf2List.add(array[k]);
        			}
        			permutations.add(permOf2List);
        		}
        	}    		
    	}
    	
        return permutations;
    }  

    
    public static List<List<Integer>> getPermutations(final int max){
    	List<List<Integer>> permutations = new ArrayList<List<Integer>>();
    	int[] array = new int[max];
    	for(int i = 0; i < max; i++) {
    		array[i] = i;
    	}
        helper(array, 0, permutations);
        return permutations;
    }  
  
    private static void helper(int[] array, int pos, List<List<Integer>> permutations){  
        if(pos >= array.length - 1){
        	List<Integer> onePermutation = new ArrayList<Integer>();
            for(int i = 0; i < array.length - 1; i++){  
                onePermutation.add(array[i]);
            }  
            if(array.length > 0)   
            	onePermutation.add(array[array.length - 1]);
            
            permutations.add(onePermutation);
            return;
        }  
  
        for(int i = pos; i < array.length; i++){   
          
            int t = array[pos];  
            array[pos] = array[i];  
            array[i] = t;  
  
            helper(array, pos+1, permutations);  
  
            t = array[pos];  
            array[pos] = array[i];  
            array[i] = t;  
        }  
    }
	
}
