package priority;

import java.util.ArrayList;
import java.util.List;

import others.NeighboursLinkable;
import peersim.config.Configuration;
import peersim.core.CommonState;
import peersim.core.Control;
import peersim.core.Network;
import peersim.core.Node;

public class PriorityRandomPeerSampler implements Control {
    // Parameters from config file
    private static final String PAR_PROTOCOL_ID = "protocol";
    private static final String PAR_LINKABLE_ID_P = "linkableP";
    private static final String PAR_LINKABLE_ID_S = "linkableS";
    private static final String PAR_LINKABLE_ID_PS = "linkablePS";
    private static final String PAR_DEGREE = "degree";
    private final int linkableIdP, linkableIdS, linkableIdPS;
    private final int protocolId;
    private final int degree;

    private boolean init;
    private List<Node> primaryNodes;
    private List<Node> secondaryNodes;


    public PriorityRandomPeerSampler(String prefix) {
        this.protocolId = Configuration.getPid(prefix + "." + PAR_PROTOCOL_ID);
        this.linkableIdP = Configuration.getPid(prefix + "." + PAR_LINKABLE_ID_P);
        this.linkableIdS = Configuration.getPid(prefix + "." + PAR_LINKABLE_ID_S);
        this.linkableIdPS = Configuration.getPid(prefix + "." + PAR_LINKABLE_ID_PS);
        this.degree = Configuration.getInt(prefix + "." + PAR_DEGREE);

        this.init = true;
        this.primaryNodes = new ArrayList<>();
        this.secondaryNodes = new ArrayList<>();
    }

    /*
     * Implementation of interfaces
     */

    @Override
    public boolean execute() {
        // Fill the primary/secondary nodes collections at init time
        if (init) {
            init = false;
            fillNodesCollections();
        }

        // Fill neighboursP, neighboursS and neighboursPS
        fillNeighbours();

        return false;
    }

    // Fill the primary/secondary nodes collections
    private void fillNodesCollections() {
        for (int i = 0; i < Network.size(); i++) {
            Node node = Network.get(i);
            boolean isPrimary = ((PriorityGossipAbstract)
                    node.getProtocol(protocolId)).isPrimary();

            if (isPrimary) {
                primaryNodes.add(node);
            } else {
                secondaryNodes.add(node);
            }
        }
    }

    // Fill neighboursP, neighboursS and neighboursPS
    // TODO: links need to be bidirectional
    private void fillNeighbours() {
        // If the fanout is an odd number, round up the number of P nodes in
        // neighboursPS
        int ratioP = (degree + 1) / 2;
        int ratioS = degree / 2;

        for (int i = 0; i < Network.size(); i++) {
            // Get the linkables from the ids
            NeighboursLinkable neighboursP = (NeighboursLinkable)
                    Network.get(i).getProtocol(linkableIdP);
            NeighboursLinkable neighboursS = (NeighboursLinkable)
                    Network.get(i).getProtocol(linkableIdS);
            NeighboursLinkable neighboursPS = (NeighboursLinkable)
                    Network.get(i).getProtocol(linkableIdPS);

            // Fill neighboursP
            for (int j = 0; j < degree; j++) {
                // TODO: if not enough P nodes, fill the rest with S nodes
                int randomInt = CommonState.r.nextInt(primaryNodes.size());
                neighboursP.addNeighbor(primaryNodes.get(randomInt));
            }

            // Fill neighboursS
            for (int j = 0; j < degree; j++) {
                int randomInt = CommonState.r.nextInt(secondaryNodes.size());
                neighboursS.addNeighbor(secondaryNodes.get(randomInt));
            }

            // Fill neighboursPS (half P, half S)
            for (int j = 0; j < ratioP; j++) {
                neighboursPS.addNeighbor(neighboursP.getNeighbor(j));
            }
            for (int j = 0; j < ratioS; j++) {
                neighboursPS.addNeighbor(neighboursS.getNeighbor(j));
            }
        }
    }
}
