package controls;

import java.util.HashSet;
import java.util.Set;

import others.NeighboursLinkable;
import peersim.config.Configuration;
import peersim.core.CommonState;
import peersim.core.Control;
import peersim.core.Network;

public class NormalRandomPeerSampler implements Control {
    // Parameters from config file
    private static final String PAR_LINKABLE_ID_P = "linkableP";
    private static final String PAR_DEGREE = "degree";
    private final int linkableIdP;
    private final int degree;


    public NormalRandomPeerSampler(String prefix) {
        this.linkableIdP = Configuration.getPid(prefix + "." + PAR_LINKABLE_ID_P);
        this.degree = Configuration.getInt(prefix + "." + PAR_DEGREE);
    }

    /*
     * Implementation of interfaces
     */

    // Fill neighboursP with random nodes
    @Override
    public boolean execute() {
        for (int i = 0; i < Network.size(); i++) {
            NeighboursLinkable neighboursP = (NeighboursLinkable)
                    Network.get(i).getProtocol(getLinkableIdP());

            // Create the new neighbourhood
            // The indexSet is used because it has a fast contains()
            Set<Integer> indexSet = new HashSet<>();
            neighboursP.resetNeighbours();
            for (int j = 0; j < getDegree() && j < Network.size(); j++) {
                int random;
                do {
                    random = CommonState.r.nextInt(Network.size());
                } while (indexSet.contains(random));
                indexSet.add(random);
                neighboursP.addNeighbor(Network.get(random));
            }
            checkNeigboursSize(neighboursP);
        }

        // Continue the simulation
        return false;
    }

    /*
     * Private/Protected methods
     */

    // Make sure the neighbours are of the right size (not too big)
    protected void checkNeigboursSize(NeighboursLinkable neighbours) {
        if (neighbours.degree() > getDegree()) {
            System.err.println();
            System.err.println("Warning: " + this.getClass().getName()
                    + ".checkNeigboursSize(): wrong size. "
                    + "Is " + neighbours.degree() + " instead of " + getDegree());
            throw new RuntimeException();
        }
    }

    /*
     * Getters & setters
     */

    protected int getLinkableIdP() {
        return linkableIdP;
    }

    protected int getDegree() {
        return degree;
    }

}
