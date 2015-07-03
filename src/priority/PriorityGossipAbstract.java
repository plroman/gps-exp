package priority;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import others.MessageContent;
import others.UpdateMessage;
import peersim.cdsim.CDProtocol;
import peersim.config.Configuration;
import peersim.core.CommonState;
import peersim.core.Linkable;
import peersim.core.Node;
import peersim.edsim.EDProtocol;
import peersim.transport.Transport;

// TODO: replace protected fields by protected accessors
public abstract class PriorityGossipAbstract implements CDProtocol, EDProtocol {
    // Parameters from config file
    private static final String PAR_TRANSPORT_ID = "transport";
    private static final String PAR_LINKABLE_ID_P = "linkableP";
    private static final String PAR_LINKABLE_ID_S = "linkableS";
    private static final String PAR_LINKABLE_ID_PS = "linkablePS";
    private static final String PAR_DENSITY = "density";
    private static final String PAR_RANDOM_PRECISION = "randomPrecision";
    private final int transportId;
    private final int linkableIdP, linkableIdS, linkableIdPS;
    private final double density;
    private final long randomPrecision;

    // Variables for the algorithm
    private boolean init;
    private long sentOriginalMessagesCounter;
    private Map<Long, Long> receivedMessages;
    private boolean primary;

    // Peersim own internal stuff
    private int protocolId;
    protected Node self;
    private Transport transport;
    protected Linkable neighboursP, neighboursS, neighboursPS;


    // Default constructor, used to create the first instance of this class, the
    // other instances are created by cloning
    public PriorityGossipAbstract(String prefix) {
        this.transportId = Configuration.getPid(prefix + "." + PAR_TRANSPORT_ID);
        this.linkableIdP = Configuration.getPid(prefix + "." + PAR_LINKABLE_ID_P);
        this.linkableIdS = Configuration.getPid(prefix + "." + PAR_LINKABLE_ID_S);
        this.linkableIdPS = Configuration.getPid(prefix + "." + PAR_LINKABLE_ID_PS);
        this.density = Configuration.getDouble(prefix + "." + PAR_DENSITY);
        double precisionRead = Configuration.getDouble(prefix + "." + PAR_RANDOM_PRECISION);
        this.randomPrecision = (long) (1 / precisionRead);

        this.init = true;
        this.sentOriginalMessagesCounter = 0;
        this.receivedMessages = factoryReceivedMessagesEmpty();
        this.primary = computeNodeRank();

        // These variables will be set later
        this.protocolId = -1;
        this.self = null;
        this.transport = null;
        this.neighboursP = null;
        this.neighboursS = null;
        this.neighboursPS = null;
    }

    // Constructor by copy
    public PriorityGossipAbstract(PriorityGossipAbstract dolly) {
        this.transportId = dolly.transportId;
        this.linkableIdP = dolly.linkableIdP;
        this.linkableIdS = dolly.linkableIdS;
        this.linkableIdPS = dolly.linkableIdPS;
        this.density = dolly.density;
        this.randomPrecision = dolly.randomPrecision;

        this.init = dolly.init;
        this.sentOriginalMessagesCounter = dolly.sentOriginalMessagesCounter;
        this.receivedMessages = factoryReceivedMessages(dolly.receivedMessages);
        // Don't copy the rank, recompute it
        this.primary = computeNodeRank();

        // Bad cloning but not important, these variables will be set later
        this.self = dolly.self;
        this.protocolId = dolly.protocolId;
        this.transport = dolly.transport;
        this.neighboursP = dolly.neighboursP;
        this.neighboursS = dolly.neighboursS;
        this.neighboursPS = dolly.neighboursPS;
    }

    // Redefine clone() to avoid compiling errors
    @Override
    public Object clone() {
        System.out.println("Warning: " + this.getClass().getName() + ".clone()"
                + " called, should not happen. Is it redefined in the "
                + "children classes?");
        return null;
        // return new PriorityGossipAbstract(this);
    }

    /*
     * Factories
     */

    private Map<Long, Long> factoryReceivedMessages(Map<Long, Long> dolly) {
        return new HashMap<>(dolly);
    }

    private Map<Long, Long> factoryReceivedMessagesEmpty() {
        return new HashMap<>(Collections.<Long, Long> emptyMap());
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
        init(node, protocolId);
    }

    /*
     * Private methods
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

    private void init(Node node, int protocolId) {
        if (init) {
            init = !init;

            self = node;
            this.protocolId = protocolId;
            transport = (Transport) node.getProtocol(transportId);
            neighboursP = (Linkable) node.getProtocol(linkableIdP);
            neighboursS = (Linkable) node.getProtocol(linkableIdS);
            neighboursPS = (Linkable) node.getProtocol(linkableIdPS);

            // Node 0 sends a message
            if (node.getID() == 0) {
                sendNewMessage(new MessageContent("0xdeadbeef"));
            }
        }
    }

    // Deliver the message to the application (simply print for now)
    protected void deliver(UpdateMessage msg) {
        System.out.println("\t" + self.getID() + "\t<- " + msg
                + "\t" + ((isPrimary())? "primary":"secondary"));
    }

    // Create a message from the given content, and gossip it
    private void sendNewMessage(MessageContent content) {
        UpdateMessage msg = new UpdateMessage(self, content);
        msg.setMessageId(sentOriginalMessagesCounter);
        sentOriginalMessagesCounter++;
        gossip(msg, neighboursP);
    }

    // Send the given message to the given neighbours
    protected void gossip(UpdateMessage msg, Linkable neighbours) {
        for (int i = 0; i < neighbours.degree(); i++) {
            Node node = neighbours.getNeighbor(i);
            // Duplicate the message so that different nodes have different
            // instances of the same message
            msg = new UpdateMessage(msg);
            transport.send(self, node, msg, protocolId);
        }
    }

    // Update the number of times a message has been received
    protected long updateReceivedMessages(UpdateMessage msg) {
        long hash = msg.getSource().hashCode() + msg.getMessageId();

        long receivedCounter = 0;
        if (receivedMessages.containsKey(hash)) {
            receivedCounter = receivedMessages.get(hash);
        }
        receivedCounter++;
        receivedMessages.put(hash, receivedCounter);
        return receivedCounter;
    }
}
