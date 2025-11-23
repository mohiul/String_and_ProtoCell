package string4;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Cytoplasm {
    /** The quantity of each molecule (stored as a String) in the cytoplasm. */
    private Map<String, Integer> mols;

    /** Saved quantities: used by save() and compare(). */
    private Map<String, Integer> savedMols;
    
    private Match match;
    
    private Molecule tempMol;
    
	public Cytoplasm() {
    	mols = new HashMap<String, Integer>();
    	savedMols = new HashMap<String, Integer>();
    	match = new Match();
    }

    /** Add a molecule to the cytoplasm. */
    public void put(Molecule m, int n)
    {
        if (!m.empty()) {
        	if(mols.containsKey(m.chars)) {
        		mols.put(m.chars, mols.get(m.chars) + n);        		
        	} else {
        		mols.put(m.chars, n);        		
        	}
        }
    }

    /** Move a non-empty molecule to the cytoplasm, destroying the original. */
    public Molecule move(Molecule m)
    {
        if ( ! m.empty())
        {
        	int count = 0;
        	if(mols.containsKey(m.chars)) 
        		count = mols.get(m.chars);
        	mols.put(m.chars, count + 1);
            m = new Molecule();
        }
        return m;
    }

    /** Determine whether a molecule in the cytoplasm exactly matches 'pattern'. */
    public double hasExact(String pattern)
    {
//        for (typename map<String,int>::iterator it = mols.begin(); it != mols.end(); ++it)
        for(String mol : mols.keySet())
            if (mols.get(mol) > 0 && (match.matchWhole(mol, pattern) > 0.0))
                return 1.0;
        return 0.0;
    }

    /** Find a molecule in the cytoplasm that exactly matches 'pattern'.
        The molecule is chosen randomly with probability depending on its frequency.
    */
    public double getExact(String pattern)
    {
        List<Pair> cands = new ArrayList<Pair>();
        int total = 0;
        for(String mol1 : mols.keySet())
            if (mols.get(mol1) > 0 && (match.matchWhole(mol1, pattern) > 0.0))
            {
//                cerr << it->first << " ~ " << pattern << endl;
                cands.add(new Pair(mol1, mols.get(mol1)));
                total += mols.get(mol1);
            }
        if (total == 0)
            return 0.0;

        int choice = (int)(Math.random() * total);
        int cum = 0;
        for(Pair pair : cands)
        {
            cum += pair.num;
            if (cum > choice)
            {
                mols.put(pair.string, mols.get(pair.string) - 1);
                tempMol = new Molecule(pair.string);
                return 1.0;
            }
        }
        return 0.0;
    }

    /** Find a molecule in the cytoplasm that exactly matches 'pattern'.
    In case of multiple matches the first one is returned.
	*/
	public double getExactFirst(String pattern)
	{
	    for(String mol1 : mols.keySet())
	        if (mols.get(mol1) > 0 && (match.matchWhole(mol1, pattern) > 0.0))
	        {
	            mols.put(mol1, mols.get(mol1) - 1);
	            tempMol = new Molecule(mol1);
	            return 1.0;
	        }
        return 0.0;
	}

    
    /** Find a molecule in the cytoplasm that exactly matches 'target'. */
    public double getCopy(String target)
    {
        for(String mol1 : mols.keySet())
            if (mols.get(mol1) > 0 && mol1.equals(target))
            {
            	mols.put(mol1, mols.get(mol1) - 1);
                tempMol = new Molecule(mol1);
                return 1.0;
            }
        return 0.0;
    }


    /** Determine whether an environment has any molecules. */
    public boolean empty()
    {
        return mols.size() == 0;
    }

    /** Save current state of cytoplasm. */
    public void save()
    {
        savedMols = new HashMap<String, Integer>(mols);
    }

    /** Compare current state to saved state. */
    public String compare()
    {
    	String toReturn  = "";
        for (String mol : mols.keySet())
        {
        	int countSavedMols = savedMols.containsKey(mol)? savedMols.get(mol) : 0;
            int diff = mols.get(mol) - countSavedMols;
            if (diff != 0)
                toReturn += "  " + mol + "  " + diff + "\n";
        }
        return toReturn;
    }

    /** Compare current state to saved state. */
    public List<String> getReactantMols()
    {
    	List<String> reactantsMols  = new ArrayList<String>();
        for (String mol : mols.keySet())
        {
        	int countSavedMols = savedMols.containsKey(mol)? savedMols.get(mol) : 0;
            int diff = mols.get(mol) - countSavedMols;
            if (diff < 0)
            	for(int i = diff; i < 0 ; i++)
            		reactantsMols.add(mol);
        }
        return reactantsMols;
    }
    
    /** Compare current state to saved state. */
    public List<String> getNewMols()
    {
    	List<String> newMols  = new ArrayList<String>();
        for (String mol : mols.keySet())
        {
        	int countSavedMols = savedMols.containsKey(mol)? savedMols.get(mol) : 0;
            int diff = mols.get(mol) - countSavedMols;
            if (diff > 0)
            	for(int i = 0; i < diff; i++)
            		newMols.add(mol);
        }
        return newMols;
    }
    
    /** Compare current state to saved state. */
    public boolean isChanged()
    {
    	boolean changed  = false;
        for (String mol : mols.keySet())
        {
        	int countSavedMols = savedMols.containsKey(mol)? savedMols.get(mol) : 0;
            int diff = mols.get(mol) - countSavedMols;
            if (diff != 0) {
            	changed = true;
            	break;
            }
        }
        return changed;
    }
    
    /** Write and return number of atoms of each kind to a stream.
        No atoms => no output. */
    public int showAtoms(StringBuilder sb, String title)
    {
        int[] hist = new int[Molecule.NUM_ATOMS];
        for (int i = 0; i < Molecule.NUM_ATOMS; ++i)
            hist[i] = 0;
        int total = 0;
        for (String atoms : mols.keySet())
        {
            for (char atom : atoms.toCharArray())
            {
                int idx = Molecule.index(atom);
                assert(0 <= idx && idx < Molecule.NUM_ATOMS);
                hist[idx] += mols.get(atoms);
                total += mols.get(atoms);
            }
        }
        if (total > 0)
        {
            if (sb != null ) sb.append(title + " (" + total + "):" );
            for (int c = 0; c < Molecule.NUM_ATOMS; ++c)
            	if (sb != null ) sb.append("  " + Molecule.ATOMS[c] + "=" + hist[c]);
            if (sb != null ) sb.append("\n");
        }
        return total;
    }
    
    @Override
	public String toString() {
    	String toReturn = "";
    	for(String mol : mols.keySet()) {
            if (mols.get(mol) > 0)
                toReturn += mols.get(mol) + "*" + mol + " ";
    	}
    	return toReturn;
	}
    
    public Map<String, Integer> getAllMolecules() {
    	return mols;
    }
    
    public Molecule getTempMol() {
		return tempMol;
	}

	public void setTempMol(Molecule tempMol) {
		this.tempMol = tempMol;
	}
	
	public Cytoplasm deepClone() {
		Cytoplasm clone = new Cytoplasm();
		clone.mols.putAll(mols);
		clone.savedMols.putAll(savedMols);
		return clone;
	}

}
