package gossip;

import others.NeighboursLinkable;
import peersim.config.Configuration;
import peersim.core.Node;

public abstract class PriorityGossipAbstract extends GossipAbstract {
    // Parameters from config file
    private static final String PAR_LINKABLE_ID_S = "linkableS";
    private final int linkableIdS;

    // primary is set by the Control PrimarySetter
    private boolean primary;

    private NeighboursLinkable neighboursS;


    protected PriorityGossipAbstract(String prefix) {
        super(prefix);

        this.linkableIdS = Configuration.getPid(prefix + "." + PAR_LINKABLE_ID_S);

        // These variables will be set later
        this.neighboursS = null;
    }

    // Constructor by copy
    protected PriorityGossipAbstract(PriorityGossipAbstract dolly) {
        super(dolly);

        this.linkableIdS = dolly.linkableIdS;

        // Bad cloning but not important, these variables will be set later
        this.neighboursS = dolly.neighboursS;
    }

    /*
     * Private/Protected methods
     */

    // Some initialisation needed on the first round
    @Override
    protected void init(Node node, int protocolId) {
        neighboursS = (NeighboursLinkable) node.getProtocol(linkableIdS);

        // Initialise other stuff and send the initial message
        super.init(node, protocolId);
    }

    /*
     * Getters & setters
     */

    public boolean isPrimary() {
        return primary;
    }

    public void setPrimary(boolean primary) {
        this.primary = primary;
    }

    protected NeighboursLinkable getNeighboursS() {
        return neighboursS;
    }

}
