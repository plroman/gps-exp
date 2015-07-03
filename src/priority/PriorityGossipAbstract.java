package priority;

import normal.GossipAbstract;
import others.UpdateMessage;
import peersim.config.Configuration;
import peersim.core.CommonState;
import peersim.core.Linkable;
import peersim.core.Node;

// TODO: replace protected fields by protected accessors
public abstract class PriorityGossipAbstract extends GossipAbstract {
    // Parameters from config file
    private static final String PAR_LINKABLE_ID_S = "linkableS";
    private static final String PAR_LINKABLE_ID_PS = "linkablePS";
    private static final String PAR_DENSITY = "density";
    private static final String PAR_RANDOM_PRECISION = "randomPrecision";
    private final int linkableIdS, linkableIdPS;
    private final double density;
    private final long randomPrecision;

    // Variables for the algorithm
    private boolean primary;

    // Peersim own internal stuff
    protected Linkable neighboursS, neighboursPS;


    // Default constructor, used to create the first instance of this class, the
    // other instances are created by cloning
    protected PriorityGossipAbstract(String prefix) {
        super(prefix);

        this.linkableIdS = Configuration.getPid(prefix + "." + PAR_LINKABLE_ID_S);
        this.linkableIdPS = Configuration.getPid(prefix + "." + PAR_LINKABLE_ID_PS);
        this.density = Configuration.getDouble(prefix + "." + PAR_DENSITY);
        double precisionRead = Configuration.getDouble(prefix + "." + PAR_RANDOM_PRECISION);
        this.randomPrecision = (long) (1 / precisionRead);

        this.primary = computeNodeRank();

        // These variables will be set later
        this.neighboursS = null;
        this.neighboursPS = null;
    }

    // Constructor by copy
    protected PriorityGossipAbstract(PriorityGossipAbstract dolly) {
        super(dolly);

        this.linkableIdS = dolly.linkableIdS;
        this.linkableIdPS = dolly.linkableIdPS;
        this.density = dolly.density;
        this.randomPrecision = dolly.randomPrecision;

        // Don't copy the rank, recompute it
        this.primary = computeNodeRank();

        // Bad cloning but not important, these variables will be set later
        this.neighboursS = dolly.neighboursS;
        this.neighboursPS = dolly.neighboursPS;
    }

    /*
     * Getters & setters
     */

    public boolean isPrimary() {
        return primary;
    }

    /*
     * Implementation of interfaces
     */

    @Override
    public void nextCycle(Node node, int protocolId) {
        if (init) {
            init = !init;
            init(node, protocolId);
        }
    }

    /*
     * Private/Protected methods
     */

    // Randomise the rank of the node
    // TODO: can be done in a Control to have exactly the asked number
    private boolean computeNodeRank() {
        if (density == 0) {
            return false;
        } else if (density == 1) {
            return true;
        } else {
            // Example: precision is 100 (2 numbers after the comma), so the
            // density will be between 0 and 100 both included, that we compare
            // with "nextLong(100) + 1" which value is in the same range. Having
            // the same range gives a fair random.
            long random = CommonState.r.nextLong(randomPrecision) + 1;
            return (random <= (long) (density * randomPrecision));
        }
    }

    @Override
    protected void init(Node node, int protocolId) {
        neighboursS = (Linkable) node.getProtocol(linkableIdS);
        neighboursPS = (Linkable) node.getProtocol(linkableIdPS);

        // Initialise other stuff and send the initial message
        super.init(node, protocolId);
    }

    // TODO: put it in parent class
    // Deliver the message to the application (simply print for now)
    protected void deliver(UpdateMessage msg) {
        System.out.println("\t" + self.getID() + "\t<- " + msg
                + "\t" + ((isPrimary())? "primary":"secondary"));
    }

}
