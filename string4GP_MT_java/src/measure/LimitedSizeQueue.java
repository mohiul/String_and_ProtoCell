package measure;

import java.util.ArrayList;

public class LimitedSizeQueue<E> extends ArrayList<E> {

	private static final long serialVersionUID = 1L;
	private int maxSize;

    public LimitedSizeQueue(int size){
        this.maxSize = size;
    }

    public boolean add(E e){
        boolean r = super.add(e);
        if (size() > maxSize){
            removeRange(0, size() - maxSize);
        }
        return r;
    }

    public E getYoungest() {
        return get(size() - 1);
    }

    public E getOldest() {
        return get(0);
    }
}
