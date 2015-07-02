package normal;

import others.NeighboursLinkable;
import peersim.config.Configuration;
import peersim.core.CommonState;
import peersim.core.Control;
import peersim.core.Network;

public class NormalRandomPeerSampler implements Control {
    // Parameters from config file
    private static final String PAR_LINKABLE_ID = "linkable";
    private static final String PAR_DEGREE = "degree";
    private final int linkableId;
    private final int degree;


    public NormalRandomPeerSampler(String prefix) {
        this.linkableId = Configuration.getPid(prefix + "." + PAR_LINKABLE_ID);
        this.degree = Configuration.getInt(prefix + "." + PAR_DEGREE);
    }

    /*
     * Implementation of interfaces
     */

    @Override
    public boolean execute() {
        for (int i = 0; i < Network.size(); i++) {
            NeighboursLinkable linkable = (NeighboursLinkable)
                    Network.get(i).getProtocol(linkableId);

            // TODO: links need to be bidirectional
            // Create the new neighbourhood
            linkable.resetNeighbours();
            for (int j = 0; j < degree; j++) {
                int randomInt = CommonState.r.nextInt(Network.size());
                linkable.addNeighbor(Network.get(randomInt));
            }
        }

        return false;
    }

}
