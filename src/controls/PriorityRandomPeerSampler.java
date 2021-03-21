package controls;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import gossip.GossipAbstract;
import peersim.config.Configuration;
import peersim.core.CommonState;
import peersim.core.Network;
import peersim.core.Node;
import utils.NeighboursLinkable;

public class PriorityRandomPeerSampler extends UniformRandomPeerSampler {
    // Parameters from config file
    private static final String PAR_PROTOCOL_ID = "protocol";
    private static final String PAR_LINKABLE_ID_S = "linkableS";
    private static final String PAR_LINKABLE_ID_PS = "linkablePS";
    private static final String PAR_ALPHA = "alpha";
    private static final String PAR_BETA = "beta";
    private static int protocolId;
    private static int linkableIdS;
    private static int linkableIdPS;
    private static int alpha;
    private static int beta;

    private boolean init;
    private static List<Node> primaryNodes;
    private static List<Node> secondaryNodes;


    public PriorityRandomPeerSampler(String prefix) {
        super(prefix);

        // Static variables
        protocolId = Configuration.getPid(prefix + "." + PAR_PROTOCOL_ID);
        linkableIdS = Configuration.getPid(prefix + "." + PAR_LINKABLE_ID_S);
        linkableIdPS = Configuration.getPid(prefix + "." + PAR_LINKABLE_ID_PS);
        alpha = Configuration.getInt(prefix + "." + PAR_ALPHA);
        beta = Configuration.getInt(prefix + "." + PAR_BETA);

        // Local variables
        this.init = true;
        primaryNodes = new ArrayList<>();
        secondaryNodes = new ArrayList<>();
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
        fillAllNeighbourhoods();

        // Continue the simulation
        return false;
    }

    /*
     * Private/Protected methods
     */

    // Fill the primary/secondary nodes collections (to know which nodes are P or S)
    private void fillNodesCollections() {
        for (int i = 0; i < Network.size(); i++) {
            Node node = Network.get(i);
            int classe = ((GossipAbstract) node.getProtocol(protocolId)).getClasse();

            if (classe == GossipAbstract.CLASS_PRIMARY) {
                primaryNodes.add(node);
            } else {
                secondaryNodes.add(node);
            }
        }
    }

    // Fill neighboursP, neighboursS and neighboursPS with random nodes
    // Take alpha and beta into account
    private void fillAllNeighbourhoods() {
        // If the view size is an odd number, round up the number of P nodes in
        // neighboursPS
        int ratioP = (getViewSize() + 1) / 2;
        int ratioS = getViewSize() / 2;

        for (int i = 0; i < Network.size(); i++) {
            // Get the linkables from the ids
            NeighboursLinkable neighboursP = (NeighboursLinkable)
                    Network.get(i).getProtocol(getLinkableIdP());
            NeighboursLinkable neighboursS = (NeighboursLinkable)
                    Network.get(i).getProtocol(getLinkableIdS());
            NeighboursLinkable neighboursPS = (NeighboursLinkable)
                    Network.get(i).getProtocol(getLinkableIdPS());

            // Fill neighboursP with (viewSize - alpha) P nodes and alpha S nodes
            fillOneNeighbourhood(neighboursP, alpha);
            // Fill neighboursS with beta P nodes and (viewSize - beta) S nodes
            fillOneNeighbourhood(neighboursS, getViewSize() - beta);

            // Fill neighboursPS (half P, half S)
            neighboursPS.resetNeighbours();
            for (int j = 0; j < ratioP && j < neighboursP.getSize(); j++) {
                neighboursPS.addNeighbor(neighboursP.getNeighbor(j));
            }
            for (int j = 0; j < ratioS && j < neighboursS.getSize(); j++) {
                neighboursPS.addNeighbor(neighboursS.getNeighbor(j));
            }
            checkNeigboursSize(neighboursPS);

            // Set the type of each neighbourhood
            // TODO: keep the tags "with diversity"?
            if (alpha == 0) neighboursP.setType(NeighboursLinkable.TYPE_PRIMARY);
            else            neighboursP.setType(NeighboursLinkable.TYPE_PRIMARY_WITH_DIVERSITY);
            if (beta == 0)  neighboursS.setType(NeighboursLinkable.TYPE_SECONDARY);
            else            neighboursS.setType(NeighboursLinkable.TYPE_SECONDARY_WITH_DIVERSITY);
            neighboursPS.setType(NeighboursLinkable.TYPE_PRIMARY_SECONDARY);
        }
    }

    // Fill the given neighbours with random P nodes and sNodes random S nodes
    private void fillOneNeighbourhood(NeighboursLinkable neighbours, int sNodes) {
        // The indexSet is used because it has a fast contains()
        Set<Integer> indexSet;
        neighbours.resetNeighbours();

        // Add (viewSize - sNodes) P nodes in neighbours
        indexSet = new HashSet<>();
        for (int i = 0; i < (getViewSize() - sNodes) && i < primaryNodes.size(); i++) {
            int random;
            do {
                random = CommonState.r.nextInt(primaryNodes.size());
            } while (indexSet.contains(random));
            indexSet.add(random);
            neighbours.addNeighbor(primaryNodes.get(random));
        }

        // Add (sNodes) S nodes in neighbours
        indexSet = new HashSet<>();
        for (int i = 0; i < sNodes && i < secondaryNodes.size(); i++) {
            int random;
            do {
                random = CommonState.r.nextInt(secondaryNodes.size());
            } while (indexSet.contains(random));
            indexSet.add(random);
            neighbours.addNeighbor(secondaryNodes.get(random));
        }

        // Make sure we didn't put too many in it
        checkNeigboursSize(neighbours);
    }

    /*
     * Getters & setters
     */

    protected int getLinkableIdS() {
        return linkableIdS;
    }

    protected int getLinkableIdPS() {
        return linkableIdPS;
    }

    protected List<Node> getPrimaryNodes() {
        return primaryNodes;
    }

    protected List<Node> getSecondaryNodes() {
        return secondaryNodes;
    }
}
