package priority;

import others.UpdateMessage;
import peersim.config.Configuration;
import peersim.core.Linkable;
import peersim.core.Node;

public class PriorityGossipHop extends PriorityGossipAbstract {
    // Parameters from config file
    private static final String PAR_LINKABLE_ID_PS = "linkablePS";
    private static final String PAR_HOP_THRESHOLD_1 = "hopThreshold1";
    private static final String PAR_HOP_THRESHOLD_2 = "hopThreshold2";
    private final int linkableIdPS;
    private final int hopThreshold1;
    private final int hopThreshold2;

    // Peersim own internal stuff
    protected Linkable neighboursPS;


    public PriorityGossipHop(String prefix) {
        super(prefix);
        this.hopThreshold1 = Configuration.getInt(prefix + "." + PAR_HOP_THRESHOLD_1);
        this.hopThreshold2 = Configuration.getInt(prefix + "." + PAR_HOP_THRESHOLD_2);
        this.linkableIdPS = Configuration.getPid(prefix + "." + PAR_LINKABLE_ID_PS);

        // These variables will be set later
        this.neighboursPS = null;
    }

    // Constructor by copy
    public PriorityGossipHop(PriorityGossipHop dolly) {
        super(dolly);
        this.hopThreshold1 = dolly.hopThreshold1;
        this.hopThreshold2 = dolly.hopThreshold2;
        this.linkableIdPS = dolly.linkableIdPS;

        // Bad cloning but not important, these variables will be set later
        this.neighboursPS = dolly.neighboursPS;
    }

    // Redefine clone() to have proper collection cloning and no exception
    @Override
    public Object clone() {
        return new PriorityGossipHop(this);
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

    // On receive
    @Override
    public void processEvent(Node node, int protocolId, Object event) {
        UpdateMessage msg = (UpdateMessage) event;

        // Update the number of times the message has been received
        long receivedCounter = updateReceivedMessages(msg);
        msg.incrementHop();

        // Ignore if already received
        if (receivedCounter > 1) {
            return;
        }

        // Deliver on first receipt
        deliver(msg);

        // Disseminate the message
        msg.addToPath(self);
        if (msg.getHop() <= hopThreshold1) {
            // Send to primary if new message
            gossip(msg, neighboursP);
        } else if (msg.getHop() <= hopThreshold2) {
            // Send to primary & secondary if older message
            gossip(msg, neighboursPS);
        } else {
            // Send to secondary if old message
            gossip(msg, neighboursS);
        }
    }

    /*
     * Private/Protected methods
     */

    @Override
    protected void init(Node node, int protocolId) {
        neighboursPS = (Linkable) node.getProtocol(linkableIdPS);

        // Initialise other stuff and send the initial message
        super.init(node, protocolId);
    }
}
