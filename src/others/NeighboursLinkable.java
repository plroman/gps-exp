package others;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import peersim.core.CommonState;
import peersim.core.Linkable;
import peersim.core.Node;
import peersim.core.Protocol;

public class NeighboursLinkable implements Protocol, Linkable {
    private List<Node> neighbours;


    public NeighboursLinkable(String prefix) {
        this.neighbours = factoryNeighboursEmpty();
    }

    // Constructor by copy
    public NeighboursLinkable(NeighboursLinkable dolly) {
        this.neighbours = factoryNeighbours(dolly.neighbours);
    }

    // Redefine clone() to have proper collection cloning and no exception
    @Override
    public Object clone() {
        return new NeighboursLinkable(this);
    }

    public void shuffle() {
        Collections.shuffle(neighbours, CommonState.r);
    }

    /*
     * Factories
     */

    private List<Node> factoryNeighbours(List<Node> dolly) {
        return new ArrayList<>(dolly);
    }

    private List<Node> factoryNeighboursEmpty() {
        return factoryNeighbours(Collections.<Node> emptyList());
    }

    public void resetNeighbours() {
        neighbours = factoryNeighboursEmpty();
    }

    /*
     * Implementation of interfaces
     */

    @Override
    public void onKill() {
        neighbours = null;
    }

    @Override
    public boolean addNeighbor(Node neighbour) {
        return neighbours.add(neighbour);
    }

    @Override
    public boolean contains(Node neighbour) {
        return neighbours.contains(neighbour);
    }

    // Rename degree() -> getSize(), more natural in our case
    public int getSize() {
        return neighbours.size();
    }

    @Override
    public int degree() {
        return getSize();
    }

    @Override
    public Node getNeighbor(int i) {
        return neighbours.get(i);
    }

    @Override
    public void pack() {
        System.err.println("Warning: " + this.getClass().getName() + ".pack()"
                + " called. Why?.");
    }

}
