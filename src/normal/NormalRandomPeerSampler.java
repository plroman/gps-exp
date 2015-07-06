package normal;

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
     * Getters & setters
     */

    protected int getLinkableIdP() {
        return linkableIdP;
    }

    protected int getDegree() {
        return degree;
    }

    /*
     * Implementation of interfaces
     */

    // Fill neighboursP with random nodes
    // TODO: links need to be bidirectional
    @Override
    public boolean execute() {
        for (int i = 0; i < Network.size(); i++) {
            NeighboursLinkable neighboursP = (NeighboursLinkable)
                    Network.get(i).getProtocol(linkableIdP);

            // TODO: check for duplicate nodes in the same list

            // Create the new neighbourhood
            neighboursP.resetNeighbours();
            for (int j = 0; j < degree; j++) {
                int randomInt = CommonState.r.nextInt(Network.size());
                neighboursP.addNeighbor(Network.get(randomInt));
            }
            checkNeigboursSize(neighboursP);
        }

        return false;
    }

    /*
     * Private/Protected methods
     */

    // Make sure the beighbours are of the right size
    protected void checkNeigboursSize(NeighboursLinkable neighbours) {
        if (neighbours.degree() != getDegree()) {
            System.err.println();
            System.err.println("Warning: " + this.getClass().getName()
                    + ".checkNeigboursSize(): wrong size. "
                    + "Is " + neighbours.degree() + " instead of " + getDegree());
            throw new RuntimeException();
        }
    }

}
