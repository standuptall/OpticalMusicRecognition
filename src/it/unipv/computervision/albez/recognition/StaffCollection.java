package it.unipv.computervision.albez.recognition;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class StaffCollection  implements  Iterable<int[]>{
    public int spacing;
    private List<int[]> collection = new ArrayList<>();
    @Override
    public Iterator<int[]> iterator() {
        return collection.iterator();
    }

    public void add(int[] currentElem) {
        collection.add(currentElem);
    }

    public int size() {
        return collection.size();
    }
    public int[] get(int index){
        return collection.get(index);
    }
}
