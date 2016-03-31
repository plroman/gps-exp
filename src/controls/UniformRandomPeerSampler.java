package controls;

import java.util.HashSet;
import java.util.Set;

import peersim.config.Configuration;
import peersim.core.CommonState;
import peersim.core.Control;
import peersim.core.Network;
import utils.NeighboursLinkable;

public class UniformRandomPeerSampler implements Control {
    // Parameters from config file
    private static final String PAR_LINKABLE_ID_P = "linkableP";
    private static final String PAR_VIEW_SIZE = "viewSize";
    private static int linkableIdP;
    private static int viewSize;


    public UniformRandomPeerSampler(String prefix) {
        linkableIdP = Configuration.getPid(prefix + "." + PAR_LINKABLE_ID_P);
        viewSize = Configuration.getInt(prefix + "." + PAR_VIEW_SIZE);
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
            for (int j = 0; j < getViewSize() && j < Network.size(); j++) {
                int random;
                do {
                    random = CommonState.r.nextInt(Network.size());
                } while (indexSet.contains(random));
                indexSet.add(random);
                neighboursP.addNeighbor(Network.get(random));
            }
            checkNeigboursSize(neighboursP);

            // Set the type of each neighbourhood
            neighboursP.setType(NeighboursLinkable.TYPE_UNIFORM);
        }

        // Continue the simulation
        return false;
    }

    /*
     * Private/Protected methods
     */

    // Make sure the neighbours are of the right size (not too big)
    protected void checkNeigboursSize(NeighboursLinkable neighbours) {
        if (neighbours.getSize() > getViewSize()) {
            String msg = "Wrong size of neighbours. Is " + neighbours.getSize()
            + " instead of " + getViewSize();
            throw new RuntimeException(msg);
        }
    }

    /*
     * Getters & setters
     */

    protected int getLinkableIdP() {
        return linkableIdP;
    }

    protected int getViewSize() {
        return viewSize;
    }

}
