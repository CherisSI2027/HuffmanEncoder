package edu.meredith.cs301.greedy;

import java.util.Comparator;
import net.datastructures.Position;
import net.datastructures.BinaryTree;

/**
 *  Compares binary trees of characters by the frequencies at their root nodes.
 */
public class CharFreqComparator implements Comparator<BinaryTree<CharFreqElement>> {

    /**
     * Compares two binary trees based on frequencies at their root nodes
     * @return 
     */
    @Override
    public int compare(BinaryTree<CharFreqElement> o1, BinaryTree<CharFreqElement> o2) {
        // DONE: student implemented this.
        Position<CharFreqElement> root1 = o1.root();
        Position<CharFreqElement> root2 = o2.root();
        CharFreqElement cfe1 = root1.getElement();
        CharFreqElement cfe2 = root2.getElement();
        return cfe1.compareTo(cfe2);
        // END student code

    }
  
}
